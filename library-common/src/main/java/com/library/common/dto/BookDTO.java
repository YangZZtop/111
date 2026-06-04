package com.library.common.dto;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 图书信息 DTO，供 borrow-service 通过 Feign 读取。
 */
@Data
public class BookDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private BigDecimal price;
    private Integer stock;
    private String coverUrl;
    private Integer status;
}
