package com.marcus.chronos.shared.connector;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SmtpEmailSenderTest {

    @Test
    void sendsMessageWithConfiguredSender() {
        JavaMailSender javaMailSender = mock(JavaMailSender.class);
        SmtpEmailSender sender = new SmtpEmailSender(javaMailSender, "no-reply@chronos.test");

        sender.send("aluno@exemplo.com", "Assunto", "Texto");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(javaMailSender).send(captor.capture());
        SimpleMailMessage message = captor.getValue();
        assertThat(message.getFrom()).isEqualTo("no-reply@chronos.test");
        assertThat(message.getTo()).containsExactly("aluno@exemplo.com");
        assertThat(message.getSubject()).isEqualTo("Assunto");
        assertThat(message.getText()).isEqualTo("Texto");
    }
}
