package com.sseumsseum.api.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sseumsseum.api.auth.dto.AuthResponse;
import com.sseumsseum.api.auth.dto.LoginRequest;
import com.sseumsseum.api.auth.dto.SignupRequest;
import com.sseumsseum.api.auth.service.CustomUserDetailsService;
import com.sseumsseum.api.common.ApiResponse;
import com.sseumsseum.api.member.entity.Member;
import com.sseumsseum.api.member.repository.MemberRepository;
import com.sseumsseum.api.security.JwtTokenProvider;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final MemberRepository userRepository;
    private final CustomUserDetailsService userDetailsService;
    private final JwtTokenProvider tokenProvider;

    public AuthController(AuthenticationManager authenticationManager, MemberRepository userRepository,
            CustomUserDetailsService userDetailsService, JwtTokenProvider tokenProvider) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.userDetailsService = userDetailsService;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<AuthResponse>> registerUser(@Valid @RequestBody SignupRequest signupRequest) {
        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            return ResponseEntity.badRequest().body(ApiResponse.failure("이미 사용 중인 이메일입니다."));
        }

        if (userRepository.existsByNickname(signupRequest.getNickname())) {
            return ResponseEntity.badRequest().body(ApiResponse.failure("이미 사용 중인 닉네임입니다."));
        }

        Member newUser = userDetailsService.createMember(signupRequest);
        String token = tokenProvider.generateToken(newUser.getEmail());
        AuthResponse authResponse = new AuthResponse(token, newUser.getNickname());
        return ResponseEntity
                .ok(ApiResponse.success("회원가입이 성공적으로 완료되었습니다.", authResponse));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = tokenProvider.generateToken(authentication.getName());

        Member user = userRepository.findByEmail(loginRequest.getEmail()).orElseThrow();
        AuthResponse authResponse = new AuthResponse(token, user.getNickname());
        return ResponseEntity.ok(ApiResponse.success("로그인에 성공했습니다.", authResponse));
    }
}
