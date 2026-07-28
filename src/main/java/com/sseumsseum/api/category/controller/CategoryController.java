package com.sseumsseum.api.category.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sseumsseum.api.category.dto.CategoryResponse;
import com.sseumsseum.api.category.service.CategoryService;
import com.sseumsseum.api.common.ApiResponse;
import com.sseumsseum.api.ledger.entity.LedgerType;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getCategories(@RequestParam LedgerType groupType) {
        return ResponseEntity.ok(ApiResponse.success("카테고리 목록 조회에 성공했습니다.", categoryService.getCategories(groupType)));
    }
}
