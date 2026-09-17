package com.sseumsseum.api.paymentmethod.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sseumsseum.api.common.BusinessException;
import com.sseumsseum.api.common.ErrorCode;
import com.sseumsseum.api.member.repository.MemberRepository;
import com.sseumsseum.api.paymentmethod.dto.PaymentMethodResponse;
import com.sseumsseum.api.paymentmethod.repository.PaymentMethodRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentMethodService {

    private final PaymentMethodRepository paymentMethodRepository;
    private final MemberRepository memberRepository;

    public List<PaymentMethodResponse> getPaymentMethods() {
        Long currentMemberIdx = getCurrentMemberIdx();
        return paymentMethodRepository.findByMemberIsNullOrMember_Idx(currentMemberIdx).stream()
                .map(PaymentMethodResponse::of)
                .collect(Collectors.toList());
    }

    private Long getCurrentMemberIdx() {
        // SecurityContextHolder를 사용하여 현재 인증된 사용자의 이메일을 가져옵니다. name() 메서드는 인증된 사용자의
        // 이름(이메일)을 반환합니다. 이게 신기하다는 거임. 이름을 조회하는데 왜 이메일이 나오는거지? 아마도 스프링 시큐리티에서 인증된 사용자의
        // 이름을 이메일로 설정했기 때문일거임.
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return memberRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND))
                .getIdx();
    }
}
