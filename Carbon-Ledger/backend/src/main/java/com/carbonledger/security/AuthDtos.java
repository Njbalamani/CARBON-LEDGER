package com.carbonledger.security;

import com.carbonledger.common.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AuthDtos {
    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
    public record RegisterRequest(@NotBlank String fullName, @Email @NotBlank String email, @NotBlank String password,
                                  @NotNull Role role, java.util.UUID organizationId) {}
    public record AuthResponse(String token, String email, String fullName, String role, String roleLabel,
                               java.util.UUID organizationId, String organizationName) {}
    public record MeResponse(java.util.UUID id, String email, String fullName, String role, String roleLabel,
                             java.util.UUID organizationId, String organizationName) {}
}
