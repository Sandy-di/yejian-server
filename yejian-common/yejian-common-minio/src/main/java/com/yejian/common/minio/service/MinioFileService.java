package com.yejian.common.minio.service;

import com.yejian.common.minio.config.MinioConfig;
import io.minio.*;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * MinIO 文件存储服务 — 图片/凭证/语音上传下载
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MinioFileService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    /**
     * 初始化默认桶（应用启动时调用）
     */
    public void ensureBucket() {
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(minioConfig.getBucket()).build());
            if (!exists) {
                minioClient.makeBucket(
                        MakeBucketArgs.builder().bucket(minioConfig.getBucket()).build());
                log.info("创建 MinIO 桶: {}", minioConfig.getBucket());
            }
        } catch (Exception e) {
            log.error("初始化 MinIO 桶失败", e);
        }
    }

    /**
     * 上传文件
     *
     * @param directory 目录（如 images/vouchers/voice）
     * @param filename  原始文件名
     * @param inputStream 文件流
     * @param contentType MIME 类型
     * @return 文件在 MinIO 中的对象路径
     */
    public String upload(String directory, String filename, InputStream inputStream, String contentType) {
        try {
            // 生成唯一文件名，保留扩展名
            String ext = "";
            int dotIdx = filename.lastIndexOf('.');
            if (dotIdx > 0) {
                ext = filename.substring(dotIdx);
            }
            String objectName = directory + "/" + UUID.randomUUID().toString().replace("-", "") + ext;

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioConfig.getBucket())
                            .object(objectName)
                            .stream(inputStream, -1, 50 * 1024 * 1024) // 最大 50MB
                            .contentType(contentType)
                            .build());

            log.info("文件上传成功: {}", objectName);
            return objectName;
        } catch (Exception e) {
            log.error("文件上传失败: directory={}, filename={}", directory, filename, e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    /**
     * 获取文件下载流
     */
    public InputStream download(String objectName) {
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(minioConfig.getBucket())
                            .object(objectName)
                            .build());
        } catch (Exception e) {
            log.error("文件下载失败: {}", objectName, e);
            throw new RuntimeException("文件下载失败", e);
        }
    }

    /**
     * 生成预签名下载 URL（前端直接访问）
     */
    public String getPresignedUrl(String objectName) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(minioConfig.getBucket())
                            .object(objectName)
                            .expiry(minioConfig.getPresignedExpiry(), TimeUnit.MINUTES)
                            .build());
        } catch (Exception e) {
            log.error("生成预签名URL失败: {}", objectName, e);
            throw new RuntimeException("获取文件URL失败", e);
        }
    }

    /**
     * 删除文件
     */
    public boolean delete(String objectName) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(minioConfig.getBucket())
                            .object(objectName)
                            .build());
            return true;
        } catch (Exception e) {
            log.error("文件删除失败: {}", objectName, e);
            return false;
        }
    }

    /**
     * 上传图片（简化版）
     */
    public String uploadImage(String filename, InputStream inputStream) {
        return upload("images", filename, inputStream, "image/jpeg");
    }

    /**
     * 上传凭证
     */
    public String uploadVoucher(String filename, InputStream inputStream) {
        return upload("vouchers", filename, inputStream, "image/png");
    }

    /**
     * 上传语音
     */
    public String uploadVoice(String filename, InputStream inputStream) {
        return upload("voice", filename, inputStream, "audio/mp3");
    }
}
