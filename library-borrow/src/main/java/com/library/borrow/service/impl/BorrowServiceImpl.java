package com.library.borrow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.borrow.dto.BorrowRequest;
import com.library.borrow.entity.BorrowRecord;
import com.library.borrow.feign.BookFeignClient;
import com.library.borrow.mapper.BorrowMapper;
import com.library.borrow.service.BorrowService;
import com.library.common.dto.BookDTO;
import com.library.common.exception.BusinessException;
import com.library.common.result.R;
import com.library.common.result.ResultCode;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class BorrowServiceImpl implements BorrowService {

    private static final int DEFAULT_BORROW_DAYS = 30;

    private final BorrowMapper borrowMapper;
    private final BookFeignClient bookFeignClient;

    @Override
    @GlobalTransactional(name = "library-borrow-tx", rollbackFor = Exception.class)
    public BorrowRecord borrow(BorrowRequest request) {
        // 1. 防止重复借阅
        Long borrowed = borrowMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getUserId, request.getUserId())
                .eq(BorrowRecord::getBookId, request.getBookId())
                .eq(BorrowRecord::getStatus, "BORROWED"));
        if (borrowed != null && borrowed > 0) {
            throw new BusinessException(ResultCode.BORROW_DUPLICATED);
        }

        // 2. 远程获取图书信息（校验存在性）
        R<BookDTO> bookResp = bookFeignClient.getById(request.getBookId());
        if (!bookResp.isSuccess() || bookResp.getData() == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND, bookResp.getMessage());
        }
        BookDTO book = bookResp.getData();

        // 3. 本地落库借阅记录（Seata 会记录 undo_log，失败时回滚）
        BorrowRecord record = new BorrowRecord();
        record.setUserId(request.getUserId());
        record.setBookId(book.getId());
        record.setBookTitle(book.getTitle());
        record.setStatus("BORROWED");
        record.setBorrowTime(LocalDateTime.now());
        record.setDueTime(LocalDateTime.now().plusDays(DEFAULT_BORROW_DAYS));
        borrowMapper.insert(record);

        // 4. 跨服务扣减库存；失败抛异常 -> Seata 回滚上面已插入的借阅记录
        R<Void> decResp = bookFeignClient.decreaseStock(book.getId(), 1);
        if (!decResp.isSuccess()) {
            throw new BusinessException(ResultCode.BOOK_STOCK_NOT_ENOUGH, decResp.getMessage());
        }

        log.info("借阅成功 userId={}, bookId={}, recordId={}", request.getUserId(), book.getId(), record.getId());
        return record;
    }

    @Override
    @GlobalTransactional(name = "library-return-tx", rollbackFor = Exception.class)
    public BorrowRecord returnBook(Long borrowId) {
        BorrowRecord record = borrowMapper.selectById(borrowId);
        if (record == null) {
            throw new BusinessException(ResultCode.BORROW_NOT_FOUND);
        }
        if ("RETURNED".equals(record.getStatus())) {
            throw new BusinessException(ResultCode.BORROW_ALREADY_RETURNED);
        }

        record.setStatus("RETURNED");
        record.setReturnTime(LocalDateTime.now());
        borrowMapper.updateById(record);

        R<Void> incResp = bookFeignClient.increaseStock(record.getBookId(), 1);
        if (!incResp.isSuccess()) {
            throw new BusinessException(ResultCode.SERVICE_DEGRADED, incResp.getMessage());
        }

        log.info("归还成功 recordId={}, bookId={}", borrowId, record.getBookId());
        return record;
    }

    @Override
    public IPage<BorrowRecord> pageByUser(Long userId, long current, long size) {
        return borrowMapper.selectPage(new Page<>(current, size),
                new LambdaQueryWrapper<BorrowRecord>()
                        .eq(userId != null, BorrowRecord::getUserId, userId)
                        .orderByDesc(BorrowRecord::getId));
    }
}
