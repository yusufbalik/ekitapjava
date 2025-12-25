package com.example.ekitap.repository;

import com.example.ekitap.entity.Book;
import com.example.ekitap.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByCategory_Id(Long categoryId);
}

