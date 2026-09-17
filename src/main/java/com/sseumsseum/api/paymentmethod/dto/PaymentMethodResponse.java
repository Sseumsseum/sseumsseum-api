package com.sseumsseum.api.paymentmethod.dto;

import com.sseumsseum.api.paymentmethod.entity.PaymentMethod;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class PaymentMethodResponse {

    private Long idx;
    private String name;

    public static PaymentMethodResponse of(PaymentMethod paymentMethod) {
        return PaymentMethodResponse.builder().idx(paymentMethod.getIdx()).name(paymentMethod.getName()).build();
    }
}
