package com.example.demo.controller;

import com.example.demo.Response;
import com.example.demo.dao.Student;
import com.example.demo.dto.StudentDto;
import com.example.demo.service.StudentService;
import com.example.demo.vo.StudentVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class StudentController {
    @Autowired
    private StudentService studentService;

    @GetMapping("/student/{id}")
    public Response<StudentVo> getStudentById(@PathVariable long id){
        Student student = studentService.getStudentById(id);
        StudentVo studentVo = new StudentVo();
        BeanUtils.copyProperties(student,studentVo);
        return Response.success(studentVo);
    }

    @PostMapping("/student")
    public Response<StudentVo> addStudent(@RequestBody StudentDto studentDto){
        studentService.addStudent(studentDto);
        return Response.success_noInfo();
    }

    @DeleteMapping("/student/{id}")
    public void deleteStudent(@PathVariable long id) {
        studentService.deleteStudentById(id);
    }

    @PutMapping("/student/{id}")
    public Response<StudentDto> updateStudentById(@PathVariable long id,@RequestBody StudentDto studentDto){
        studentDto.setId(id);
        studentService.updateStudentById(id,studentDto);
        return Response.success(studentDto);
    }
}
