package com.yejian.domain.repair.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * 创建工单请求
 */
@Data
public class CreateWorkOrderRequest {

    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "分类不能为空")
    private String category;

    @NotBlank(message = "描述不能为空")
    private String description;

    /** 图片URL列表（先上传获取URL） */
    private List<String> images;

    /** 语音文件URL */
    private String voice;

    /** 预约时间 */
    private String appointmentTime;
}
