package com.example.kopling_be.service.impl;

import com.example.kopling_be.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Kirim OTP lewat email pakai Gmail SMTP (spring-boot-starter-mail + JavaMailSender).
 * Setup di sisi Google: aktifkan 2-Step Verification lalu generate "App Password" 16 digit,
 * isi ke spring.mail.username (alamat gmail) & spring.mail.password (app password, BUKAN
 * password akun biasa) di application.properties.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${otp.mail.from}")
    private String fromAddress;

    @Override
    public void sendOtp(String email, String otpCode) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(email);
        message.setSubject("Kode OTP Kopling");
        message.setText("Kode OTP Kopling kamu: " + otpCode
                + ". Berlaku 5 menit. Jangan berikan kode ini ke siapa pun.");

        try {
            mailSender.send(message);
        } catch (MailException ex) {
            log.error("Gagal mengirim OTP ke email {}", email, ex);
            throw new RuntimeException("Gagal mengirim OTP via email, silakan coba lagi", ex);
        }
    }
}
