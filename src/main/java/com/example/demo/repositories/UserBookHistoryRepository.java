package com.example.demo.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entities.UserBookHistory;

@Repository
public interface UserBookHistoryRepository extends CrudRepository<UserBookHistory, Long> {
    // Add custom methods if needed
}
