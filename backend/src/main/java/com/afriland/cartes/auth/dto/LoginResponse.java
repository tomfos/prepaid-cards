package com.afriland.cartes.auth.dto;

public record LoginResponse(String token, SessionDto session) {
}
