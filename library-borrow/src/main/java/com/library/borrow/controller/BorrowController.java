package com.library.borrow.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.borrow.dto.BorrowRequest;
import com.library.borrow.entity.BorrowRecord;
import com.library.borrow.service.BorrowService;
import com.library.common.result.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/borrow")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    @PostMapping
    public R<BorrowRecord> borrow(@Valid @RequestBody BorrowRequest request) {
        return R.ok(borrowService.borrow(request));
    }

    @PutMapping("/{id}/return")
    public R<BorrowRecord> returnBook(@PathVariable Long id) {
        return R.ok(borrowService.returnBook(id));
    }

    @GetMapping("/page")
    public R<IPage<BorrowRecord>> page(@RequestParam(required = false) Long userId,
                                       @RequestParam(defaultValue = "1") long current,
                                       @RequestParam(defaultValue = "10") long size) {
        return R.ok(borrowService.pageByUser(userId, current, size));
    }
}
