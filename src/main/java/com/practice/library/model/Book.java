package com.practice.library.model;

public class Book {
    private int id;
    private String title;
    private String author;
    private String category;
    private String materialType;
    private String isbn;
    private int publishedYear;
    private boolean available = true;

    public Book(int id, String title, String author, String category,
                String materialType, String isbn, int publishedYear) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.materialType = materialType;
        this.isbn = isbn;
        this.publishedYear = publishedYear;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getMaterialType() { return materialType; }
    public void setMaterialType(String materialType) { this.materialType = materialType; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public int getPublishedYear() { return publishedYear; }
    public void setPublishedYear(int publishedYear) { this.publishedYear = publishedYear; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
