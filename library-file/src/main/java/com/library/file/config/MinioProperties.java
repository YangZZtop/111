package com.library.file.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "minio")
public class MinioProperties {
    /** MinIO 服务地址（服务端内部访问），如 http://127.0.0.1:9000 */
    private String endpoint = "http://127.0.0.1:9000";
    /** 对外可访问地址，用于拼接返回给前端的文件 URL；为空时回退到 endpoint */
    private String publicEndpoint;
    private String accessKey = "minioadmin";
    private String secretKey = "minioadmin";
    /** 存储桶名称 */
    private String bucketName = "library";

    public String resolvePublicEndpoint() {
        return (publicEndpoint == null || publicEndpoint.isBlank()) ? endpoint : publicEndpoint;
    }
}
