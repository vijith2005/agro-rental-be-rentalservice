package com.agroconnect.rental.security;

public record TokenUser(
        Long userId,
        String email,
        String role
) {
}
