package com.sseumsseum.api.auth.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.sseumsseum.api.auth.dto.AuthResponse;
import com.sseumsseum.api.auth.dto.LoginRequest;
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
        if (memberRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }

        if (memberRepository.existsByNickname(request.getNickname())) {
            throw new BusinessException(ErrorCode.DUPLICATE_NICKNAME);
        }

        Member member = Member.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .nickname(request.getNickname())
                .build();

        memberRepository.save(member);
        String token = tokenProvider.generateToken(member.getEmail());
        return new AuthResponse(token, member.getNickname());
    }

    public AuthResponse login(LoginRequest request) {

        // 내부적으로 UserDetailsService의 loadUserByUsername 호출
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String token = tokenProvider.generateToken(authentication.getName());
        Member member = memberRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        return new AuthResponse(token, member.getNickname());
    }
}
