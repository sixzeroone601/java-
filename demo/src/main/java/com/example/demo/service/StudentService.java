package com.example.demo.service;

import com.example.demo.dao.Student;
import com.example.demo.dto.StudentDto;

public interface StudentService {
    //    查询学生积木块
    Student getStudentById(long id);

    //    增加学生积木块
    void addStudent(StudentDto studentDto);

    //    删除学生
    void deleteStudentById(long id);

    //    修改学生
    void updateStudentById(long id, StudentDto studentDto);


}
