package com.sseumsseum.api.feed.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class HeartResponse {

    private Long ledgerIdx;
    private long heartCount;
    private boolean hearted;

    public static HeartResponse of(Long ledgerIdx, long heartCount, boolean hearted) {
        return HeartResponse.builder()
                .ledgerIdx(ledgerIdx)
                .heartCount(heartCount)
                .hearted(hearted)
                .build();
    }
}
