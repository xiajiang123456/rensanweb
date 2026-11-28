package com.ninja.hub.dto;

public record LoginResponse(String token, String username, String nickname, String role) {
}
