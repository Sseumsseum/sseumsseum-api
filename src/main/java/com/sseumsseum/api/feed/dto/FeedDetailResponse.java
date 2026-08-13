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
public class FeedDetailResponse {

    private Long ledgerIdx;
    private String name;
    private Integer amount;
    private String category;
    private LocalDateTime date;
    private String memo;
    private List<String> images;
    private Writer writer;
    private Long heartCount;
    private boolean isHearted;
    private Long commentCount;
    private List<CommentResponse> comments;

    @JsonProperty("isHearted")
    public boolean isHearted() {
        return isHearted;
    }

    public static FeedDetailResponse of(Ledger ledger, List<String> images, long heartCount, boolean isHearted, long commentCount, List<CommentResponse> comments) {
        return FeedDetailResponse.builder()
                .ledgerIdx(ledger.getIdx())
                .name(ledger.getName())
                .amount(Boolean.TRUE.equals(ledger.getAmountPublicYn()) ? ledger.getAmount() : null)
                .category(ledger.getCategory().getName())
                .date(ledger.getDate())
                .memo(ledger.getMemo())
                .images(images)
                .writer(Writer.from(ledger.getMember()))
                .heartCount(heartCount)
                .isHearted(isHearted)
                .commentCount(commentCount)
                .comments(comments)
                .build();
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class Writer {
        private Long idx;
        private String nickname;
        private String profileImg;

        public static Writer from(Member member) {
            return Writer.builder().idx(member.getIdx()).nickname(member.getNickname()).profileImg(member.getProfileImg()).build();
        }
    }
}
