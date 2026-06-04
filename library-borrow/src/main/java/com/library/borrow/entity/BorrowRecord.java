package com.library.borrow.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 借阅记录。status：BORROWED 借出中，RETURNED 已归还。
 */
@Data
@TableName("tb_borrow")
public class BorrowRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long bookId;

    private String bookTitle;

    /** BORROWED / RETURNED */
    private String status;

    private LocalDateTime borrowTime;

    /** 应还日期 */
    private LocalDateTime dueTime;

    private LocalDateTime returnTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
