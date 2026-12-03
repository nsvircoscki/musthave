package com.musthave.api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.musthave.api.entity.User;
import java.time.LocalDate;

public record UserResponse(
        Long id,
        String username,
        @JsonFormat(pattern = "dd/MM/yyyy") LocalDate birthDate,
        String photoUrl
) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getUsername(), u.getBirthDate(), u.getPhotoUrl());
    }
}
