package com.example.ekitap.controller;

import com.example.ekitap.entity.Book;
import com.example.ekitap.repository.CategoryRepository;
import com.example.ekitap.service.BookService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller // Sadece Controller kalmalı (Web sitesi olduğu için)
public class BookController {

    private final BookService bookService;
    private final CategoryRepository categoryRepository;

    public BookController(BookService bookService,
                          CategoryRepository categoryRepository) {
        this.bookService = bookService;
        this.categoryRepository = categoryRepository;
    }

    // ---------------------------------------------------------

    // --- MEVCUT WEB SİTESİ KODLARI (HİÇ DOKUNMADIM) ---

    @GetMapping("/books")
    public String listBooks(Model model) {
        model.addAttribute("books", bookService.findAll());
        return "books/list";
    }

    @GetMapping("/books/{id}")
    public String bookDetail(@PathVariable Long id, Model model) {
        Book book = bookService.findById(id);
        model.addAttribute("book", book);
        return "books/detail";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/books/edit/{id}")
    public String editBook(@PathVariable Long id, Model model) {
        Book book = bookService.findById(id);
        model.addAttribute("book", book);
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/book-form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/books/edit/{id}")
    public String updateBook(@PathVariable Long id,
                             @ModelAttribute("book") Book book,
                             BindingResult result,
                             Model model) {
        Book existing = bookService.findById(id);
        existing.setTitle(book.getTitle());
        existing.setAuthor(book.getAuthor());
        existing.setPrice(book.getPrice());
        existing.setDescription(book.getDescription());
        existing.setCategory(book.getCategory());
        existing.setStock(book.getStock());
        
        // Resim URL değişmediyse eskisini korumak isteyebilirsin ama şimdilik böyle kalsın
        if(book.getCoverImageUrl() != null && !book.getCoverImageUrl().isEmpty()){
             existing.setCoverImageUrl(book.getCoverImageUrl());
        }

        bookService.save(existing);
        return "redirect:/admin/books";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/books")
    public String adminBooks(Model model) {
        model.addAttribute("books", bookService.findAll());
        return "admin/books";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/books/new")
    public String newBook(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/book-form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/books")
    public String saveBook(@Valid @ModelAttribute("book") Book book,
                           BindingResult bindingResult,
                           Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryRepository.findAll());
            return "admin/book-form";
        }
        bookService.save(book);
        return "redirect:/admin/books";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/books/delete/{id}")
    public String deleteBook(@PathVariable Long id, RedirectAttributes ra) {
        try {
            bookService.deleteById(id);
            ra.addFlashAttribute("success", "Kitap başarıyla silindi.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/books";
    }
}