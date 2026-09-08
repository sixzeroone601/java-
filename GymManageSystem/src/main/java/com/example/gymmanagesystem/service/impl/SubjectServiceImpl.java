package com.example.gymmanagesystem.service.impl;

import com.example.gymmanagesystem.mapper.SubjectMapper;
import com.example.gymmanagesystem.pojo.Subject;
import com.example.gymmanagesystem.service.SubjectService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@AllArgsConstructor
public class SubjectServiceImpl implements SubjectService {
    private final SubjectMapper subjectMapper;
    @Override
    public List<Subject> getAllSubject() {
        return subjectMapper.getAllSubject();
    }

    @Override
    public void addSubject(Subject subject) {
        subjectMapper.addSubject(subject);
    }

    @Override
    public void deleteSubject(Integer id) {
        subjectMapper.deleteSubject(id);
    }

    @Override
    public Subject updateSubject(Subject subject) {
        subjectMapper.updateSubject(subject);
        return subject;
    }
}
