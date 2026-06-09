package com.example.gymmanagesystem.service.impl;

import com.example.gymmanagesystem.mapper.EnrollMapper;
import com.example.gymmanagesystem.service.EnrollService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class EnrollServiceImpl implements EnrollService {
    private final EnrollMapper enrollMapper;
    @Override
    public void addEnroll(Integer userId, Integer subjectId) {
        enrollMapper.addEnroll(userId, subjectId);
    }

    @Override
    public void deleteEnroll(Integer userId, Integer subjectId) {
        enrollMapper.deleteEnroll(userId, subjectId);
    }
}
