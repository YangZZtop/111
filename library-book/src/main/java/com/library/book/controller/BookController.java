package com.library.book.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.book.config.LibraryBookProperties;
import com.library.book.dto.BookSaveRequest;
import com.library.book.entity.Book;
import com.library.book.service.BookService;
import com.library.common.result.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/book")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final LibraryBookProperties bookProperties;

    @PostMapping
    public R<Book> save(@Valid @RequestBody BookSaveRequest request) {
        return R.ok(bookService.save(request));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        bookService.delete(id);
        return R.ok();
    }

    @GetMapping("/{id}")
    public R<Book> getById(@PathVariable Long id) {
        return R.ok(bookService.getById(id));
    }

    @GetMapping("/page")
    public R<IPage<Book>> page(@RequestParam(defaultValue = "1") long current,
                               @RequestParam(defaultValue = "10") long size,
                               @RequestParam(required = false) String keyword) {
        return R.ok(bookService.page(current, size, keyword));
    }

    /** 扣减库存（borrow-service 在 Seata 全局事务中调用） */
    @PutMapping("/{id}/stock/decrease")
    public R<Void> decreaseStock(@PathVariable Long id, @RequestParam(defaultValue = "1") int count) {
        bookService.decreaseStock(id, count);
        return R.ok();
    }

    /** 恢复库存（归还时调用） */
    @PutMapping("/{id}/stock/increase")
    public R<Void> increaseStock(@PathVariable Long id, @RequestParam(defaultValue = "1") int count) {
        bookService.increaseStock(id, count);
        return R.ok();
    }

    /** 演示 Nacos Config 动态配置 */
    @GetMapping("/notice")
    public R<Map<String, Object>> notice() {
        return R.ok(Map.of(
                "notice", bookProperties.getNotice(),
                "defaultBorrowDays", bookProperties.getDefaultBorrowDays()));
    }
}
