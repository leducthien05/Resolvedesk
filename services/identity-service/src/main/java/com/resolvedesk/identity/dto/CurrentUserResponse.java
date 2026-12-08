package com.resolvedesk.identity.dto;

import java.util.List;

public record CurrentUserResponse(
        String userId,
        List<String> roles,
        List<String> permissions
) {
}