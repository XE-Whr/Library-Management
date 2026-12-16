package org.example.library.service;

import org.example.library.dto.PageResult;
import org.example.library.entity.Book;
import org.example.library.exception.BusinessException;
import org.example.library.repository.BookRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.library.dto.BookRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class BookService {

    private BookRepository bookRepository;

    public BookService(BookRepository bookRepository){
        this.bookRepository = bookRepository;
    }

    public PageResult<Book> page(int page, int size, String title, String category){
        int safePage = Math.max(page,1);
        int safeSize = Math.min(Math.max(size,1),100);

        Specification<Book> specification = (root,query,cb)->{
            List<Predicate> predicates = new ArrayList<>();

            if(title != null && !title.trim().isEmpty()){
                predicates.add((Predicate) cb.like(root.get("title"),"%" + title.trim() + "%"));
            }
            if (category != null && !category.trim().isEmpty()
                    && !"全部".equals(category.trim())) {
                predicates.add((Predicate) cb.equal(root.get("category"), category.trim()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));


        };

        Pageable pageable = PageRequest.of(
                safePage - 1,
                safeSize,
                Sort.by(Sort.Direction.ASC,"id")

        );

        Page<Book> result = bookRepository.findAll(specification, pageable);
        return new PageResult<>(
                result.getContent(),
                result.getTotalElements(),
                safePage,
                safeSize);

    }


    //**新增图书的业务方法（Service 层）**
    @Transactional
//`BookRequest`：前端传来的数据（对外）
//`Book`：和数据库表对应的实体（对内）
//`copyRequestToBook`：转换器，把对外参数转为数据库实体
//`@Transactional`：事务保护
//`save`：真正执行插入
    public Book create(BookRequest request){
        // 先 trim，和入库的值保持一致，否则 " abc" 和 "abc" 会绕过查重
        String title = request.title().trim();
        String author = request.author().trim();
        // 书名和作者同时相同才算重复
        if(bookRepository.existsByTitleAndAuthor(title,author)){
            throw new BusinessException(
                    HttpStatus.CONFLICT,// 409，语义是"资源冲突"
                    40901, "库存中已有《" + title + "》（作者：" + author + "），请勿重复添加"
            );
        }
        Book book = new Book();
        copyRequestToBook(request,book);

        // 第一次：INSERT，目的是拿到数据库生成的自增 id
        Book saved = bookRepository.save(book);

        // 此时 saved.getId() 才有值，才能算编号
        saved.setBookNo(buildBookNo(saved));

        // 第二次：UPDATE，把编号写进去
        return bookRepository.save(saved);
    }

    @Transactional
    public Book update(Long id, BookRequest request){
 Book book = bookRepository.findById(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND,40401,"图书不存在，编号："+id));

  String title =request.title().trim();
  String author = request.author().trim();
// 注意最后的 id：排除自己，否则"只改库存不改书名"也会报重复
        if (bookRepository.existsByTitleAndAuthorAndIdNot(title, author, id)) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    40902,
                    "已存在同名同作者的图书《" + title + "》，请修改书名或作者"
            );
        }
        copyRequestToBook(request,book);
        book.setBookNo(buildBookNo(book));
        return bookRepository.save(book);
    }


    @Transactional
    public  void delete(Long id){
        if(!bookRepository.existsById(id)){
            throw new BusinessException(
                    HttpStatus.NOT_FOUND,40401,"图书不存在，编号；"+id
            );
        }

        bookRepository.deleteById(id);
    }



    private void copyRequestToBook(BookRequest request,Book book){
        book.setTitle(request.title().trim());
        book.setAuthor(request.author().trim());
        book.setCategory(request.category());
        book.setStock(request.stock());
    }
    /** 分类 → 编号前缀，key 必须和 BookRequest 的 @Pattern 完全一致 */
    private static final Map<String, String> CATEGORY_PREFIX = Map.of(
            "技术", "TECH",
            "文学", "LITE",
            "科普", "SCIE",
            "旅行", "TRAV"
    );
    /** 根据分类 + id 生成业务编号，如 TECH00001 */
    private String buildBookNo(Book book) {
        String prefix = CATEGORY_PREFIX.get(book.getCategory());
        if (prefix == null) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST, 40004, "未知的图书分类：" + book.getCategory());
        }
        // %05d 表示整数至少 5 位，不够左边补 0
        return prefix + String.format("%05d", book.getId());
    }
}
