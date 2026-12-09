package com.resolvedesk.identity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAgentRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Email is invalid")
        @Size(max = 150)
        String email,

        @NotBlank(message = "Full name is required")
        @Size(max = 150)
        String fullName,

        @NotBlank(message = "Temporary password is required")
        @Size(min = 8, max = 72)
        String temporaryPassword
) {
}