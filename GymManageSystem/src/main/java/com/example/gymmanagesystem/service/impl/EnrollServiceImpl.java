package com.example.gymmanagesystem.service.impl;

import com.example.gymmanagesystem.exception.BusinessException;
import com.example.gymmanagesystem.mapper.EnrollMapper;
import com.example.gymmanagesystem.pojo.Subject;
import com.example.gymmanagesystem.service.EnrollService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class EnrollServiceImpl implements EnrollService {
    private final EnrollMapper enrollMapper;

    @Override
    public void addEnroll(Integer userId, Integer subjectId) {
        if (subjectId == null) {
            throw new BusinessException("请选择要报名的课程");
        }
        // 重复报名校验：同一会员对同一课程只能报名一次
        Integer count = enrollMapper.countEnroll(userId, subjectId);
        if (count != null && count > 0) {
            throw new BusinessException("您已报名该课程，请勿重复报名");
        }
        enrollMapper.addEnroll(userId, subjectId);
    }

    @Override
    public void deleteEnroll(Integer userId, Integer subjectId) {
        // 取消前先确认报名记录存在，避免"删 0 行也提示成功"的假象
        Integer count = enrollMapper.countEnroll(userId, subjectId);
        if (count == null || count == 0) {
            throw new BusinessException("未找到该课程的报名记录，无法取消");
        }
        enrollMapper.deleteEnroll(userId, subjectId);
    }

    @Override
    public List<Subject> findEnrolledSubjects(Integer userId) {
        return enrollMapper.findEnrolledSubjects(userId);
    }
}
