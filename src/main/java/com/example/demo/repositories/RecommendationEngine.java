package com.example.demo.repositories;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.example.demo.entities.Book;
import com.example.demo.entities.User;

@Repository
public interface RecommendationEngine {
    List<Book> generateRecommendations(User user, Iterable<Book> libraryBooks);
}
