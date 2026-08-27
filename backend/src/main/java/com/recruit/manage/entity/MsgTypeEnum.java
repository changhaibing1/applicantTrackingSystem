package com.recruit.manage.entity;

import lombok.Getter;

/**
 * 消息类型枚举
 * 对应数据库字段：sys_notice.msg_type
 */
@Getter
public enum MsgTypeEnum {

    /**
     * 系统消息
     */
    SYSTEM(1, "系统消息"),

    /**
     * 通知公告
     */
    NOTICE(2, "通知公告");

    private final Integer code;
    private final String desc;

    MsgTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static MsgTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (MsgTypeEnum typeEnum : values()) {
            if (typeEnum.getCode().equals(code)) {
                return typeEnum;
            }
        }
        return null;
    }
}