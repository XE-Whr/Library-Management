package org.example.library.entity;


import jakarta.persistence.*;

@Entity
@Table(name="book")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Long id;

    @Column(name="book_no",unique = true,length = 10)
    private String bookNo;


    @Column(name="title",nullable = false,length = 100)
    private  String title;

    @Column(name = "author", nullable = false, length = 50)
    private String author;

    @Column(name = "category", nullable = false, length = 20)
    private String category;

    @Column(name = "stock", nullable = false)
    private Integer stock;

   public Book(){

   }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getStock() {
        return stock;
    }

    public String getBookNo() {
        return bookNo;
    }
    public void setBookNo(String bookNo) {
        this.bookNo = bookNo;
    }
    public void setStock(Integer stock) {
        this.stock = stock;
    }
}
