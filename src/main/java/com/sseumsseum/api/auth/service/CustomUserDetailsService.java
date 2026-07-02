package com.sseumsseum.api.auth.service;

import java.util.Collections;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.sseumsseum.api.auth.dto.SignupRequest;
import com.sseumsseum.api.member.entity.Member;
import com.sseumsseum.api.member.repository.MemberRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final MemberRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomUserDetailsService(MemberRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Member member = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Member not found: " + email));

        GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_USER");
        String password = member.getPassword() != null ? member.getPassword() : "";
        return new org.springframework.security.core.userdetails.User(member.getEmail(), password,
                Collections.singleton(authority));
    }

    public Member createMember(SignupRequest signupRequest) {
        Member member = Member.builder()
                .email(signupRequest.getEmail())
                .nickname(signupRequest.getNickname())
                .password(passwordEncoder.encode(signupRequest.getPassword()))
                .build();
        return userRepository.save(member);
    }
}
