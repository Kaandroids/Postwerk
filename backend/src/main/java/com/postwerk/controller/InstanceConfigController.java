package com.postwerk.controller;

import com.postwerk.config.SelfHostedMode;
import com.postwerk.dto.config.InstanceConfigResponse;
import com.postwerk.repository.UserRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Public instance description for the frontend (self-hosted mode, sign-up, AI, mail). */
@RestController
@RequestMapping("/api/v1/config")
@Tag(name = "Config", description = "Public instance configuration")
public class InstanceConfigController {

    private final SelfHostedMode selfHosted;
    private final UserRepository userRepository;

    public InstanceConfigController(SelfHostedMode selfHosted, UserRepository userRepository) {
        this.selfHosted = selfHosted;
        this.userRepository = userRepository;
    }

    @GetMapping
    public InstanceConfigResponse config() {
        boolean empty = selfHosted.isEnabled() && userRepository.count() == 0;
        return new InstanceConfigResponse(
                selfHosted.isEnabled(),
                empty || selfHosted.isRegistrationAllowed(),
                empty,
                selfHosted.isAiConfigured(),
                selfHosted.isMailEnabled());
    }
}
