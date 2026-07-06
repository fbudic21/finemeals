package edu.unizg.foi.diplomski.fbudic21.finemeals.service;

import edu.unizg.foi.diplomski.fbudic21.finemeals.service.impl.EmailServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class EmailServiceImplTest {

    @Mock
    private JavaMailSender javaMailSender;

    @InjectMocks
    private EmailServiceImpl emailService;

    @Test
    void sendResetPasswordCode_sendsMessageWithCorrectRecipient() {
        emailService.sendResetPasswordCode("test@test.test", "123456");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(javaMailSender).send(captor.capture());

        SimpleMailMessage sent = captor.getValue();
        assertThat(sent.getTo()).containsExactly("test@test.test");
    }

    @Test
    void sendResetPasswordCode_setsExpectedSubject() {
        emailService.sendResetPasswordCode("test@test.test", "123456");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(javaMailSender).send(captor.capture());
        assertThat(captor.getValue().getSubject()).isEqualTo("FineMeals - Password Reset Code");
    }

    @Test
    void sendResetPasswordCode_includesCodeAndExpiryInBody() {
        emailService.sendResetPasswordCode("test@test.test", "987654");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(javaMailSender).send(captor.capture());

        String text = captor.getValue().getText();
        assertThat(text).contains("987654").contains("expires in 15 minutes");
    }

    @Test
    void sendResetPasswordCode_whenSendFails_shouldPropagateMailException() {
        MailException mailException = new MailSendException("SMTP down");
        doThrow(mailException).when(javaMailSender).send(org.mockito.ArgumentMatchers.any(SimpleMailMessage.class));

        assertThatThrownBy(() -> emailService.sendResetPasswordCode("test@test.test", "123456"))
                .isInstanceOf(MailException.class)
                .isSameAs(mailException);

        verify(javaMailSender).send(org.mockito.ArgumentMatchers.any(SimpleMailMessage.class));
    }

    @Test
    void sendResetPasswordCode_buildsDistinctMessagePerInvocation() {
        emailService.sendResetPasswordCode("a@test.test", "111111");
        emailService.sendResetPasswordCode("b@test.test", "222222");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(javaMailSender, org.mockito.Mockito.times(2)).send(captor.capture());

        assertThat(captor.getAllValues()).hasSize(2);
        assertThat(captor.getAllValues().get(0).getTo()).containsExactly("a@test.test");
        assertThat(captor.getAllValues().get(0).getText()).contains("111111");
        assertThat(captor.getAllValues().get(1).getTo()).containsExactly("b@test.test");
        assertThat(captor.getAllValues().get(1).getText()).contains("222222");
    }
}