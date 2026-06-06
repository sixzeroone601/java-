package com.example.gymmanagesystem.controller;

import com.example.gymmanagesystem.pojo.Yuangong;
import com.example.gymmanagesystem.service.YuangongService;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class EmployeeController {
    @Resource
    private YuangongService yuangongService;

    @GetMapping("/employees")
    public ResponseEntity<Map<String, Object>> getEmployees() {
        List<Yuangong> allYuangong = yuangongService.getAllYuangong();
        Map<String, Object> employees = new HashMap<>();
        employees.put("success", true);
        employees.put("员工列表", allYuangong);
        return ResponseEntity.ok(employees);
    }
}
