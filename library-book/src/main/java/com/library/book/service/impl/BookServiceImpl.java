package com.library.book.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.book.dto.BookSaveRequest;
import com.library.book.entity.Book;
import com.library.book.mapper.BookMapper;
import com.library.book.service.BookService;
import com.library.common.exception.BusinessException;
import com.library.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookMapper bookMapper;

    @Override
    public Book save(BookSaveRequest request) {
        Book book = new Book();
        book.setId(request.getId());
        book.setIsbn(request.getIsbn());
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setPublisher(request.getPublisher());
        book.setCategory(request.getCategory());
        book.setPrice(request.getPrice());
        book.setStock(request.getStock());
        book.setCoverUrl(request.getCoverUrl());
        book.setStatus(1);
        if (request.getId() == null) {
            bookMapper.insert(book);
        } else {
            bookMapper.updateById(book);
        }
        return bookMapper.selectById(book.getId());
    }

    @Override
    public void delete(Long id) {
        getById(id);
        bookMapper.deleteById(id);
    }

    @Override
    public Book getById(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
        }
        return book;
    }

    @Override
    public IPage<Book> page(long current, long size, String keyword) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Book::getTitle, keyword).or().like(Book::getAuthor, keyword);
        }
        wrapper.orderByDesc(Book::getId);
        return bookMapper.selectPage(new Page<>(current, size), wrapper);
    }

    @Override
    public void decreaseStock(Long id, int count) {
        getById(id);
        int rows = bookMapper.decreaseStock(id, count);
        if (rows == 0) {
            throw new BusinessException(ResultCode.BOOK_STOCK_NOT_ENOUGH);
        }
    }

    @Override
    public void increaseStock(Long id, int count) {
        bookMapper.increaseStock(id, count);
    }
}
