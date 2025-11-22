package com.acme.lmp.auth.dto;

import com.acme.lmp.auth.Role;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank
    private String username;
    @NotBlank
    private String password;
    private Role role = Role.MEMBER;
}
