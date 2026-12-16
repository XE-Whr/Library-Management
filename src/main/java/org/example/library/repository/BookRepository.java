package org.example.library.repository;

import org.example.library.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface BookRepository extends JpaRepository<Book,Long>, JpaSpecificationExecutor<Book> {
    // 新增时用：书名 + 作者 是否已存在
    boolean existsByTitleAndAuthor(String title, String author);
    boolean existsByTitleAndAuthorAndIdNot(String title, String author, Long id);
}
