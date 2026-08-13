package com.sseumsseum.api.auth.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.sseumsseum.api.auth.dto.AuthResponse;
import com.sseumsseum.api.auth.dto.LoginRequest;
import com.sseumsseum.api.auth.dto.RefreshRequest;
import com.sseumsseum.api.auth.dto.RefreshResponse;
import com.sseumsseum.api.auth.dto.SignupRequest;
import com.sseumsseum.api.common.BusinessException;
import com.sseumsseum.api.common.ErrorCode;
import com.sseumsseum.api.member.entity.Member;
import com.sseumsseum.api.member.repository.MemberRepository;
import com.sseumsseum.api.security.JwtTokenProvider;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final MemberRepository memberRepository;
    private final JwtTokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse signup(SignupRequest request) {
        if (memberRepository.existsByEmail(request.getEmail()))
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);

        if (memberRepository.existsByNickname(request.getNickname()))
            throw new BusinessException(ErrorCode.DUPLICATE_NICKNAME);

        Member member = Member.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .nickname(request.getNickname())
                .build();

        memberRepository.save(member);

        String accessToken = tokenProvider.generateAccessToken(member.getEmail());
        String refreshToken = tokenProvider.generateRefreshToken(member.getEmail());

        return new AuthResponse(accessToken, refreshToken, member.getNickname(), member.getProfileImg());
    }

    public AuthResponse login(LoginRequest request) {

        Authentication authentication;
        
        try {
            authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (AuthenticationException e) {
            throw new BusinessException(ErrorCode.INVALID_PASSWORD);
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);

        Member member = memberRepository.findByEmail(request.getEmail()).orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        String accessToken = tokenProvider.generateAccessToken(authentication.getName());
        String refreshToken = tokenProvider.generateRefreshToken(authentication.getName());

        return new AuthResponse(accessToken, refreshToken, member.getNickname(), member.getProfileImg());
    }

    public RefreshResponse refresh(RefreshRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!tokenProvider.validateRefreshToken(refreshToken))
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);

        String email = tokenProvider.getUsernameFromToken(refreshToken);
        Member member = memberRepository.findByEmail(email).orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
        String newAccessToken = tokenProvider.generateAccessToken(member.getEmail());

        return new RefreshResponse(newAccessToken, refreshToken, member.getNickname(), member.getProfileImg());
    }
}
