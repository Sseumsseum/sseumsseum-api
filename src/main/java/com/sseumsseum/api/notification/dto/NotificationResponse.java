package com.sseumsseum.api.notification.dto;

import java.time.LocalDateTime;

import com.sseumsseum.api.member.entity.Member;
import com.sseumsseum.api.notification.entity.Notification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class NotificationResponse {

    private Long notificationIdx;
    private String type;
    private FromUser fromUser;
    private Long targetIdx;
    private String targetType;
    private boolean isRead;
    private LocalDateTime createdAt;

    public static NotificationResponse of(Notification notification) {
        return NotificationResponse.builder()
                .notificationIdx(notification.getIdx())
                .type(notification.getType().name())
                .fromUser(FromUser.from(notification.getFromMember()))
                .targetIdx(notification.getTargetIdx())
                .targetType(notification.getTargetType() != null ? notification.getTargetType().name() : null)
                .isRead(Boolean.TRUE.equals(notification.getIsRead()))
                .createdAt(notification.getCreatedAt())
                .build();
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class FromUser {
        private Long idx;
        private String nickname;
        private String profileImg;

        public static FromUser from(Member member) {
            return FromUser.builder()
                    .idx(member.getIdx())
                    .nickname(member.getNickname())
                    .profileImg(member.getProfileImg())
                    .build();
        }
    }
}
