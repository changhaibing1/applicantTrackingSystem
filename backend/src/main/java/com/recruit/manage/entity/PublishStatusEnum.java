package com.recruit.manage.entity;

import lombok.Getter;

/**
 * 发布状态枚举
 * 对应数据库字段：sys_notice.publish_status
 */
@Getter
public enum PublishStatusEnum {

    /**
     * 草稿
     */
    DRAFT(0, "草稿"),

    /**
     * 已发布
     */
    PUBLISHED(1, "已发布"),

    /**
     * 已撤销
     */
    CANCELLED(2, "已撤销");

    private final Integer code;
    private final String desc;

    PublishStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static PublishStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (PublishStatusEnum publishStatusEnum : values()) {
            if (publishStatusEnum.getCode().equals(code)) {
                return publishStatusEnum;
            }
        }
        return null;
    }
}