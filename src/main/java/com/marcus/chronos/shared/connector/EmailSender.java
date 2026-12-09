package com.marcus.chronos.shared.connector;

public interface EmailSender {

    void send(String to, String subject, String text);
}
