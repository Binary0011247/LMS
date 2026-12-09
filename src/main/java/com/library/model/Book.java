package com.library.model;

public final class Book {
    private final long id;
    private final String title;
    private final String author;
    private final String isbn;
    private final String category;
    private final int quantity;
    private final int available;

    public Book(long id, String title, String author, String isbn, String category, int quantity, int available) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.category = category;
        this.quantity = quantity;
        this.available = available;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getAvailable() {
        return available;
    }
}
