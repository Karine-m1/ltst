package com.example.demo.Components;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.demo.Services.EmailService;
import com.example.demo.entities.Book;
import com.example.demo.entities.User;
import com.example.demo.repositories.BookRepository;

import java.time.LocalDate;
import java.util.List;

@Configuration
@EnableScheduling
public class BookReminderScheduler {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private EmailService emailService; // You need to implement this service

    @Scheduled(cron = "0 51 14 * * *") // Run every day at 2:50 PM
    public void sendReminderEmailsForOverdueBooks() {
       List<Book> overdueBooks = bookRepository.findOverdueBooks(LocalDate.now());
        
        for (Book book : overdueBooks) {
            User user = book.userID;
            emailService.sendReminderEmail(user.email, book.name);
        }
    }

}

