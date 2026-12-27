package com.postwerk.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.postwerk.config.SelfHostedMode;
import com.postwerk.dto.auth.RegisterRequest;
import com.postwerk.dto.auth.RegisterResponse;
import com.postwerk.exception.AuthException;
import com.postwerk.model.Plan;
import com.postwerk.model.User;
import com.postwerk.model.enums.Role;
import com.postwerk.model.enums.StaffRole;
import com.postwerk.repository.PlanRepository;
import com.postwerk.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Registration on a self-hosted instance versus the hosted SaaS. */
class AuthServiceSelfHostedTest {

    private UserRepository userRepository;
    private PlanRepository planRepository;
    private JwtService jwtService;
    private RefreshTokenService refreshTokenService;
    private CustomUserDetailsService userDetailsService;
    private VerificationTokenService verificationTokenService;
    private AuthMailService authMailService;
    private PlanCacheService planCacheService;

    private final Plan selfHostedPlan = Plan.builder().name(SelfHostedMode.PLAN_NAME).build();
    private final Plan starterPlan = Plan.builder().name(Plan.DEFAULT_PLAN_NAME).build();

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        planRepository = mock(PlanRepository.class);
        jwtService = mock(JwtService.class);
        refreshTokenService = mock(RefreshTokenService.class);
        userDetailsService = mock(CustomUserDetailsService.class);
        verificationTokenService = mock(VerificationTokenService.class);
        authMailService = mock(AuthMailService.class);
        planCacheService = mock(PlanCacheService.class);

        when(planRepository.findByName(SelfHostedMode.PLAN_NAME)).thenReturn(Optional.of(selfHostedPlan));
        when(planRepository.findByName(Plan.DEFAULT_PLAN_NAME)).thenReturn(Optional.of(starterPlan));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userDetailsService.loadUserByUsername(anyString())).thenReturn(mock(UserDetails.class));
        when(jwtService.generateAccessToken(any())).thenReturn("access");
        when(refreshTokenService.create(anyString())).thenReturn("refresh");
        when(verificationTokenService.createVerificationToken(any())).thenReturn("verify-token");
    }

    private AuthService service(boolean selfHosted, boolean allowRegistration) {
        SelfHostedMode mode = new SelfHostedMode(selfHosted, allowRegistration, "", false);
        when(planCacheService.defaultPlanName())
                .thenReturn(selfHosted ? SelfHostedMode.PLAN_NAME : Plan.DEFAULT_PLAN_NAME);
        return new AuthService(userRepository, planRepository, mock(PasswordEncoder.class), jwtService,
                refreshTokenService, mock(TokenBlacklistService.class), mock(AuthenticationManager.class),
                userDetailsService, mock(AuditService.class), mock(LoginRateLimitService.class),
                mock(OrganizationService.class), verificationTokenService, authMailService,
                mock(WizardService.class), mode, planCacheService);
    }

    private static RegisterRequest request(String email) {
        return new RegisterRequest("Ada", email, "password123", null, null, false, true, "en", null);
    }

    private User savedUser() {
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, org.mockito.Mockito.atLeastOnce()).save(captor.capture());
        return captor.getValue();
    }

    @Test
    void firstSelfHostedAccountBecomesVerifiedSuperAdminAndIsLoggedIn() {
        when(userRepository.count()).thenReturn(0L);

        RegisterResponse response = service(true, false).register(request("admin@example.com"), "127.0.0.1");

        assertThat(response.verificationRequired()).isFalse();
        assertThat(response.auth()).isNotNull();
        assertThat(response.auth().accessToken()).isEqualTo("access");
        User user = savedUser();
        assertThat(user.isEmailVerified()).isTrue();
        assertThat(user.getRole()).isEqualTo(Role.ADMIN);
        assertThat(user.getStaffRole()).isEqualTo(StaffRole.SUPER_ADMIN);
        assertThat(user.getPlan()).isSameAs(selfHostedPlan);
        verify(authMailService, never()).sendVerificationEmail(any(), anyString(), any());
    }

    @Test
    void laterSelfHostedAccountsAreVerifiedRegularUsers() {
        when(userRepository.count()).thenReturn(1L);

        RegisterResponse response = service(true, true).register(request("member@example.com"), "127.0.0.1");

        assertThat(response.auth()).isNotNull();
        User user = savedUser();
        assertThat(user.isEmailVerified()).isTrue();
        assertThat(user.getRole()).isEqualTo(Role.USER);
        assertThat(user.getStaffRole()).isNull();
    }

    @Test
    void closedRegistrationRejectsEveryoneAfterTheFirstAccount() {
        when(userRepository.count()).thenReturn(1L);

        assertThatThrownBy(() -> service(true, false).register(request("late@example.com"), "127.0.0.1"))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("disabled");
        verify(userRepository, never()).save(any());
    }

    @Test
    void hostedSaasStillRequiresEmailVerification() {
        when(userRepository.count()).thenReturn(0L);

        RegisterResponse response = service(false, true).register(request("user@example.com"), "127.0.0.1");

        assertThat(response.verificationRequired()).isTrue();
        assertThat(response.auth()).isNull();
        User user = savedUser();
        assertThat(user.isEmailVerified()).isFalse();
        assertThat(user.getStaffRole()).isNull();
        assertThat(user.getPlan()).isSameAs(starterPlan);
        verify(authMailService).sendVerificationEmail(any(), anyString(), any());
    }
}
