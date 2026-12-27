package com.postwerk.dto.config;

/**
 * Public, unauthenticated description of this instance, read by the frontend on startup to
 * decide which screens to show.
 *
 * @param selfHosted       true on a self-hosted install (no landing page, pricing or verification)
 * @param registrationOpen whether the sign-up form accepts new accounts right now
 * @param setupRequired    true while the instance has no account yet (first sign-up becomes admin)
 * @param aiEnabled        whether a Gemini API key is configured
 * @param mailEnabled      whether system mail (password reset) is actually sent
 */
public record InstanceConfigResponse(
        boolean selfHosted,
        boolean registrationOpen,
        boolean setupRequired,
        boolean aiEnabled,
        boolean mailEnabled
) {}
