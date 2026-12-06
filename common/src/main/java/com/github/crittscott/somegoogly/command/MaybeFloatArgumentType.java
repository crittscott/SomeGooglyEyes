package com.github.crittscott.somegoogly.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * A Brigadier argument that parses either a number or the literal {@code ~} — the "leave this
 * axis/angle unchanged" no-op. {@code ~} yields an empty {@link Optional}; a number yields {@code
 * Optional.of(v)}. Used by {@code /sg move} and {@code /sg rot}. The picker stores placement as
 * {@code float} (matching the config codecs), so this yields floats all the way through.
 */
public class MaybeFloatArgumentType implements ArgumentType<Optional<Float>> {

    private static final Collection<String> EXAMPLES = Arrays.asList("0", "0.5", "~", "-1.25");

    /**
     * {@code value} whole, as this argument parses it whatever the computer's language: for angles.
     *
     * @param value the number to format
     * @return the number rounded to a whole number
     */
    public static String angle(double value) {
        return String.format(Locale.ROOT, "%.0f", value);
    }

    /**
     * {@code value} to two places, as this argument parses it: for scales, weights, and tight
     * displays.
     *
     * @param value the number to format
     * @return the number with two decimal places
     */
    public static String compact(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    /**
     * {@code value} to three places, as this argument parses it: for positions.
     *
     * @param value the number to format
     * @return the number with three decimal places
     */
    public static String position(double value) {
        return String.format(Locale.ROOT, "%.3f", value);
    }

    /**
     * Read the parsed argument; empty means {@code ~} (unchanged).
     *
     * @param ctx the command context holding the argument
     * @param name the argument's name
     * @return the parsed value, or empty for {@code ~}
     */
    @SuppressWarnings("unchecked")
    public static Optional<Float> get(CommandContext<?> ctx, String name) {
        return (Optional<Float>) ctx.getArgument(name, Optional.class);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(
            CommandContext<S> context, SuggestionsBuilder builder) {
        if ("~".startsWith(builder.getRemaining())) {
            builder.suggest("~");
        }
        return builder.buildFuture();
    }

    /**
     * A float argument that also accepts {@code ~} for "leave unchanged".
     *
     * @return a new argument type
     */
    public static MaybeFloatArgumentType maybeFloat() {
        return new MaybeFloatArgumentType();
    }

    @Override
    public Optional<Float> parse(StringReader reader) throws CommandSyntaxException {
        if (reader.canRead() && reader.peek() == '~') {
            reader.skip();
            return Optional.empty();
        }
        return Optional.of(reader.readFloat());
    }

    /** Creates the maybe float argument type. */
    public MaybeFloatArgumentType() {}
}
