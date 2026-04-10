package com.yejian.domain.identity.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体
 */
@Data
@TableName("sys_user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 微信 openid */
    private String openid;

    /** 微信 unionid */
    private String unionid;

    /** 用户姓名 */
    private String name;

    /** 手机号（脱敏存储） */
    private String phone;

    /** 手机号完整（加密存储） */
    private String phoneEncrypted;

    /** 头像URL */
    private String avatar;

    /** 角色: owner / property / committee / super_admin */
    private String role;

    /** 身份核验等级 L0-L4 */
    private Integer verifyLevel;

    /** 所属社区ID */
    private Long communityId;

    /** 楼栋单元房号（如 3号楼2单元1801） */
    private String building;

    /** 房产面积（㎡） */
    private java.math.BigDecimal area;

    /** 房产证认证状态 */
    private String propertyCertStatus;

    /** 入住日期 */
    private LocalDateTime joinDate;

    /** session_key（加密存储，用于解密微信敏感数据） */
    private String sessionKey;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
