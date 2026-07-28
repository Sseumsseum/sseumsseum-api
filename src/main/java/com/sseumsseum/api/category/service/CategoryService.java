package com.sseumsseum.api.category.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sseumsseum.api.category.dto.CategoryResponse;
import com.sseumsseum.api.category.repository.CategoryRepository;
import com.sseumsseum.api.common.BusinessException;
import com.sseumsseum.api.common.ErrorCode;
import com.sseumsseum.api.ledger.entity.LedgerType;
import com.sseumsseum.api.member.repository.MemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final MemberRepository memberRepository;

    public List<CategoryResponse> getCategories(LedgerType groupType) {
        Long currentMemberIdx = getCurrentMemberIdx();
        return categoryRepository.findByGroupType(groupType, currentMemberIdx).stream()
                .map(CategoryResponse::of)
                .collect(Collectors.toList());
    }

    private Long getCurrentMemberIdx() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return memberRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND))
                .getIdx();
    }
}
