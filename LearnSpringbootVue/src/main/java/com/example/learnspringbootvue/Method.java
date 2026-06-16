package com.example.learnspringbootvue;

public class Method {
    public int add(int a, int b) {
        return a + b;
    }


    /**
     * 根据分数判断等级
     *
     * @param score 学生分数 0~100
     * @throws IllegalArgumentException 分数小于0抛出异常
     */
    public String getScoreLevel(double score) {
        // 负数直接抛异常
        if (score < 0) {
            throw new IllegalArgumentException("成绩不能为负数，当前输入：" + score);
        }
        // 超过100也做限制
        if (score > 100) {
            throw new IllegalArgumentException("成绩不能大于100，当前输入：" + score);
        }

        if (score >= 90) {
            return "A";
        } else if (score >= 80) {
            return "B";
        } else if (score >= 70) {
            return "C";
        } else if (score >= 60) {
            return "D";
        } else {
            return "E";
        }
    }
}
