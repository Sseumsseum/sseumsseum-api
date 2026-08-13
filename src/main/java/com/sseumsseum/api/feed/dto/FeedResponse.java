package com.sseumsseum.api.feed.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sseumsseum.api.ledger.entity.Ledger;
import com.sseumsseum.api.member.entity.Member;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class FeedResponse {

    private Long ledgerIdx;
    private String name;
    private Integer amount;
    private String category;
    private LocalDateTime date;
    private String memo;
    private Writer writer;
    private Long heartCount;
    private boolean isHearted;
    private Long commentCount;
    private List<String> images;

    @JsonProperty("isHearted")
    public boolean isHearted() {
        return isHearted;
    }

    public static FeedResponse of(Ledger ledger, long heartCount, boolean isHearted, long commentCount, List<String> images) {
        return FeedResponse.builder()
                .ledgerIdx(ledger.getIdx())
                .name(ledger.getName())
                .amount(Boolean.TRUE.equals(ledger.getAmountPublicYn()) ? ledger.getAmount() : null)
                .category(ledger.getCategory().getName())
                .date(ledger.getDate())
                .memo(ledger.getMemo())
                .writer(Writer.from(ledger.getMember()))
                .heartCount(heartCount)
                .isHearted(isHearted)
                .commentCount(commentCount)
                .images(images)
                .build();
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class Writer {
        private String nickname;
        private String profileImg;

        public static Writer from(Member member) {
            return Writer.builder()
                    .nickname(member.getNickname())
                    .profileImg(member.getProfileImg())
                    .build();
        }
    }
}
