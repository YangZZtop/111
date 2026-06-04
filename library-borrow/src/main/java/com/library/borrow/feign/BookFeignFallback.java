package com.library.borrow.feign;

import com.library.common.dto.BookDTO;
import com.library.common.result.R;
import com.library.common.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 图书服务熔断降级处理。任意远程调用失败/超时/被限流，都会进入这里，
 * 返回 SERVICE_DEGRADED，由借阅服务据此中止并回滚全局事务。
 */
@Slf4j
@Component
public class BookFeignFallback implements BookFeignClient {

    @Override
    public R<BookDTO> getById(Long id) {
        log.warn("图书服务熔断降级 getById, id={}", id);
        return R.fail(ResultCode.SERVICE_DEGRADED);
    }

    @Override
    public R<Void> decreaseStock(Long id, int count) {
        log.warn("图书服务熔断降级 decreaseStock, id={}", id);
        return R.fail(ResultCode.SERVICE_DEGRADED);
    }

    @Override
    public R<Void> increaseStock(Long id, int count) {
        log.warn("图书服务熔断降级 increaseStock, id={}", id);
        return R.fail(ResultCode.SERVICE_DEGRADED);
    }
}
