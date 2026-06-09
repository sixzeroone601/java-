package com.example.gymmanagesystem.mapper;

public interface EnrollMapper {
    void addEnroll(Integer userId, Integer subjectId);

    void deleteEnroll(Integer userId, Integer subjectId);
}
