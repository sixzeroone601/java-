package com.example.gymmanagesystem.service;

import com.example.gymmanagesystem.pojo.Subject;

import java.util.List;

public interface EnrollService {

    void addEnroll(Integer userId, Integer subjectId);

    void deleteEnroll(Integer userId, Integer subjectId);

    /**
     * 查询某会员已报名的全部课程（AI 健身助手结合选课记录给建议用）
     */
    List<Subject> findEnrolledSubjects(Integer userId);
}
