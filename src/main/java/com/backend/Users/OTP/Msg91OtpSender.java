package com.backend.Users.OTP;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Slf4j
@Component
@ConditionalOnProperty(name = "app.otp.provider", havingValue = "msg91")
public class Msg91OtpSender implements OtpSender {

    private static final String URL =
            "https://control.msg91.com/api/v5/otp?template_id={t}&mobile={m}&authkey={a}&otp={o}&otp_expiry={e}";

    private final RestClient client;

    @Value("${msg91.auth-key}")
    private String authKey;

    @Value("${msg91.template-id}")
    private String templateId;

    public Msg91OtpSender() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.client = RestClient.builder().requestFactory(factory).build();
    }

    @Override
    public void send(String phone, String otp) {
        try {
            String body = client.post()
                    .uri(URL, templateId, "91" + phone, authKey, otp, 2)   // 2 = expiry in minutes
                    .retrieve()
                    .body(String.class);

            if (body == null || !body.contains("success")) {
                log.error("MSG91 did not accept the OTP for {}: {}", phone, body);
                throw new IllegalStateException("Could not send OTP. Please try again.");
            }
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            // do not log "e" itself: the error text can contain the URL with the auth key
            log.error("MSG91 call failed for {}: {}", phone, e.getClass().getSimpleName());
            throw new IllegalStateException("Could not send OTP. Please try again.");
        }
    }
}