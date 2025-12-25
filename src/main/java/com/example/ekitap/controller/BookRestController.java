package com.example.ekitap.controller;

import com.example.ekitap.entity.Book;
import com.example.ekitap.service.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*") // Mobil (Expo / React Native) erişimi için
public class BookRestController {

    private final BookService bookService;

    public BookRestController(BookService bookService) {
        this.bookService = bookService;
    }

    // -------------------------------------------------
    // MOBİL: TÜM KİTAPLARI GETİR
    // GET /api/books
    // -------------------------------------------------
    @GetMapping
    public ResponseEntity<List<Book>> getAllBooks() {
        List<Book> books = bookService.findAll();
        return ResponseEntity.ok(books);
    }

    // -------------------------------------------------
    // MOBİL: TEK KİTAP DETAY
    // GET /api/books/{id}
    // -------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id) {
        try {
            Book book = bookService.findById(id);
            return ResponseEntity.ok(book);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> updateBook(@PathVariable Long id, @RequestBody Book bookDetails) {
        // 1. Kitabı veritabanından bul
        Book existingBook = bookService.findById(id);

        // 2. Eğer kitap yoksa hata döndür (Null kontrolü)
        if (existingBook == null) {
            return ResponseEntity.notFound().build();
        }

        // 3. Bilgileri güncelle
        existingBook.setTitle(bookDetails.getTitle());
        existingBook.setAuthor(bookDetails.getAuthor());
        existingBook.setPrice(bookDetails.getPrice());
        existingBook.setStock(bookDetails.getStock());
        existingBook.setDescription(bookDetails.getDescription());
        existingBook.setCoverImageUrl(bookDetails.getCoverImageUrl());

        // 4. Kaydet ve geri döndür
        Book updatedBook = bookService.save(existingBook);
        return ResponseEntity.ok(updatedBook);
    }
// BookRestController.java içine ekle:
    
    @PostMapping
    public ResponseEntity<Book> createBook(@RequestBody Book book) {
        // ID gelirse null yapalım ki üzerine yazmasın, yeni oluştursun
        book.setId(null); 
        
        Book newBook = bookService.save(book);
        return ResponseEntity.ok(newBook);
    }
    // -------------------------------------------------
    // MOBİL: KİTAP SİL (ŞİMDİLİK AÇIK – İLERİDE TOKEN İLE KAPATILIR)
    // DELETE /api/books/{id}
    // -------------------------------------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        try {
            bookService.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
