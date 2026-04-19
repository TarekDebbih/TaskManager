package com.tdeb.taskmanager.auth;

import com.tdeb.taskmanager.auth.dto.AuthResponse;
import com.tdeb.taskmanager.auth.dto.LoginRequest;
import com.tdeb.taskmanager.auth.dto.RegisterRequest;
import com.tdeb.taskmanager.common.exception.ConflictException;
import com.tdeb.taskmanager.user.User;
import com.tdeb.taskmanager.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    UserRepository userRepository;

    JwtService jwtService;
    PasswordEncoder passwordEncoder;

    @InjectMocks
    AuthService authService;

    @BeforeEach
    void setup() {
        passwordEncoder = new BCryptPasswordEncoder();
        jwtService = new JwtService("this-is-a-32-byte-minimum-secret-for-tests-123456", 60_000L);
        authService = new AuthService(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void registerCreatesUserAndReturnsToken() {
        when(userRepository.existsByEmailIgnoreCase("new@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        AuthResponse res = authService.register(new RegisterRequest("new@example.com", "New User", "secret12"));

        assertThat(res.token()).isNotBlank();
        assertThat(res.user().email()).isEqualTo("new@example.com");
        assertThat(jwtService.isValid(res.token())).isTrue();
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(userRepository.existsByEmailIgnoreCase("dup@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequest("dup@example.com", "Dup", "secret12")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void loginReturnsTokenOnValidCredentials() {
        User existing = new User();
        existing.setId(UUID.randomUUID());
        existing.setEmail("ok@example.com");
        existing.setFullName("OK User");
        existing.setPasswordHash(passwordEncoder.encode("secret12"));
        when(userRepository.findByEmailIgnoreCase("ok@example.com")).thenReturn(Optional.of(existing));

        AuthResponse res = authService.login(new LoginRequest("ok@example.com", "secret12"));

        assertThat(res.token()).isNotBlank();
    }

    @Test
    void loginRejectsBadPassword() {
        User existing = new User();
        existing.setId(UUID.randomUUID());
        existing.setEmail("ok@example.com");
        existing.setFullName("OK User");
        existing.setPasswordHash(passwordEncoder.encode("secret12"));
        when(userRepository.findByEmailIgnoreCase("ok@example.com")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> authService.login(new LoginRequest("ok@example.com", "wrongpass")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void loginRejectsUnknownUser() {
        when(userRepository.findByEmailIgnoreCase(anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("missing@example.com", "secret12")))
                .isInstanceOf(BadCredentialsException.class);
    }
}
