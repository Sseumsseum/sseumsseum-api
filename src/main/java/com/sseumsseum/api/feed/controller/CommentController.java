package com.sseumsseum.api.feed.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sseumsseum.api.common.ApiResponse;
import com.sseumsseum.api.feed.dto.CommentCreateRequest;
import com.sseumsseum.api.feed.dto.CommentCreateResponse;
import com.sseumsseum.api.feed.dto.CommentResponse;
import com.sseumsseum.api.feed.service.FeedService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class CommentController {

    private static final int MAX_SIZE = 50;

    private final FeedService feedService;

    @GetMapping("/api/ledgers/{ledgerIdx}/comments")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getComments(@PathVariable Long ledgerIdx, @RequestParam(required = false) Long cursor, @RequestParam(defaultValue = "10") int size) {
        int clampedSize = Math.min(Math.max(size, 1), MAX_SIZE);
        return ResponseEntity.ok(ApiResponse.success("댓글 목록 조회에 성공했습니다.", feedService.getComments(ledgerIdx, cursor, clampedSize)));
    }

    @PostMapping("/api/ledgers/{ledgerIdx}/comments")
    public ResponseEntity<ApiResponse<CommentCreateResponse>> createComment(
            @PathVariable Long ledgerIdx,
            @Valid @RequestBody CommentCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("댓글이 등록되었습니다.", feedService.createComment(ledgerIdx, request)));
    }

    @DeleteMapping("/api/comments/{commentIdx}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(@PathVariable Long commentIdx) {
        feedService.deleteComment(commentIdx);
        return ResponseEntity.ok(ApiResponse.success("댓글 삭제 완료"));
    }
}
