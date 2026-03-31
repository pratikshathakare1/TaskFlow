package com.infy.taskmsystem.user.admin.dto;

public record UserLiteResponse(
    Long id,
    String fullName,
    String email
) {}