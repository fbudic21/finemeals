package edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl;

import edu.unizg.foi.diplomski.fbudic21.finemeals.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender javaMailSender;

    @Async
    @Override
    public void sendResetPasswordCode(String toEmail, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("FineMeals - Password Reset Code");
        message.setText("Your password reset code is: " + code + "\n\nIt expires in 15 minutes.");

        try {
            javaMailSender.send(message);
        } catch (MailException e) {
            log.error("EmailServiceImpl.sendResetPasswordCode: sending code failed");
            throw e;
        }
    }
}
