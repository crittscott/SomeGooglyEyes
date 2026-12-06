package com.github.crittscott.somegoogly.client.compat;

import com.github.crittscott.somegoogly.SomeGooglyCommon;

import org.jspecify.annotations.Nullable;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Logs recoverable client integration failures once each. */
public final class ClientIntegrationFailures {

    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    private ClientIntegrationFailures() {}

    /**
     * Log a renderer-integration failure, once per integration, operation, and subject; {@code
     * failure} is {@code null} when no exception lies behind it.
     *
     * @param integration the integrated mod's name
     * @param operation what the integration was doing when it failed
     * @param subject what it failed on, such as a renderer class name
     * @param failure the exception behind the failure, or {@code null}
     */
    public static void warnOnce(
            String integration, String operation, String subject, @Nullable Throwable failure) {
        String key = integration + '\0' + operation + '\0' + subject;
        if (!WARNED.add(key)) {
            return;
        }
        SomeGooglyCommon.LOGGER.warn(
                "Googly-eye {} integration failed during {} for {}",
                integration,
                operation,
                subject,
                failure);
    }
}
