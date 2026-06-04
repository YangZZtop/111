package com.library.borrow.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.borrow.dto.BorrowRequest;
import com.library.borrow.entity.BorrowRecord;

public interface BorrowService {

    /** 借书：创建借阅记录 + 跨服务扣减库存（Seata 全局事务） */
    BorrowRecord borrow(BorrowRequest request);

    /** 还书：更新记录状态 + 跨服务恢复库存（Seata 全局事务） */
    BorrowRecord returnBook(Long borrowId);

    IPage<BorrowRecord> pageByUser(Long userId, long current, long size);
}
