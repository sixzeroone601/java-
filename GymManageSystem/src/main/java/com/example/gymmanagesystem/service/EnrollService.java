package com.example.gymmanagesystem.service;

import org.springframework.stereotype.Service;

@Service
public interface EnrollService {

    void addEnroll(Integer userId, Integer subjectId);

    void deleteEnroll(Integer userId, Integer subjectId);
}
