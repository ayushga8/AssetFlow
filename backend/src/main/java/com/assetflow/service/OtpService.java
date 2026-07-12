package com.assetflow.service;

import com.assetflow.exception.ApiException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {
    private final JavaMailSender mailSender;

    // ponytail: in-memory store, no DB table needed for hackathon
    private final Map<String, OtpEntry> otpStore = new ConcurrentHashMap<>();

    private record OtpEntry(String otp, LocalDateTime expiry, Map<String, String> payload) {}

    /** Generate 6-digit OTP, store it, email it. Returns masked email for frontend. */
    public String sendOtp(String email, Map<String, String> payload) {
        String otp = String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
        otpStore.put(email.toLowerCase(), new OtpEntry(otp, LocalDateTime.now().plusMinutes(5), payload));

        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true);
            helper.setTo(email);
            helper.setSubject("AssetFlow — Your Verification Code");
            helper.setText("""
                <div style="font-family: 'Inter', sans-serif; max-width: 480px; margin: 0 auto; padding: 32px;">
                  <div style="background: #1a1d27; border: 1px solid #2a2d3a; border-radius: 12px; padding: 32px; text-align: center;">
                    <h2 style="color: #e4e5eb; margin: 0 0 8px;">◆ AssetFlow</h2>
                    <p style="color: #8b8d9a; margin: 0 0 24px;">Your verification code</p>
                    <div style="background: #0f1117; border-radius: 8px; padding: 20px; margin: 0 0 24px;">
                      <span style="font-size: 36px; font-weight: 700; letter-spacing: 8px; color: #6366f1;">%s</span>
                    </div>
                    <p style="color: #8b8d9a; font-size: 13px; margin: 0;">This code expires in 5 minutes. Do not share it.</p>
                  </div>
                </div>
                """.formatted(otp), true);
            mailSender.send(msg);
            log.info("OTP sent to {}", email);
        } catch (MessagingException e) {
            log.error("Failed to send OTP to {}", email, e);
            throw ApiException.badRequest("Failed to send verification email. Check the email address.");
        }

        // return masked email: ay***@gmail.com
        int at = email.indexOf('@');
        return email.substring(0, Math.min(2, at)) + "***" + email.substring(at);
    }

    /** Verify OTP. Returns stored payload if valid, throws otherwise. */
    public Map<String, String> verify(String email, String otp) {
        OtpEntry entry = otpStore.get(email.toLowerCase());
        if (entry == null) throw ApiException.badRequest("No OTP requested for this email. Send one first.");
        if (entry.expiry.isBefore(LocalDateTime.now())) {
            otpStore.remove(email.toLowerCase());
            throw ApiException.badRequest("OTP expired. Request a new one.");
        }
        if (!entry.otp.equals(otp)) throw ApiException.badRequest("Invalid OTP.");

        otpStore.remove(email.toLowerCase());
        return entry.payload;
    }
}
