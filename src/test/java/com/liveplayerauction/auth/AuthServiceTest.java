package com.liveplayerauction.auth;

import com.liveplayerauction.security.JwtService;
import com.liveplayerauction.user.Role;
import com.liveplayerauction.user.User;
import com.liveplayerauction.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_savesUserWithHashedPassword_andReturnsToken() {
        RegisterRequest request =
                new RegisterRequest("Owner", "owner@test.com", "owner123", Role.TEAM_OWNER);

        when(userRepository.existsByEmail("owner@test.com")).thenReturn(false);
        when(passwordEncoder.encode("owner123")).thenReturn("HASHED");
        when(jwtService.generateToken("owner@test.com", "TEAM_OWNER")).thenReturn("token123");

        AuthResponse response = authService.register(request);

        assertEquals("token123", response.token());
        assertEquals("owner@test.com", response.email());
        assertEquals("TEAM_OWNER", response.role());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_throwsWhenEmailAlreadyExists() {
        RegisterRequest request =
                new RegisterRequest("Admin", "admin@test.com", "admin123", Role.ADMIN);

        when(userRepository.existsByEmail("admin@test.com")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.register(request));

        assertEquals("Email already registered", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_throwsWhenRoleIsAdmin() {
        RegisterRequest request =
                new RegisterRequest("Hacker", "hacker@test.com", "secret123", Role.ADMIN);

        assertThrows(IllegalArgumentException.class, () -> authService.register(request));

        verify(userRepository, never()).save(any());
    }

    @Test
    void login_returnsToken_whenPasswordMatches() {
        User user = User.builder().email("admin@test.com").password("HASHED")
                .role(Role.ADMIN).build();

        when(userRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("admin123", "HASHED")).thenReturn(true);
        when(jwtService.generateToken("admin@test.com", "ADMIN")).thenReturn("token123");

        AuthResponse response = authService.login(new LoginRequest("admin@test.com", "admin123"));

        assertEquals("token123", response.token());
    }

    @Test
    void login_throwsWhenPasswordIsWrong() {
        User user = User.builder().email("admin@test.com").password("HASHED")
                .role(Role.ADMIN).build();

        when(userRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "HASHED")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> authService.login(new LoginRequest("admin@test.com", "wrong")));
    }

    @Test
    void login_throwsWhenEmailNotFound() {
        when(userRepository.findByEmail("nobody@test.com")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> authService.login(new LoginRequest("nobody@test.com", "x")));
    }
}