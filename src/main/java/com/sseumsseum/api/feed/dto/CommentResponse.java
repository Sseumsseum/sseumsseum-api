package com.sseumsseum.api.feed.dto;

import java.time.LocalDateTime;
import java.util.List;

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
    private LocalDateTime createdAt;
    private List<CommentResponse> replies;

    public static CommentResponse of(Comment comment, long heartCount, boolean isHearted, List<CommentResponse> replies) {
        return CommentResponse.builder()
                .commentIdx(comment.getIdx())
                .content(comment.getContent())
                .writer(FeedResponse.Writer.from(comment.getMember()))
                .heartCount(heartCount)
                .isHearted(isHearted)
                .createdAt(comment.getCreatedAt())
                .replies(replies)
                .build();
    }
}
