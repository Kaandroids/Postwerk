package com.postwerk.dto.auth;

/**
 * Response DTO for registration.
 *
 * <p>On the hosted SaaS the account starts unverified: no tokens are issued and the user must
 * confirm their email before logging in. On a self-hosted instance the account is verified at once
 * and {@code auth} carries the tokens, so the user lands in the app straight away.</p>
 *
 * @param verificationRequired true when the FE should show "check your email"
 * @param email                the registered address
 * @param auth                 tokens for an immediate login; {@code null} when verification is required
 */
public record RegisterResponse(
        boolean verificationRequired,
        String email,
        AuthResponse auth
) {}
