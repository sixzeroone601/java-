package com.example.gymmanagesystem.service;

import com.example.gymmanagesystem.pojo.Subject;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface MemberSubjectService {
    List<Subject> getMySubject(Integer id);
}
