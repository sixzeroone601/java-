package com.example.gymmanagesystem.controller;

import com.example.gymmanagesystem.pojo.Huiyuan;
import com.example.gymmanagesystem.service.EnrollService;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RequestMapping("/api")
@RestController
@AllArgsConstructor
public class EnrollController {
    private final EnrollService enrollService;
    /**
     * 添加报名信息
     */
    @PostMapping("/addEnroll")
    public ResponseEntity<Map<String, Object>> addEnroll(HttpSession session,Integer subjectId) {
        //从session中获取会员ID
        Huiyuan huiyuan = (Huiyuan) session.getAttribute("member");
        Integer userId = huiyuan.getId();
        enrollService.addEnroll(userId,subjectId);
        HashMap<String, Object> res = new HashMap<>();
        res.put("success", true);
        return ResponseEntity.ok(res);
    }

    /**
     * 删除报名信息（取消选课）
     */
    @DeleteMapping("/deleteEnroll")
    public ResponseEntity<Map<String, Object>> deleteEnroll(HttpSession session,@RequestParam Integer subjectId) {
        //从session中获取会员ID
        Huiyuan huiyuan = (Huiyuan) session.getAttribute("member");
        Integer userId = huiyuan.getId();
        //删除报名信息
        enrollService.deleteEnroll(userId,subjectId);
        HashMap<String, Object> res = new HashMap<>();
        res.put("success", true);
        return ResponseEntity.ok(res);
    }
}
