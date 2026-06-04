package com.library.file.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {
    /** 上传文件到 MinIO，返回可访问 URL */
    String upload(MultipartFile file);
}
