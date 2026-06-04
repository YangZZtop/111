package com.library.book.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 图书实体。status：0-下架 1-在架。
 */
@Data
@TableName("tb_book")
public class Book {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private String category;
    private BigDecimal price;

    /** 可借库存 */
    private Integer stock;

    /** 封面图地址（MinIO） */
    private String coverUrl;

    /** 0-下架 1-在架 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @TableField(select = false)
    private Integer deleted;
}
