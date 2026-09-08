package com.example.gymmanagesystem.controller;

import com.example.gymmanagesystem.pojo.Huiyuan;
import com.example.gymmanagesystem.pojo.Subject;
import com.example.gymmanagesystem.service.MemberSubjectService;
import com.example.gymmanagesystem.service.SubjectService;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequestMapping("/api")
@RestController
@AllArgsConstructor
public class SubjectController {
    private final SubjectService subjectService;
    private final MemberSubjectService memberSubjectService;
    /**
     * 获取课程列表
     */
    @GetMapping("/subject")
    public ResponseEntity<Map<String, Object>> getSubject() {
        List<Subject> allSubject = subjectService.getAllSubject();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", allSubject);
        return ResponseEntity.ok(result);
    }

    /**
     * 增加课程
     */
    @PostMapping("/addsubject")
    public ResponseEntity<Map<String, Object>> addSubject(@RequestBody Subject subject) {
        subjectService.addSubject(subject);
        HashMap<String, Object> result = new HashMap<>();
        result.put("success",true);
        return ResponseEntity.ok(result);
    }

    /**
     * 删除课程
     */
    @DeleteMapping("/deletesubject")
    public ResponseEntity<Map<String, Object>> deleteSubject(@RequestParam Integer id) {
        subjectService.deleteSubject(id);
        HashMap<String, Object> result = new HashMap<>();
        result.put("success",true);
        return ResponseEntity.ok(result);
    }

    /**
     * 修改课程
     */
    @PutMapping("/updatesubject")
    public ResponseEntity<Map<String, Object>> updateSubject(@RequestBody Subject sub) {
        Subject subject = subjectService.updateSubject(sub);
        HashMap<String, Object> result = new HashMap<>();
        result.put("success",true);
        result.put("data",subject);
        return ResponseEntity.ok(result);
    }

    /**
     * 获取每个会员报名的课程
     */
    @GetMapping("/mysubject")
    public ResponseEntity<Map<String, Object>> getMySubject(HttpSession session) {
        Huiyuan member = (Huiyuan) session.getAttribute("member");
        Integer id = member.getId();
        List<Subject> subjects = memberSubjectService.getMySubject(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", subjects);
        return ResponseEntity.ok(result);
    }
}
