package com.library.book.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * 演示 Nacos Config 动态配置：通过 data-id {@code library-book.yaml} 下发，
 * 修改后无需重启即可通过 {@link org.springframework.cloud.context.config.annotation.RefreshScope} 热更新。
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties(prefix = "library.book")
public class LibraryBookProperties {

    /** 图书馆公告，可在 Nacos 控制台实时修改 */
    private String notice = "欢迎使用图书管理系统（默认公告，未接入 Nacos Config）";

    /** 单本图书默认借阅天数 */
    private Integer defaultBorrowDays = 30;
}
