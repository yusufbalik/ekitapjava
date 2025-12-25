package com.example.ekitap.service;

import com.example.ekitap.entity.Book;

import java.util.List;

public interface BookService {

    List<Book> findAll();

    Book findById(Long id);

    Book save(Book book);
    Book getById(Long id);

    void deleteById(Long id);
}
