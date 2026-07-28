package com.sseumsseum.api.category.dto;

import com.sseumsseum.api.category.entity.Category;
import com.sseumsseum.api.ledger.entity.LedgerType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class CategoryResponse {

    private Long idx;
    private LedgerType groupType;
    private String name;

    public static CategoryResponse of(Category category) {
        return CategoryResponse.builder().idx(category.getIdx()).groupType(category.getGroupType()).name(category.getName()).build();
    }
}
