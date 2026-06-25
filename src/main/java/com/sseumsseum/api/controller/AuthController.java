package com.sseumsseum.api.controller;

import java.util.HashMap;
import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sseumsseum.api.payload.AuthResponse;
import com.sseumsseum.api.payload.LoginRequest;
import com.sseumsseum.api.payload.SignupRequest;
import com.sseumsseum.api.repository.UserRepository;
import com.sseumsseum.api.security.JwtTokenProvider;
import com.sseumsseum.api.service.CustomUserDetailsService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final CustomUserDetailsService userDetailsService;
    private final JwtTokenProvider tokenProvider;

    public AuthController(AuthenticationManager authenticationManager, UserRepository userRepository,
            CustomUserDetailsService userDetailsService, JwtTokenProvider tokenProvider) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.userDetailsService = userDetailsService;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signupRequest) {
        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            Map<String, String> body = new HashMap<>();
            body.put("message", "이미 사용 중인 이메일입니다.");
            return ResponseEntity.badRequest().body(body);
        }

        if (userRepository.existsByNickname(signupRequest.getNickname())) {
            Map<String, String> body = new HashMap<>();
            body.put("message", "이미 사용 중인 닉네임입니다.");
            return ResponseEntity.badRequest().body(body);
        }

        var newUser = userDetailsService.createMember(signupRequest);
        String token = tokenProvider.generateToken(newUser.getEmail());
        return ResponseEntity.ok(new AuthResponse(token, newUser.getNickname()));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = tokenProvider.generateToken(authentication.getName());

        var user = userRepository.findByEmail(loginRequest.getEmail()).orElseThrow();
        return ResponseEntity.ok(new AuthResponse(token, user.getNickname()));
    }
}
