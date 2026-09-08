package com.example.gymmanagesystem.controller;

import com.example.gymmanagesystem.pojo.Admin;
import com.example.gymmanagesystem.service.AdminService;
import com.example.gymmanagesystem.service.HuiyuanService;
import com.example.gymmanagesystem.service.QicaiService;
import com.example.gymmanagesystem.service.YuangongService;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@AllArgsConstructor
public class AdminController {
    private static final String SESSION_ADMIN = "admin";
    private final AdminService adminService;
    private final HuiyuanService huiyuanService;
    private final YuangongService yuangongService;
    private final QicaiService qicaiService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestParam String username, @RequestParam String password,HttpSession session) {
        Admin admin = adminService.login(username, password);
        HashMap<String, Object> map = new HashMap<>();
        if (admin == null) {
            map.put("success", false);
            map.put("message", "用户名或密码错误");
            return ResponseEntity.ok(map);
        }
        //登录成功后，把admin对象和其他信息也存入session中
        putAdminInSession(session, admin);
        map.put("success", true);
        return ResponseEntity.ok(map);
    }

    @GetMapping("/adminMain")
    public ResponseEntity<Map<String, Object>> adminMain(HttpSession session) {
        HashMap<String, Object> body = new HashMap<>();
        body.put("success",true);
        body.put("memberTotal",session.getAttribute("memberTotal"));
        body.put("staffTotal",session.getAttribute("staffTotal"));
        body.put("equipmentTotal",session.getAttribute("equipmentTotal"));
        body.put("humanTotal",session.getAttribute("humanTotal"));
        return ResponseEntity.ok(body);
    }

    //获取总和信息并存入session
    private void putAdminInSession(HttpSession session, Admin admin){
        // 登录管理员时清除会员角色，避免与 member 共存导致双角色越权
        session.removeAttribute("member");
        session.setAttribute(SESSION_ADMIN, admin);
        HuiyuanController.saveInfoInSession(session, huiyuanService, yuangongService, qicaiService);
    }
}
