package com.example.restaurant_system.auth.service;

import com.example.restaurant_system.auth.dto.AuthResponse;
import com.example.restaurant_system.auth.dto.LoginRequest;
import com.example.restaurant_system.auth.dto.RegisterRequest;
import com.example.restaurant_system.exception.DuplicateResourceException;
import com.example.restaurant_system.security.JwtService;
import com.example.restaurant_system.user.entity.User;
import com.example.restaurant_system.user.repository.UserRepository;
import com.example.restaurant_system.user.role.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateResourceException("Username already taken");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already registered");
        }

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.getRoles().add(Role.USER);   // دايماً USER، مش بنسيب العميل يختار role
        userRepository.save(user);

        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(user.getRoles().stream()
                        .map(r -> new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + r.name()))
                        .toList())
                .build();

        return buildResponse(user, jwtService.generateToken(userDetails));
    }

    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.usernameOrEmail(), request.password()));

        UserDetails userDetails = (UserDetails) auth.getPrincipal();

        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();

        return buildResponse(user, jwtService.generateToken(userDetails));
    }

    private AuthResponse buildResponse(User user, String token) {
        Set<String> roles = user.getRoles().stream().map(Enum::name).collect(Collectors.toSet());
        return new AuthResponse(token, "Bearer", user.getId(), user.getUsername(), roles);
    }
}