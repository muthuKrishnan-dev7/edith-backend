package com.backend.Users.OTP;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(name = "app.otp.provider", havingValue = "log", matchIfMissing = true)
public class LogOtpSender implements OtpSender {
    @Override
    public void send(String phone, String otp) {
        log.warn("DEV ONLY: OTP for {} is {}", phone, otp);
    }
}