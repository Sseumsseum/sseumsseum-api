package com.sseumsseum.api.feed.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentCreateRequest {

    @NotBlank
    private String content;

    private Long parentCommentIdx;
}
