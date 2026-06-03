package com.example.demo.service;

import com.example.demo.dao.Student;
import com.example.demo.dao.StudentRepository;
import com.example.demo.dto.StudentDto;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class StudentServiceImpl implements StudentService {
    @Autowired
    private StudentRepository studentRepository;

    //    查询学生积木块
    @Override
    public Student getStudentById(long id) {
        return studentRepository.findById(id).orElseThrow(RuntimeException::new);
    }

    //    增加学生积木块
    @Override
    public void addStudent(StudentDto studentDto) {
//        System.out.println(studentDto);
        Student student = new Student();
        BeanUtils.copyProperties(studentDto, student);
//        System.out.println(student);
        studentRepository.save(student);
    }

    //    删除学生
    @Override
    public void deleteStudentById(long id) {
        studentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("ID不存在！"));
        studentRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void updateStudentById(long id, StudentDto studentDto) {
        Student student = new Student();
//        找到数据库中的那条数据
        Student oneStudent = studentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("ID不存在！"));
//        判断名字不为空且与数据库中该数据现在名字不同
        if (StringUtils.hasLength(studentDto.getName()) && !oneStudent.getName().equals(studentDto.getName())) {
            oneStudent.setName(studentDto.getName());
        }
        //        判断邮箱不为空且与数据库中该数据现在邮箱不同
        if (StringUtils.hasLength(studentDto.getEmail()) && !oneStudent.getEmail().equals(studentDto.getEmail())) {
            oneStudent.setEmail(studentDto.getEmail());
        }
//        岁数无所谓啊
        oneStudent.setAge(studentDto.getAge());
//        把值复制到实体类，因为实体类才能对接数据库
        BeanUtils.copyProperties(oneStudent, student);
        studentRepository.save(student);
    }


}
