package com.backend.Users.OTP;

public interface OtpSender {
    void send(String phone, String otp);
}
