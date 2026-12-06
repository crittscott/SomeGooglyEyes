package com.github.crittscott.somegoogly.config;

import org.jspecify.annotations.Nullable;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Minimal matcher for exact versions and bracket ranges such as [1.2.0,1.3.0), plus the
 * nearest-generation fallback pick ({@link #nearestVersion}) used when no entry matches at all and
 * the range synthesis ({@link #rangeFor}) used when exporting definitions for optional mods.
 *
 * <p>This is one shared data-format ordering on every loader, including loader-word filtering and
 * nearest-generation fallback. Loader-specific comparators would select different definitions from
 * the same datapack. Bare declarations are exact strings; bracket bounds deliberately use
 * zero-padded components.
 */
public final class VersionRangeMatcher {

    /** Version-string words that name a build's loader and say nothing about its age. */
    private static final Set<String> LOADER_NAMES = Set.of("fabric", "forge", "neoforge", "quilt");

    private VersionRangeMatcher() {}

    /**
     * Turn a loaded version like {@code 1.20.1} into the range {@code [1.20.1,1.21)} — inclusive of
     * the loaded version, exclusive of the next minor. This is for optional-mod versions; Minecraft
     * exports use the exact supported game version. Falls back to an exact match if parsing fails.
     *
     * @param loaded the loaded version
     * @return the range declaration, or {@code loaded} itself if it does not parse
     */
    public static String rangeFor(String loaded) {
        String[] parts = loaded.split("\\.", -1);
        if (parts.length >= 2) {
            try {
                int major = Integer.parseInt(parts[0]);
                int minor = Integer.parseInt(parts[1]);
                return "[" + loaded + "," + major + "." + (minor + 1) + ")";
            } catch (NumberFormatException ignored) {
                // not numeric major.minor; fall through to an exact-match entry
            }
        }
        return loaded;
    }

    /**
     * A declaration's endpoints with their inclusivity; {@code null} = unbounded on that side. An
     * exact version is a closed point ({@code lower == upper}, both inclusive).
     */
    private record Bounds(
            @Nullable String lower,
            @Nullable String upper,
            boolean includeLower,
            boolean includeUpper) {}

    private static boolean isBracketed(String trimmed) {
        return trimmed.startsWith("[") || trimmed.startsWith("(");
    }

    private record Token(@Nullable BigInteger number, @Nullable String text)
            implements Comparable<Token> {
        private static final Token ZERO = new Token(BigInteger.ZERO, null);

        @Override
        // Private factories create either a number or text; two nonnumeric tokens both have text.
        @SuppressWarnings("NullAway")
        public int compareTo(Token other) {
            if (number != null && other.number != null) {
                return number.compareTo(other.number);
            }
            if (number != null) {
                return 1;
            }
            if (other.number != null) {
                return -1;
            }
            return text.compareTo(other.text);
        }

        static Token of(String value) {
            try {
                return new Token(new BigInteger(value), null);
            } catch (NumberFormatException ignored) {
                return new Token(null, value);
            }
        }
    }

    /**
     * Parse a declared version into its endpoints, or {@code null} if malformed (same cases as
     * {@link #matches}).
     */
    @Nullable
    private static Bounds bounds(String range) {
        if (range.isBlank()) {
            return null;
        }
        String trimmed = range.trim();
        if (!isBracketed(trimmed)) {
            return new Bounds(trimmed, trimmed, true, true); // exact version = closed point
        }
        if (!(trimmed.endsWith("]") || trimmed.endsWith(")"))) {
            return null;
        }
        String body = trimmed.substring(1, trimmed.length() - 1);
        int comma = body.indexOf(',');
        if (comma < 0) {
            return null;
        }
        String lower = body.substring(0, comma).trim();
        String upper = body.substring(comma + 1).trim();
        return new Bounds(
                lower.isEmpty() ? null : lower,
                upper.isEmpty() ? null : upper,
                trimmed.startsWith("["),
                trimmed.endsWith("]"));
    }

    /**
     * Whether a declaration is a well-formed exact version or bracket range.
     *
     * @param range the declaration to check
     * @return whether the declaration is well-formed
     */
    public static boolean isValid(String range) {
        return bounds(range) != null;
    }

    private static int compare(String left, String right) {
        List<Token> a = tokenize(left);
        List<Token> b = tokenize(right);
        int max = Math.max(a.size(), b.size());
        for (int i = 0; i < max; i++) {
            Token ta = i < a.size() ? a.get(i) : Token.ZERO;
            Token tb = i < b.size() ? b.get(i) : Token.ZERO;
            int cmp = ta.compareTo(tb);
            if (cmp != 0) {
                return cmp;
            }
        }
        return 0;
    }

    /**
     * Whether {@code version} satisfies {@code range}: an exact version by string equality, or a
     * bracketed range by zero-padded component comparison. Blank or malformed input never matches.
     *
     * @param range the exact version or bracket range declared
     * @param version the installed version
     * @return whether the version satisfies the declaration
     */
    public static boolean matches(String range, String version) {
        if (range.isBlank() || version.isBlank()) {
            return false;
        }

        String trimmed = range.trim();
        if (!isBracketed(trimmed)) {
            return trimmed.equals(version); // exact version: string equality, no zero-padding
        }

        Bounds b = bounds(trimmed);
        if (b == null) {
            return false;
        }
        if (b.lower() != null) {
            int cmp = compare(version, b.lower());
            if (cmp < 0 || (cmp == 0 && !b.includeLower())) {
                return false;
            }
        }
        if (b.upper() != null) {
            int cmp = compare(version, b.upper());
            if (cmp > 0 || (cmp == 0 && !b.includeUpper())) {
                return false;
            }
        }
        return true;
    }

    /**
     * The fallback pick for when <b>no</b> declaration matches the installed version: the declared
     * version string nearest to {@code loadedVersion} — the newest declaration entirely older than
     * it, or, when the installed version predates them all, the oldest declaration. Version
     * ordering has no distance metric, so "nearest" is defined by ordering alone; a gap between two
     * generations resolves to the older neighbor (its model at least existed when the entry was
     * authored). Malformed declarations are skipped, matching {@link #matches}. Returns one of the
     * inputs verbatim, or {@code null} when nothing is usable.
     *
     * @param declaredVersions the version declarations to choose among
     * @param loadedVersion the installed version
     * @return the nearest declaration, or {@code null} if none is usable
     */
    @Nullable
    public static String nearestVersion(Collection<String> declaredVersions, String loadedVersion) {
        if (loadedVersion.isBlank()) {
            return null;
        }
        String bestOlder = null; // greatest upper bound at or below the installed version
        String bestOlderUpper = null;
        String bestNewer = null; // smallest lower bound at or above the installed version
        String bestNewerLower = null;
        for (String declared : declaredVersions) {
            Bounds b = bounds(declared);
            if (b == null) {
                continue;
            }
            if (b.upper() != null && compare(b.upper(), loadedVersion) <= 0) {
                if (bestOlderUpper == null || compare(b.upper(), bestOlderUpper) > 0) {
                    bestOlder = declared;
                    bestOlderUpper = b.upper();
                }
            } else if (b.lower() != null && compare(b.lower(), loadedVersion) >= 0) {
                if (bestNewerLower == null || compare(b.lower(), bestNewerLower) < 0) {
                    bestNewer = declared;
                    bestNewerLower = b.lower();
                }
            }
            // Neither branch: the range brackets the installed version, so it would have matched —
            // unreachable for the non-matching declarations this is called with. Skipped
            // defensively.
        }
        return bestOlder != null ? bestOlder : bestNewer;
    }

    private static List<Token> tokenize(String version) {
        List<Token> tokens = new ArrayList<>();
        for (String part : version.toLowerCase(Locale.ROOT).split("[^a-z0-9]+", -1)) {
            if (!part.isEmpty() && !LOADER_NAMES.contains(part)) {
                tokens.add(Token.of(part));
            }
        }
        return tokens;
    }
}
