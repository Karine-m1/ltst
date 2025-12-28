package com.example.demo.controllers;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.Services.RecommendationService;
import com.example.demo.entities.Book;

@RestController
@CrossOrigin(origins = "http://localhost:5173", maxAge = 3600)
@Transactional
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    @GetMapping("/api/recommendations/{userId}")
    public List<Book> getRecommendations(@PathVariable Long userId) {
        // Retrieve recommendations for the given user ID
        return recommendationService.getRecommendations(userId);
    }
}
