package com.example.pz12dranovskiy.service;

import com.example.pz12dranovskiy.config.AppProperties;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailSenderService {

    private final JavaMailSender mailSender;
    private final AppProperties props;

    public EmailSenderService(JavaMailSender mailSender, AppProperties props) {
        this.mailSender = mailSender;
        this.props = props;
    }

    public void sendPlainTextReport(String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(props.getMail().getFrom());
        message.setTo(props.getMail().getTo().toArray(new String[0]));
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }

    /**
     * Сповіщення про очікувану помилку (напр. порожня/пошкоджена таблиця).
     * Надсилається замість звіту з нулями.
     */
    public void sendErrorNotification(String subject, String description) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(props.getMail().getFrom());
        message.setTo(props.getMail().getTo().toArray(new String[0]));
        message.setSubject(subject);
        message.setText("Сталася очікувана помилка під час формування звіту про відсутність студентів.\n\n"
                + description + "\n\nЗвіт не було надіслано.");
        mailSender.send(message);
    }

    /** Бонус +2: HTML-лист замість plain text. */
    public void sendHtmlReport(String subject, String htmlBody) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        helper.setFrom(props.getMail().getFrom());
        helper.setTo(props.getMail().getTo().toArray(new String[0]));
        helper.setSubject(subject);
        helper.setText(htmlBody, true);
        mailSender.send(mimeMessage);
    }
}