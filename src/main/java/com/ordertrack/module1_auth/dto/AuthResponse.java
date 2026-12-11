package com.ordertrack.module1_auth.dto;

import com.ordertrack.common.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthResponse {
    private final String token;
    private final Long userId;
    private final String name;
    private final Role role;
}
