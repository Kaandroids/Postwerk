package com.postwerk.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Switches between the hosted SaaS (postwerk.io) and a self-hosted install.
 *
 * <p>With {@code SELF_HOSTED=true} the instance drops the parts that only make sense for a
 * public SaaS: every organization gets the unlimited {@code SELF_HOSTED} plan, accounts are
 * verified on registration (no mail server needed), the first account becomes the instance
 * admin, and the public no-login onboarding wizard is turned off so strangers cannot spend the
 * owner's Gemini key.</p>
 *
 * @since 1.1
 */
@Component
public class SelfHostedMode {

    /** Plan every organization gets on a self-hosted instance (see V93). */
    public static final String PLAN_NAME = "SELF_HOSTED";

    private final boolean enabled;
    private final boolean registrationAllowed;
    private final boolean aiConfigured;
    private final boolean mailEnabled;

    public SelfHostedMode(@Value("${app.self-hosted.enabled:false}") boolean enabled,
                          @Value("${app.self-hosted.allow-registration:true}") boolean registrationAllowed,
                          @Value("${gemini.api-key:}") String geminiApiKey,
                          @Value("${app.mail.enabled:false}") boolean mailEnabled) {
        this.enabled = enabled;
        this.registrationAllowed = registrationAllowed;
        this.aiConfigured = geminiApiKey != null && !geminiApiKey.isBlank();
        this.mailEnabled = mailEnabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Whether new accounts may register. On a self-hosted instance with
     * {@code ALLOW_REGISTRATION=false} only the very first account (the admin) can sign up.
     */
    public boolean isRegistrationAllowed() {
        return !enabled || registrationAllowed;
    }

    public boolean isAiConfigured() {
        return aiConfigured;
    }

    public boolean isMailEnabled() {
        return mailEnabled;
    }
}
