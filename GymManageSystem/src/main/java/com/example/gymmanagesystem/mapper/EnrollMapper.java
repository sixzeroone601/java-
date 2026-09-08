package com.example.gymmanagesystem.mapper;

import com.example.gymmanagesystem.pojo.Subject;

import java.util.List;

public interface EnrollMapper {
    void addEnroll(Integer userId, Integer subjectId);

    void deleteEnroll(Integer userId, Integer subjectId);

    /**
     * 查询某会员是否已报名某课程（用于重复报名校验）
     */
    Integer countEnroll(Integer userId, Integer subjectId);

    /**
     * 查询某会员已报名的全部课程（用于 AI 健身助手结合选课记录给建议）
     */
    List<Subject> findEnrolledSubjects(Integer userId);
}
