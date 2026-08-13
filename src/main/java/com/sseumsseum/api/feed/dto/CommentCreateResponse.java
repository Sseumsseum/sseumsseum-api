package com.sseumsseum.api.feed.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sseumsseum.api.feed.entity.Comment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class CommentCreateResponse {

    private Long commentIdx;
    private String content;
    private FeedResponse.Writer writer;
    private Long heartCount;
    private boolean isMine;
    private LocalDateTime createdAt;

    @JsonProperty("isMine")
    public boolean isMine() {
        return isMine;
    }

    public static CommentCreateResponse of(Comment comment) {
        return CommentCreateResponse.builder()
                .commentIdx(comment.getIdx())
                .content(comment.getContent())
                .writer(FeedResponse.Writer.from(comment.getMember()))
                .heartCount(0L)
                .isMine(true)
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
