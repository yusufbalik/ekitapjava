package com.example.ekitap.service.impl;

import com.example.ekitap.entity.Book;
import com.example.ekitap.repository.BookRepository;
import com.example.ekitap.repository.OrderRepository;
import com.example.ekitap.service.BookService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final OrderRepository orderRepository;

    public BookServiceImpl(BookRepository bookRepository,
                           OrderRepository orderRepository) {
        this.bookRepository = bookRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    @Override
    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Kitap bulunamadı"));
    }

    @Override
    public Book getById(Long id) {
        return findById(id);
    }

    @Override
    public Book save(Book book) {
        return bookRepository.save(book);
    }

    @Override
    public void deleteById(Long id) {

        // 📌 Eğer kitap siparişlerde kullanılıyorsa SİLME
        if (orderRepository.countByBook_Id(id) > 0) {
            throw new RuntimeException("Bu kitap siparişlerde kullanıldığı için silinemez.");
        }

        // 📌 Siparişte kullanılmıyorsa, stok 0 da olsa silinir
        bookRepository.deleteById(id);
    }
}
