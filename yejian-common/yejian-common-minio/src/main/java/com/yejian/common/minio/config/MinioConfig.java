package com.yejian.common.minio.config;

import io.minio.MinioClient;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MinIO 对象存储配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "yejian.minio")
public class MinioConfig {

    /** MinIO 服务地址 */
    private String endpoint = "http://localhost:9000";

    /** 访问密钥 */
    private String accessKey;

    /** 密钥 */
    private String secretKey;

    /** 默认存储桶 */
    private String bucket = "yejian";

    /** 预签名 URL 过期时间（分钟） */
    private int presignedExpiry = 60;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }
}
