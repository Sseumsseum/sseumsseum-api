package com.sseumsseum.api.auth.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthResponse {

    private String accessToken;
    private String tokenType = "Bearer";
    private String nickname;

    public AuthResponse(String accessToken, String nickname) {
        this.accessToken = accessToken;
        this.nickname = nickname;
    }
}
