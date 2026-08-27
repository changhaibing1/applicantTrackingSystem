package com.recruit.manage.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 统计计算工具类
 * 提供6类转化率计算方法，分母为0返回0，结果保留两位小数
 * 
 * 计算公式：
 * 1. 岗位响应率 = 被响应岗位数 ÷ 岗位需求总数
 * 2. 初筛通过率 = 企划初筛通过量 ÷ 简历投递量
 * 3. 二筛通过率 = 用人复筛通过量 ÷ 企划初筛通过量
 * 4. 面试通过率 = 面试通过人数 ÷ 用人复筛通过量
 * 5. 招录成功率 = 实际入场人数 ÷ 面试通过人数
 * 6. 岗位满足率 = 实际入场人数 ÷ 岗位需求数
 */
public class StatCalculateUtil {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    /**
     * 计算岗位响应率
     * 
     * @param respondedJobs 被响应岗位数
     * @param totalJobs 岗位需求总数
     * @return 岗位响应率（保留两位小数）
     */
    public static BigDecimal calculateJobResponseRate(Integer respondedJobs, Integer totalJobs) {
        return divide(respondedJobs, totalJobs);
    }

    /**
     * 计算初筛通过率
     * 
     * @param planPassNum 企划初筛通过量
     * @param sendCvNum 简历投递量
     * @return 初筛通过率（保留两位小数）
     */
    public static BigDecimal calculateFirstScreenRate(Integer planPassNum, Integer sendCvNum) {
        return divide(planPassNum, sendCvNum);
    }

    /**
     * 计算二筛通过率
     * 
     * @param deptPassNum 用人复筛通过量
     * @param planPassNum 企划初筛通过量
     * @return 二筛通过率（保留两位小数）
     */
    public static BigDecimal calculateSecondScreenRate(Integer deptPassNum, Integer planPassNum) {
        return divide(deptPassNum, planPassNum);
    }

    /**
     * 计算面试通过率
     * 
     * @param interviewPassNum 面试通过人数
     * @param deptPassNum 用人复筛通过量
     * @return 面试通过率（保留两位小数）
     */
    public static BigDecimal calculateInterviewRate(Integer interviewPassNum, Integer deptPassNum) {
        return divide(interviewPassNum, deptPassNum);
    }

    /**
     * 计算招录成功率
     * 
     * @param entryNum 实际入场人数
     * @param interviewPassNum 面试通过人数
     * @return 招录成功率（保留两位小数）
     */
    public static BigDecimal calculateRecruitSuccessRate(Integer entryNum, Integer interviewPassNum) {
        return divide(entryNum, interviewPassNum);
    }

    /**
     * 计算岗位满足率
     * 
     * @param entryNum 实际入场人数
     * @param jobDemandNum 岗位需求数
     * @return 岗位满足率（保留两位小数）
     */
    public static BigDecimal calculateJobSatisfactionRate(Integer entryNum, Integer jobDemandNum) {
        return divide(entryNum, jobDemandNum);
    }

    /**
     * 安全除法计算
     * 分母为0返回0，结果保留两位小数
     * 
     * @param numerator 分子
     * @param denominator 分母
     * @return 计算结果
     */
    public static BigDecimal divide(Integer numerator, Integer denominator) {
        if (numerator == null || denominator == null || denominator == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(numerator)
                .divide(BigDecimal.valueOf(denominator), SCALE, ROUNDING_MODE);
    }

    /**
     * 安全除法计算（长整型）
     * 分母为0返回0，结果保留两位小数
     * 
     * @param numerator 分子
     * @param denominator 分母
     * @return 计算结果
     */
    public static BigDecimal divide(Long numerator, Long denominator) {
        if (numerator == null || denominator == null || denominator == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(numerator)
                .divide(BigDecimal.valueOf(denominator), SCALE, ROUNDING_MODE);
    }

    /**
     * 将BigDecimal转换为百分比字符串
     * 
     * @param value 小数
     * @return 百分比字符串（如：35.50%）
     */
    public static String toPercentage(BigDecimal value) {
        if (value == null) {
            return "0.00%";
        }
        return value.multiply(BigDecimal.valueOf(100)).setScale(SCALE, ROUNDING_MODE) + "%";
    }

    /**
     * 将BigDecimal转换为字符串（保留两位小数）
     * 
     * @param value 小数
     * @return 字符串（如：35.50）
     */
    public static String toDecimalString(BigDecimal value) {
        if (value == null) {
            return "0.00";
        }
        return value.setScale(SCALE, ROUNDING_MODE).toString();
    }
}