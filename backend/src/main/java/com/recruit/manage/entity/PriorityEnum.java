package com.recruit.manage.entity;

import lombok.Getter;

/**
 * 优先级枚举
 * 对应数据库字段：sys_notice.priority
 */
@Getter
public enum PriorityEnum {

    /**
     * 高优先级
     */
    HIGH(1, "高"),

    /**
     * 中优先级
     */
    MEDIUM(2, "中"),

    /**
     * 低优先级
     */
    LOW(3, "低");

    private final Integer code;
    private final String desc;

    PriorityEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static PriorityEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (PriorityEnum priorityEnum : values()) {
            if (priorityEnum.getCode().equals(code)) {
                return priorityEnum;
            }
        }
        return null;
    }
}