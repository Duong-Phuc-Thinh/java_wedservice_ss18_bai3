package com.milktea.order.dto;

import com.milktea.order.entity.User;

public record UserResponse(
        Long id,
        String phone,
        String email,
        String role
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getPhone(),
                user.getEmail(),
                user.getRole()
        );
    }
}
