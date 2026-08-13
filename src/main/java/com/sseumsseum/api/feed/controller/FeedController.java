package com.sseumsseum.api.feed.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sseumsseum.api.common.ApiResponse;
import com.sseumsseum.api.feed.dto.FeedDetailResponse;
import com.sseumsseum.api.feed.dto.FeedResponse;
import com.sseumsseum.api.feed.dto.HeartResponse;
import com.sseumsseum.api.feed.service.FeedService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/feeds")
@RequiredArgsConstructor
public class FeedController {

    private static final int MAX_SIZE = 50;

    private final FeedService feedService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<FeedResponse>>> getFeeds(@RequestParam(required = false) Long cursor, @RequestParam(defaultValue = "10") int size) {
        int clampedSize = Math.min(Math.max(size, 1), MAX_SIZE);
        return ResponseEntity.ok(ApiResponse.success("피드 목록 조회에 성공했습니다.", feedService.getFeeds(cursor, clampedSize)));
    }

    @GetMapping("/{ledgerIdx}")
    public ResponseEntity<ApiResponse<FeedDetailResponse>> getFeedDetail(@PathVariable Long ledgerIdx) {
        return ResponseEntity.ok(ApiResponse.success("피드 상세 조회에 성공했습니다.", feedService.getFeedDetail(ledgerIdx)));
    }

    @PostMapping("/{ledgerIdx}/hide")
    public ResponseEntity<ApiResponse<Void>> hideFeed(@PathVariable Long ledgerIdx) {
        feedService.hideFeed(ledgerIdx);
        return ResponseEntity.ok(ApiResponse.success("게시글이 숨겨졌습니다"));
    }

    @DeleteMapping("/{ledgerIdx}/hide")
    public ResponseEntity<ApiResponse<Void>> unhideFeed(@PathVariable Long ledgerIdx) {
        feedService.unhideFeed(ledgerIdx);
        return ResponseEntity.ok(ApiResponse.success("게시글이 표시됩니다"));
    }

    @PostMapping("/{ledgerIdx}/heart")
    public ResponseEntity<ApiResponse<HeartResponse>> likeFeed(@PathVariable Long ledgerIdx) {
        return ResponseEntity.ok(ApiResponse.success("좋아요를 눌렀습니다.", feedService.likeFeed(ledgerIdx)));
    }

    @DeleteMapping("/{ledgerIdx}/heart")
    public ResponseEntity<ApiResponse<HeartResponse>> unlikeFeed(@PathVariable Long ledgerIdx) {
        return ResponseEntity.ok(ApiResponse.success("좋아요를 취소했습니다.", feedService.unlikeFeed(ledgerIdx)));
    }
}
