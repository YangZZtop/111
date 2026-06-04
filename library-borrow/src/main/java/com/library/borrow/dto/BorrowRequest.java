package com.library.borrow.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class BorrowRequest {

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "图书ID不能为空")
    private Long bookId;
}
