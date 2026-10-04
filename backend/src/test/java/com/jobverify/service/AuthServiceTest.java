package com.jobverify.service;

import com.jobverify.config.MongoIdGenerator;
import com.jobverify.dto.AuthResponse;
import com.jobverify.dto.LoginRequest;
import com.jobverify.dto.RegisterRequest;
import com.jobverify.entity.ApplicantProfile;
import com.jobverify.entity.LongIdDocument;
import com.jobverify.entity.User;
import com.jobverify.repository.ApplicantProfileRepository;
import com.jobverify.repository.UserRepository;
import com.jobverify.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private UserRepository userRepository;
    private ApplicantProfileRepository profileRepository;
    private AuthenticationManager authenticationManager;
    private BCryptPasswordEncoder passwordEncoder;
    private JwtUtils jwtUtils;
    private AuthService authService;
    private User user;
    private int repositorySaves;
    private int profileSaves;
    private ApplicantProfile savedProfile;
    private int authenticationCalls;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret",
                "test-secret-key-with-at-least-32-characters");
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 86_400_000L);
        user = new User("existing-user", "user@example.test", "plain-password", User.Role.APPLICANT);
        user.setId(42L);
        repositorySaves = 0;
        profileSaves = 0;
        authenticationCalls = 0;

        userRepository = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "existsByUsername", "existsByEmail" -> false;
                    case "findByUsername" -> user.getUsername().equals(args[0])
                            ? Optional.of(user) : Optional.empty();
                    case "save" -> {
                        repositorySaves++;
                        user = (User) args[0];
                        yield user;
                    }
                    case "toString" -> "In-memory UserRepository test double";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> throw new UnsupportedOperationException(method.getName());
                });

        profileRepository = (ApplicantProfileRepository) Proxy.newProxyInstance(
                ApplicantProfileRepository.class.getClassLoader(),
                new Class<?>[]{ApplicantProfileRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "save" -> {
                        profileSaves++;
                        savedProfile = (ApplicantProfile) args[0];
                        yield savedProfile;
                    }
                    case "toString" -> "In-memory ApplicantProfileRepository test double";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> throw new UnsupportedOperationException(method.getName());
                });

        authenticationManager = authentication -> {
            authenticationCalls++;
            if (!passwordEncoder.matches((String) authentication.getCredentials(), user.getPassword())) {
                throw new BadCredentialsException("Invalid username or password");
            }
            return org.springframework.security.authentication.UsernamePasswordAuthenticationToken
                    .authenticated(user.getUsername(), null, List.of());
        };
        authService = new AuthService(userRepository, profileRepository, passwordEncoder, authenticationManager,
                jwtUtils, idGenerator());
    }

    @Test
    void loginMigratesLegacyPlaintextPasswordToBcrypt() {
        LoginRequest request = request("plain-password");

        AuthResponse response = authService.login(request);

        assertFalse(response.getToken().isBlank());
        assertEquals("existing-user", response.getUsername());
        assertTrue(passwordEncoder.matches("plain-password", user.getPassword()));
        assertEquals(1, repositorySaves);
        assertEquals(1, authenticationCalls);
    }

    @Test
    void loginRejectsWrongLegacyPasswordWithoutChangingStoredPassword() {
        LoginRequest request = request("wrong-password");

        assertThrows(BadCredentialsException.class, () -> authService.login(request));

        assertEquals("plain-password", user.getPassword());
        assertEquals(0, repositorySaves);
        assertEquals(0, authenticationCalls);
    }

    @Test
    void loginKeepsExistingBcryptPasswordAndDoesNotRewriteIt() {
        user.setPassword(passwordEncoder.encode("plain-password"));
        String encodedPassword = user.getPassword();

        AuthResponse response = authService.login(request("plain-password"));

        assertFalse(response.getToken().isBlank());
        assertEquals(encodedPassword, user.getPassword());
        assertEquals(0, repositorySaves);
        assertEquals(1, authenticationCalls);
    }

    @Test
    void registeringApplicantCreatesLinkedProfileImmediately() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("new-applicant");
        request.setEmail("new-applicant@example.test");
        request.setPassword("password123");
        request.setRole("APPLICANT");

        authService.register(request);

        assertEquals(1, repositorySaves);
        assertEquals(1, profileSaves);
        assertNotNull(savedProfile);
        assertSame(user, savedProfile.getUser());
        assertEquals(100L, savedProfile.getId());
    }

    @Test
    void registeringHrDoesNotCreateApplicantProfile() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("new-hr");
        request.setEmail("new-hr@example.test");
        request.setPassword("password123");
        request.setRole("HR");

        authService.register(request);

        assertEquals(1, repositorySaves);
        assertEquals(0, profileSaves);
    }

    private LoginRequest request(String password) {
        LoginRequest request = new LoginRequest();
        request.setUsername("existing-user");
        request.setPassword(password);
        return request;
    }

    private MongoIdGenerator idGenerator() {
        return new MongoIdGenerator(null) {
            private long nextId = 98L;

            @Override
            public <T extends LongIdDocument> T assignId(T document) {
                if (document.getId() == null) document.setId(++nextId);
                return document;
            }
        };
    }
}
