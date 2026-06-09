package com.example.gymmanagesystem.mapper;

import com.example.gymmanagesystem.pojo.Subject;

import java.util.List;

public interface MemberSubjectMapper {
    List<Subject> getMySubject(Integer id);
}
