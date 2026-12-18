package com.backend.Users.User.DTOs;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)      // "otp" disappears from the JSON when null
public record OtpSendResponse(String message, String otp) {}