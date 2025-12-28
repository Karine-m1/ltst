package com.example.demo.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service("emailService")
public class EmailService {

    private JavaMailSender javaMailSender;

   
    public EmailService(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    @Async
    public void sendEmail(SimpleMailMessage email) {
        javaMailSender.send(email);
    }
    
    @Autowired
    private JavaMailSender javaMailSender2;
    
    public void sendReminderEmail(String userEmail, String bookName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(userEmail);
        message.setSubject("Reminder: Please return borrowed book");
        message.setText("Dear User,\n\nThis is a kind reminder to return the book \"" + bookName + "\" as it is past the due date.\n\nThank you.");
        javaMailSender2.send(message);
    }
}
