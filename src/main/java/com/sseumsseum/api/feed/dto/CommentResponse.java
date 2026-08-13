package com.sseumsseum.api.feed.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sseumsseum.api.feed.entity.Comment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class CommentResponse {

    private Long commentIdx;
    private String content;
    private FeedResponse.Writer writer;
    private Long heartCount;
    private boolean isHearted;
    private boolean isMine;
    private LocalDateTime createdAt;
    private List<CommentResponse> replies;

    @JsonProperty("isHearted")
    public boolean isHearted() {
        return isHearted;
    }

    @JsonProperty("isMine")
    public boolean isMine() {
        return isMine;
    }

    public static CommentResponse of(Comment comment, long heartCount, boolean isHearted, boolean isMine, List<CommentResponse> replies) {
        return CommentResponse.builder()
                .commentIdx(comment.getIdx())
                .content(comment.getContent())
                .writer(FeedResponse.Writer.from(comment.getMember()))
                .heartCount(heartCount)
                .isHearted(isHearted)
                .isMine(isMine)
                .createdAt(comment.getCreatedAt())
                .replies(replies)
                .build();
    }
}
