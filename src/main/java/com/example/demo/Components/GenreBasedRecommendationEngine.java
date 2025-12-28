package com.example.demo.Components;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.example.demo.entities.Book;
import com.example.demo.entities.Genre;
import com.example.demo.entities.User;
import com.example.demo.repositories.RecommendationEngine;

@Component
public class GenreBasedRecommendationEngine implements RecommendationEngine {

    @Override
    public List<Book> generateRecommendations(User user, Iterable<Book> libraryBooks) {
        // Get user's preferred genres
        List<Genre> preferredGenres = user.getPreferredGenre();
        
        // Filter library books based on user's preferred genres
        List<Book> filteredBooks = ((Collection<Book>) libraryBooks).stream()
                                    .filter(book -> bookMatchesPreferredGenre(book, preferredGenres))
                                    .collect(Collectors.toList());
        
        // If there are no books matching preferred genres, return a random selection
        if (filteredBooks.isEmpty()) {
            return getRandomBooks(libraryBooks);
        }
        
        // Otherwise, return a random subset of filtered books as recommendations
        return getRandomBooks(filteredBooks);
    }
    
    private boolean bookMatchesPreferredGenre(Book book, List<Genre> preferredGenres) {
        // Check if the book's genre matches any of the user's preferred genres
        for (Genre preferredGenre : preferredGenres) {
            if (book.getGenre().contains(preferredGenre)) {
                return true;
            }
        }
        return false;
    }
    
    private List<Book> getRandomBooks(Iterable<Book> libraryBooks) {
        // Convert libraryBooks to a list
        List<Book> bookList = new ArrayList<>();
        libraryBooks.forEach(bookList::add);
    
        // Randomly shuffle the list
        Collections.shuffle(bookList);
    
        // Limit recommendations to 10 or the size of the libraryBooks list, whichever is smaller
        int maxRecommendations = Math.min(10, bookList.size());
    
        // Return a sublist of the shuffled list as recommendations
        return bookList.subList(0, maxRecommendations);
    }
    
}
