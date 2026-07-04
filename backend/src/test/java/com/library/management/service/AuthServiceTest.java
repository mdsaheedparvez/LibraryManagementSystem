package com.library.management.service;

import com.library.management.dto.request.LoginRequest;
import com.library.management.dto.request.SignupRequest;
import com.library.management.dto.response.JwtResponse;
import com.library.management.entity.Role;
import com.library.management.entity.User;
import com.library.management.exception.DuplicateResourceException;
import com.library.management.mapper.UserMapper;
import com.library.management.repository.RoleRepository;
import com.library.management.repository.UserRepository;
import com.library.management.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private AuthService authService;

    private SignupRequest signupRequest;
    private Role studentRole;
    private User user;

    @BeforeEach
    void setUp() {
        signupRequest = SignupRequest.builder()
                .username("newuser")
                .email("newuser@test.com")
                .password("Password1@")
                .firstName("New")
                .lastName("User")
                .phone("+1234567890")
                .build();

        studentRole = Role.builder()
                .id(3L)
                .name(Role.RoleType.ROLE_STUDENT)
                .build();

        user = User.builder()
                .id(1L)
                .username("newuser")
                .email("newuser@test.com")
                .password("encodedPassword")
                .firstName("New")
                .lastName("User")
                .enabled(true)
                .roles(Set.of(studentRole))
                .build();
    }

    @Test
    void register_ShouldCreateUser_WhenUsernameAndEmailAreUnique() {
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("newuser@test.com")).thenReturn(false);
        when(roleRepository.findByName(Role.RoleType.ROLE_STUDENT)).thenReturn(Optional.of(studentRole));
        when(passwordEncoder.encode("Password1@")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(
                new com.library.management.security.UserPrincipal(1L, "newuser", "newuser@test.com",
                        "encodedPassword", "New", "User", true, true, Set.of()));
        when(jwtTokenProvider.generateAccessToken(any())).thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken(1L)).thenReturn("refresh-token");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        JwtResponse response = authService.register(signupRequest);

        assertThat(response).isNotNull();
        assertThat(response.getAccessToken()).isEqualTo("access-token");
        verify(userRepository, times(2)).save(any(User.class));
    }

    @Test
    void register_ShouldThrowException_WhenUsernameExists() {
        when(userRepository.existsByUsername("newuser")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(signupRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void register_ShouldThrowException_WhenEmailExists() {
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("newuser@test.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(signupRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");
    }
}
