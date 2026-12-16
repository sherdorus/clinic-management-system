package io.sherdor.clinicmanagementsystem.dto.response;

public record LoginResponse (String accessToken, String TokenType, long expiresIn){}