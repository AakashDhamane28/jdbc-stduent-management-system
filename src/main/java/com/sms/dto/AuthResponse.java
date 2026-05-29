package com.sms.dto;

import com.sms.model.Role;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String username;
    private String displayName;
    private Role role;
    private String message;
}