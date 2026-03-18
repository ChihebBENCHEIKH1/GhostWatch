package com.ghostwatch.incident.service;

import com.ghostwatch.incident.config.JwtService;
import com.ghostwatch.incident.dto.AuthRequest;
import com.ghostwatch.incident.dto.RegisterRequest;
import com.ghostwatch.incident.model.Role;
import com.ghostwatch.incident.model.User;
import com.ghostwatch.incident.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private AuthenticationManager authenticationManager;

    @InjectMocks private AuthService authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@ghostwatch.io")
                .password("encoded_password")
                .fullName("Test User")
                .role(Role.ENGINEER)
                .build();
    }

    @Nested
    @DisplayName("Register")
    class RegisterTests {

        @Test
        @DisplayName("should register new user and return tokens")
        void registerSuccess() {
            var request = new RegisterRequest();
            request.setFullName("Test User");
            request.setEmail("test@ghostwatch.io");
            request.setPassword("password123");

            when(userRepository.existsByEmail(any())).thenReturn(false);
            when(passwordEncoder.encode(any())).thenReturn("encoded_password");
            when(userRepository.save(any())).thenReturn(testUser);
            when(jwtService.generateToken(any(User.class))).thenReturn("access_token");
            when(jwtService.generateRefreshToken(any(User.class))).thenReturn("refresh_token");

            var response = authService.register(request);

            assertThat(response.getAccessToken()).isEqualTo("access_token");
            assertThat(response.getRefreshToken()).isEqualTo("refresh_token");
            assertThat(response.getEmail()).isEqualTo("test@ghostwatch.io");
            assertThat(response.getRole()).isEqualTo("ENGINEER");

            ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
            verify(userRepository).save(userCaptor.capture());
            assertThat(userCaptor.getValue().getRole()).isEqualTo(Role.ENGINEER);
        }

        @Test
        @DisplayName("should throw when email already exists")
        void registerDuplicateEmail() {
            var request = new RegisterRequest();
            request.setEmail("existing@ghostwatch.io");
            request.setPassword("password123");
            request.setFullName("Existing User");

            when(userRepository.existsByEmail("existing@ghostwatch.io")).thenReturn(true);

            assertThatThrownBy(() -> authService.register(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Email already registered");

            verify(userRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Authenticate")
    class AuthenticateTests {

        @Test
        @DisplayName("should authenticate and return tokens")
        void authenticateSuccess() {
            var request = new AuthRequest();
            request.setEmail("test@ghostwatch.io");
            request.setPassword("password123");

            when(userRepository.findByEmail("test@ghostwatch.io")).thenReturn(Optional.of(testUser));
            when(jwtService.generateToken(any(User.class))).thenReturn("access_token");
            when(jwtService.generateRefreshToken(any(User.class))).thenReturn("refresh_token");

            var response = authService.authenticate(request);

            assertThat(response.getAccessToken()).isEqualTo("access_token");
            assertThat(response.getFullName()).isEqualTo("Test User");
            verify(authenticationManager).authenticate(
                    any(UsernamePasswordAuthenticationToken.class)
            );
        }

        @Test
        @DisplayName("should throw on bad credentials")
        void authenticateBadCredentials() {
            var request = new AuthRequest();
            request.setEmail("test@ghostwatch.io");
            request.setPassword("wrong");

            when(authenticationManager.authenticate(any()))
                    .thenThrow(new BadCredentialsException("Bad credentials"));

            assertThatThrownBy(() -> authService.authenticate(request))
                    .isInstanceOf(BadCredentialsException.class);
        }
    }
}
