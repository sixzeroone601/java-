package com.example.gymmanagesystem.controller;

import com.example.gymmanagesystem.pojo.Admin;
import com.example.gymmanagesystem.response.Response;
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
        if (admin == null) {
            return Response.fail("用户名或密码错误");
        }
        //登录成功后，把admin对象和其他信息也存入session中
        putAdminInSession(session, admin);
        return ResponseEntity.ok(Response.success());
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
        session.setAttribute(SESSION_ADMIN, admin);
        Integer memberTotal = huiyuanService.getHuiyuanCount();
        Integer staffTotal = yuangongService.getYuangongCount();
        Integer equipmentTotal = qicaiService.getQicaiCount();
        Integer humanTotal = memberTotal + staffTotal ;
        session.setAttribute("memberTotal", memberTotal);
        session.setAttribute("staffTotal", staffTotal);
        session.setAttribute("equipmentTotal", equipmentTotal);
        session.setAttribute("humanTotal", humanTotal);
    }
}
