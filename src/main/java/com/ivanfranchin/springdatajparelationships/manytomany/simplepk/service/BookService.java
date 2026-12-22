package com.ivanfranchin.springdatajparelationships.manytomany.simplepk.service;

import com.ivanfranchin.springdatajparelationships.manytomany.simplepk.exception.BookNotFoundException;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepk.model.Book;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepk.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class BookService {

  private final BookRepository bookRepository;

  public Book validateAndGetBook(Long id) {
    return bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
  }

  public Book saveBook(Book book) {
    return bookRepository.save(book);
  }

  public void deleteBook(Book book) {
    bookRepository.delete(book);
  }
}
