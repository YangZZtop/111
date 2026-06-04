package com.library.borrow.feign;

import com.library.common.dto.BookDTO;
import com.library.common.result.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 调用图书服务。配置 Sentinel 熔断降级 fallback：
 * 当图书服务不可用或被限流时，返回降级响应而非直接抛错。
 */
@FeignClient(name = "library-book", path = "/book", fallback = BookFeignFallback.class)
public interface BookFeignClient {

    @GetMapping("/{id}")
    R<BookDTO> getById(@PathVariable("id") Long id);

    @PutMapping("/{id}/stock/decrease")
    R<Void> decreaseStock(@PathVariable("id") Long id, @RequestParam("count") int count);

    @PutMapping("/{id}/stock/increase")
    R<Void> increaseStock(@PathVariable("id") Long id, @RequestParam("count") int count);
}
