package com.recruit.manage.entity;

import lombok.Getter;

/**
 * 阅读状态枚举
 * 对应数据库字段：sys_notice_target.read_status
 */
@Getter
public enum ReadStatusEnum {

    /**
     * 未读
     */
    UNREAD(0, "未读"),

    /**
     * 已读
     */
    READ(1, "已读");

    private final Integer code;
    private final String desc;

    ReadStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static ReadStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ReadStatusEnum readStatusEnum : values()) {
            if (readStatusEnum.getCode().equals(code)) {
                return readStatusEnum;
            }
        }
        return null;
    }
}