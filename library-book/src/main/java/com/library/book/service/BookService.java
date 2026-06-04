package com.library.book.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.book.entity.Book;
import com.library.book.dto.BookSaveRequest;

public interface BookService {

    Book save(BookSaveRequest request);

    void delete(Long id);

    Book getById(Long id);

    IPage<Book> page(long current, long size, String keyword);

    /** 扣减库存，库存不足抛业务异常（Seata 参与者） */
    void decreaseStock(Long id, int count);

    /** 恢复库存（归还/回滚补偿场景） */
    void increaseStock(Long id, int count);
}
