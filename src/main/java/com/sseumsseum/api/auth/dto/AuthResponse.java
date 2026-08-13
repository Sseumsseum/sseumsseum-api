package com.sseumsseum.api.auth.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthResponse {

    private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";
    private String nickname;
    private String profileImg;

    public AuthResponse(String accessToken, String refreshToken, String nickname, String profileImg) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.nickname = nickname;
        this.profileImg = profileImg;
    }
}
