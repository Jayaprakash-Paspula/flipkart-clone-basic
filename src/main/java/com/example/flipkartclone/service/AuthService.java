package com.example.flipkartclone.service;

import com.example.flipkartclone.dto.AuthResponse;
import com.example.flipkartclone.dto.LoginRequest;
import com.example.flipkartclone.dto.RegisterRequest;
import com.example.flipkartclone.entity.Cart;
import com.example.flipkartclone.entity.User;
import com.example.flipkartclone.exception.BadRequestException;
import com.example.flipkartclone.exception.ResourceNotFoundException;
import com.example.flipkartclone.exception.UnauthorizedException;
import com.example.flipkartclone.repository.CartRepository;
import com.example.flipkartclone.repository.UserRepository;
import com.example.flipkartclone.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    public AuthResponse register(RegisterRequest registerRequest) {
        logger.info("Registering user with email: {}", registerRequest.getEmail());

        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new BadRequestException("Email already exists: " + registerRequest.getEmail());
        }

        User user = User.builder()
                .email(registerRequest.getEmail())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .phone(registerRequest.getPhone())
                .role(User.UserRole.USER)
                .active(true)
                .build();

        user = userRepository.save(user);

        // Create cart for user
        Cart cart = Cart.builder()
                .user(user)
                .build();
        cartRepository.save(cart);

        logger.info("User registered successfully: {}", user.getEmail());

        String token = tokenProvider.generateTokenFromUsername(user.getEmail());
        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole().toString())
                .build();
    }

    public AuthResponse login(LoginRequest loginRequest) {
        logger.info("User login attempt with email: {}", loginRequest.getEmail());

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            User user = userRepository.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            String token = tokenProvider.generateToken(authentication);

            logger.info("User logged in successfully: {}", user.getEmail());

            return AuthResponse.builder()
                    .token(token)
                    .userId(user.getId())
                    .email(user.getEmail())
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .role(user.getRole().toString())
                    .build();

        } catch (Exception ex) {
            logger.error("Authentication failed for email: {}", loginRequest.getEmail());
            throw new UnauthorizedException("Invalid email or password");
        }
    }

    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    public User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
    }

    public void updateUser(Long userId, User userDetails) {
        User user = getUserById(userId);

        if (userDetails.getAddress() != null) {
            user.setAddress(userDetails.getAddress());
        }
        if (userDetails.getCity() != null) {
            user.setCity(userDetails.getCity());
        }
        if (userDetails.getState() != null) {
            user.setState(userDetails.getState());
        }
        if (userDetails.getZipCode() != null) {
            user.setZipCode(userDetails.getZipCode());
        }
        if (userDetails.getPhone() != null) {
            user.setPhone(userDetails.getPhone());
        }

        userRepository.save(user);
        logger.info("User updated successfully: {}", user.getEmail());
    }
}

