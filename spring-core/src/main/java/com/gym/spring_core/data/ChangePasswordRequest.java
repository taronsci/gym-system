package com.gym.spring_core.data;

import jakarta.validation.constraints.NotBlank;

public record ChangePasswordRequest (
        @NotBlank(message = "username must be specified")
        String username,

        @NotBlank(message = "old password must be specified")
        String oldPassword,

        @NotBlank(message = "new password must be specified")
        String newPassword
){
}
