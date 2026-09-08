package com.example.gymmanagesystem.mapper;

import com.example.gymmanagesystem.pojo.Subject;

import java.util.List;

public interface SubjectMapper {
    List<Subject> getAllSubject();

    void addSubject(Subject subject);

    void deleteSubject(Integer id);

    void updateSubject(Subject subject);
}
