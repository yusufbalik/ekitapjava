package com.example.ekitap.entity;

import jakarta.persistence.*;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore; // <-- 1. BU EKLENDİ

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    
    private String description;

    // -------------------------------------------------------
    // SORUNU ÇÖZEN KISIM BURASI
    // -------------------------------------------------------
    @OneToMany(mappedBy = "category")
    @JsonIgnore // <--- 2. BU SATIRI MUTLAKA EKLE!
    private List<Book> books; 

    // --- Getter ve Setter Metotları ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<Book> getBooks() { return books; }
    public void setBooks(List<Book> books) { this.books = books; }
}