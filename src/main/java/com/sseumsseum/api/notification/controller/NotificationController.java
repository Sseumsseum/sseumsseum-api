package com.sseumsseum.api.notification.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sseumsseum.api.common.ApiResponse;
import com.sseumsseum.api.notification.dto.NotificationResponse;
import com.sseumsseum.api.notification.service.NotificationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private static final int MAX_SIZE = 50;

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getNotifications(@RequestParam(required = false) Long cursor, @RequestParam(defaultValue = "20") int size) {
        int clampedSize = Math.min(Math.max(size, 1), MAX_SIZE);
        return ResponseEntity.ok(ApiResponse.success("알림 목록 조회에 성공했습니다.", notificationService.getNotifications(cursor, clampedSize)));
    }
}
