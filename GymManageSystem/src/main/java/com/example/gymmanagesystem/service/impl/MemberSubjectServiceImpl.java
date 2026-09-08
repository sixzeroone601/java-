package com.example.gymmanagesystem.service.impl;

import com.example.gymmanagesystem.mapper.MemberSubjectMapper;
import com.example.gymmanagesystem.pojo.Subject;
import com.example.gymmanagesystem.service.MemberSubjectService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class MemberSubjectServiceImpl implements MemberSubjectService {
    private final MemberSubjectMapper memberSubjectMapper;
    @Override
    public List<Subject> getMySubject(Integer id) {
        return memberSubjectMapper.getMySubject(id);
    }
}
