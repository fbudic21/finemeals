package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

public interface EmailService {
    void sendResetPasswordCode(String toEmail, String code);
}
