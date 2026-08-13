package com.sseumsseum.api.notification.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sseumsseum.api.common.BusinessException;
import com.sseumsseum.api.common.ErrorCode;
import com.sseumsseum.api.member.repository.MemberRepository;
import com.sseumsseum.api.notification.dto.NotificationResponse;
import com.sseumsseum.api.notification.repository.NotificationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final MemberRepository memberRepository;

    public List<NotificationResponse> getNotifications(Long cursor, int size) {
        Long currentMemberIdx = getCurrentMemberIdx();

        Pageable pageable = PageRequest.of(0, size);
        return notificationRepository.findList(currentMemberIdx, cursor, pageable)
                .stream()
                .map(NotificationResponse::of)
                .collect(Collectors.toList());
    }

    private Long getCurrentMemberIdx() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return memberRepository.findByEmail(email).orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND)).getIdx();
    }
}
