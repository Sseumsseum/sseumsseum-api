package com.sseumsseum.api.paymentmethod.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sseumsseum.api.common.ApiResponse;
import com.sseumsseum.api.paymentmethod.dto.PaymentMethodResponse;
import com.sseumsseum.api.paymentmethod.service.PaymentMethodService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payment-methods")
public class PaymentMethodController {

    private final PaymentMethodService paymentMethodService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentMethodResponse>>> getPaymentMethods() {
        return ResponseEntity.ok(ApiResponse.success("결제 수단 목록 조회에 성공했습니다.", paymentMethodService.getPaymentMethods()));
    }
}
