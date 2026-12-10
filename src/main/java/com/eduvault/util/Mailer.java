package com.eduvault.util;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;
import java.util.logging.Logger;

/**
 * Sends mail over SMTP. Without SMTP_USER, the message is only written to the
 * Tomcat log.
 */
public final class Mailer {
    private static final Logger LOG = Logger.getLogger(Mailer.class.getName());

    private Mailer() {
    }

    public static void send(String to, String subject, String body) throws MessagingException {
        String user = System.getenv("SMTP_USER");
        if (user == null || user.isBlank()) {
            LOG.info("DEV MODE, email not sent. To: " + to + "\n" + body);
            return;
        }
        String password = System.getenv("SMTP_PASSWORD");
        Properties props = new Properties();
        props.put("mail.smtp.host", env("SMTP_HOST", "smtp.gmail.com"));
        props.put("mail.smtp.port", env("SMTP_PORT", "587"));
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, password);
            }
        });
        MimeMessage message = new MimeMessage(session);

        message.setFrom(new InternetAddress("EduVault <" + user + ">"));
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(to));
        message.setSubject(subject, "UTF-8");
        message.setText(body, "UTF-8");
        Transport.send(message);
        LOG.info("SMTP accepted mail from " + user + " to " + to);
    }

    public static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
