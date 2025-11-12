package com.example.casatrainning.usecase;

import com.example.casatrainning.domain.User;
import com.example.casatrainning.helper.JwtHelper;
import com.example.casatrainning.presentation.rest.dto.*;
import com.example.casatrainning.repository.pgsql.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtHelper jwtHelper;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, JwtHelper jwtHelper, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.jwtHelper = jwtHelper;
        this.passwordEncoder = passwordEncoder;
    }

    public CreateUserResponse register(CreateUserRequest request) {
        userRepository.findByEmail(request.getEmail())
                .ifPresent(u -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "User with this email already exists");
                });

        User user = User.builder()
                .userId(UUID.randomUUID())
                .email(request.getEmail())
                .name(request.getName())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        User savedUser = userRepository.save(user);

        return new CreateUserResponse(
                savedUser.getUserId().toString(),
                savedUser.getName(),
                savedUser.getEmail()
        );
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        String token = jwtHelper.generateToken(user);
        return new LoginResponse(token);
    }
}
