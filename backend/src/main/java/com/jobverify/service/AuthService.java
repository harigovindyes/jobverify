package com.jobverify.service;

import com.jobverify.dto.AuthResponse;
import com.jobverify.dto.LoginRequest;
import com.jobverify.dto.MessageResponse;
import com.jobverify.dto.RegisterRequest;
import com.jobverify.config.MongoIdGenerator;
import com.jobverify.entity.ApplicantProfile;
import com.jobverify.entity.User;
import com.jobverify.exception.BadRequestException;
import com.jobverify.repository.ApplicantProfileRepository;
import com.jobverify.repository.UserRepository;
import com.jobverify.security.JwtUtils;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.regex.Pattern;

@Service
public class AuthService {

    private static final Pattern BCRYPT_HASH =
            Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

    private final UserRepository userRepository;
    private final ApplicantProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final MongoIdGenerator mongoIdGenerator;

    public AuthService(UserRepository userRepository, ApplicantProfileRepository profileRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtUtils jwtUtils,
                       MongoIdGenerator mongoIdGenerator) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.mongoIdGenerator = mongoIdGenerator;
    }

    public MessageResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        User.Role role;
        try {
            role = User.Role.valueOf(request.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid role. Must be APPLICANT or HR");
        }

        User user = new User(
                request.getUsername(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),  // Password is hashed here
                role
        );

        User savedUser = userRepository.save(mongoIdGenerator.assignId(user));
        if (role == User.Role.APPLICANT) {
            ApplicantProfile profile = new ApplicantProfile(savedUser);
            profileRepository.save(mongoIdGenerator.assignId(profile));
        }
        return new MessageResponse("User registered successfully");
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        if (user.getPassword() == null) {
            throw new BadCredentialsException("Invalid username or password");
        }

        if (!isBcryptHash(user.getPassword())) {
            byte[] submittedPassword = request.getPassword().getBytes(StandardCharsets.UTF_8);
            byte[] storedPassword = user.getPassword().getBytes(StandardCharsets.UTF_8);
            if (!MessageDigest.isEqual(submittedPassword, storedPassword)) {
                throw new BadCredentialsException("Invalid username or password");
            }

            user.setPassword(passwordEncoder.encode(request.getPassword()));
            userRepository.save(user);
        }

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        String token = jwtUtils.generateToken(auth.getName());
        user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new BadRequestException("User not found"));

        return new AuthResponse(token, user.getUsername(), user.getEmail(),
                user.getRole().name(), user.getId());
    }

    private boolean isBcryptHash(String password) {
        return password != null && BCRYPT_HASH.matcher(password).matches();
    }
}
