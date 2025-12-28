package com.example.demo.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entities.Book;
import com.example.demo.entities.User;

@Repository
public interface BookRepository extends CrudRepository<Book, Long>{

	public List<Book> findByIsReserved(boolean isReserved);
	public List<Book> findByIsBorrowed(boolean isBorrowed);
	public List<Book> findByDescription(String description);
	public List<Book> findByBarcode(String barcode);
	public List<Book> findByBarcodeAndIsBorrowed(String barcode, boolean isBorrowed);
	public Optional<Book> findById(Long id);

	@Query("SELECT b FROM Book b WHERE LOWER(b.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Book> searchByName(@Param("name") String name);

	public List<Book> findByUserID(User user);
	
	public List<Book> findByUserIDAndIsBorrowed(User user, boolean value);
	public List<Book> findByUserIDAndIsReserved(User user, boolean value);

	@Query("SELECT b FROM Book b WHERE LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%'))")
    public Iterable<Book> searchByAuthor(String author);
	
	@Query("SELECT b FROM Book b WHERE b.dueDate < :date AND b.isBorrowed = true")
    List<Book> findOverdueBooks(@Param("date") LocalDate date);
	
	// @Query("SELECT b FROM Book b WHERE b.userID = :user AND b.dueDate < :currentDate AND b.isBorrowed = true")
	// List<Book> findOverdueBook(@Param("currentDate") LocalDate localDate, @Param("user") User user);
	
	@Query("SELECT b FROM Book b WHERE b.userID = :user AND b.dueDate < :currentDate AND b.isBorrowed = true")
List<Book> findOverdueBook(@Param("currentDate") LocalDate currentDate, @Param("user") User user);

	// @Query("SELECT b FROM Book b WHERE LOWER(b.Genre) LIKE LOWER(CONCAT('%', :genre, '%'))")
	// public Iterable<Book> searchByGenre(String genre);
}

	


