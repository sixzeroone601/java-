package com.example.gymmanagesystem.controller;

import com.example.gymmanagesystem.pojo.Yuangong;
import com.example.gymmanagesystem.service.YuangongService;
import com.example.gymmanagesystem.utils.DateUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
public class EmployeeController {
    @Resource
    private YuangongService yuangongService;

    /**
     * 获取所有员工信息
     */
    @GetMapping("/employees")
    public ResponseEntity<Map<String, Object>> getEmployees() {
        List<Yuangong> allYuangong = yuangongService.getAllYuangong();
        Map<String, Object> employees = new HashMap<>();
        employees.put("success", true);
        employees.put("员工列表", allYuangong);
        return ResponseEntity.ok(employees);
    }

    /**
     * 添加员工信息
     * @param yuangong yuangong
     */
    @PostMapping("/addEmployee")
    public ResponseEntity<Map<String, Object>> addEmployee(@RequestBody Yuangong yuangong) {
        // 获取当前时间，格式化成yyyy-MM-dd
        String time = DateUtil.getTodayDate() ;
        yuangong.setRuzhitime(time);
        log.info("员工信息：{}", yuangong);
        Map<String, Object> employees = new HashMap<>();
        boolean isAdd = yuangongService.addYuangong(yuangong);
        if (isAdd){
            employees.put("success", true);
        }else {
            employees.put("success", false);
        }
        return ResponseEntity.ok(employees);
    }

    /**
     * 删除员工信息
     * @param id id
     */
    @PostMapping("/deleteEmployeeById")
    public ResponseEntity<Map<String, Object>> deleteEmployeeById(@RequestParam Integer id) {
        yuangongService.deleteEmployeeById(id);
        Map<String, Object> employee = new HashMap<>();
        employee.put("success", true);
        return ResponseEntity.ok(employee);
    }

    /**
     * 修改员工信息
     * @param yuangong yuangong
     */
    @PostMapping("/updateEmployeeById")
    public ResponseEntity<Map<String, Object>> updateEmployeeById(@RequestBody Yuangong yuangong) {
        // 获取当前时间，格式化成yyyy-MM-dd
        String time = DateUtil.getTodayDate() ;
        yuangong.setRuzhitime(time);
        yuangongService.updateEmployeeById(yuangong);
        Map<String, Object> employee = new HashMap<>();
        employee.put("success", true);
        return ResponseEntity.ok(employee);
    }

}
