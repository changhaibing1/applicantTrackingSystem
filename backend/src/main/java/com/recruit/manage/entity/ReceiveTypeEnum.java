package com.recruit.manage.entity;

import lombok.Getter;

/**
 * 接收用户类型枚举
 * 对应数据库字段：sys_notice.receive_type
 */
@Getter
public enum ReceiveTypeEnum {

    /**
     * 全体用户
     */
    ALL_USERS(1, "全体用户"),

    /**
     * 指定用户
     */
    SPECIFIED_USERS(2, "指定用户");

    private final Integer code;
    private final String desc;

    ReceiveTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static ReceiveTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ReceiveTypeEnum receiveTypeEnum : values()) {
            if (receiveTypeEnum.getCode().equals(code)) {
                return receiveTypeEnum;
            }
        }
        return null;
    }
}