package com.example.demo.entities;

public enum Genre {
    Drama, ScienceFiction, SelfHelp, Thriller;

    public boolean contains(Genre preferredGenre) {
        return this == preferredGenre;
    }
}
