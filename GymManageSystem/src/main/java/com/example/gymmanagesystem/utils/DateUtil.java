package com.example.gymmanagesystem.utils;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 时间工具类
 * 一键获取当前日期（yyyy-MM-dd）
 */
public class DateUtil {

    // 全局只用一个格式
    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");

    /**
     * 一键获取当前日期字符串：yyyy-MM-dd
     */
    public static String getTodayDate() {
        return SDF.format(new Date());
    }
}