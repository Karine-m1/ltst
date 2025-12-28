package com.example.demo.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entities.Book;
import com.example.demo.entities.User;
import com.example.demo.repositories.BookRepository;
import com.example.demo.repositories.RecommendationEngine;
import com.example.demo.repositories.UserRepository;

@Service
public class RecommendationService {

    @Autowired
    private RecommendationEngine recommendationEngine;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    public List<Book> getRecommendations(Long userId) {
        // Retrieve user's preferred genres from the database
        User user = userRepository.findById(userId).orElseThrow();
        
        // Retrieve library books from the database (or any other source)
        Iterable<Book> libraryBooks = bookRepository.findAll();
        
        // Generate recommendations based on user's preferred genres
        return recommendationEngine.generateRecommendations(user, libraryBooks);
    }
}
