package com.example.demo.entities;

import java.sql.Date;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Data
@Table(name = "UserBookHistory")
public class UserBookHistory {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	public long id;

	@ManyToOne
	@JoinColumn(name = "user_id")
	public User user;
	
	@ManyToOne
	@JoinColumn(name = "book_id")
	public Book book;
	
	@Column(name = "borrowDate")
	public LocalDate borrowDate;
	
//	@Column(name = "BookReturned")
//	private boolean bookReturned;
}
