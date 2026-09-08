package com.example.gymmanagesystem.service;

import com.example.gymmanagesystem.pojo.Subject;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface SubjectService {
    List<Subject> getAllSubject();

    void addSubject(Subject subject);

    void deleteSubject(Integer id);

    Subject updateSubject(Subject subject);
}
