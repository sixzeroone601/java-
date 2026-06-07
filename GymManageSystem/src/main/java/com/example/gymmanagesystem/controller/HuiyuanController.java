package com.example.gymmanagesystem.controller;

import com.example.gymmanagesystem.pojo.Huiyuan;
import com.example.gymmanagesystem.service.HuiyuanService;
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
public class HuiyuanController {
    @Resource
    private HuiyuanService huiyuanService;

    @GetMapping("/huiyuan")
    public ResponseEntity<Map<String, Object>> getHuiyuan() {
        List<Huiyuan> allHuiyuan = huiyuanService.getAllHuiyuan();
        Map<String, Object> huiyuanMap = new HashMap<>();
        huiyuanMap.put("success", true);
        huiyuanMap.put("会员列表", allHuiyuan);
        return ResponseEntity.ok(huiyuanMap);
    }

    @PostMapping("/addHuiyuan")
    public ResponseEntity<Map<String, Object>> addHuiyuan(@RequestBody Huiyuan huiyuan) {
        String time = DateUtil.getTodayDate();
        huiyuan.setCreateTime(time);
        log.info("会员信息：{}", huiyuan);
        Map<String, Object> huiyuanMap = new HashMap<>();
        boolean isAdd = huiyuanService.addHuiyuan(huiyuan);
        if (isAdd) {
            huiyuanMap.put("success", true);
        } else {
            huiyuanMap.put("success", false);
        }
        return ResponseEntity.ok(huiyuanMap);
    }

    @PostMapping("/deleteHuiyuanById")
    public ResponseEntity<Map<String, Object>> deleteHuiyuanById(@RequestParam Integer id) {
        huiyuanService.deleteHuiyuanById(id);
        Map<String, Object> huiyuanMap = new HashMap<>();
        huiyuanMap.put("success", true);
        return ResponseEntity.ok(huiyuanMap);
    }

    @PostMapping("/updateHuiyuanById")
    public ResponseEntity<Map<String, Object>> updateHuiyuanById(@RequestBody Huiyuan huiyuan) {
        String time = DateUtil.getTodayDate();
        huiyuan.setCreateTime(time);
        huiyuanService.updateHuiyuanById(huiyuan);
        Map<String, Object> huiyuanMap = new HashMap<>();
        huiyuanMap.put("success", true);
        return ResponseEntity.ok(huiyuanMap);
    }

    @PostMapping("/huiyuanLogin")
    public ResponseEntity<Map<String, Object>> huiyuanLogin(@RequestParam String cardno, @RequestParam String pass) {
        log.info("会员登录：cardno={}", cardno);
        Map<String, Object> result = new HashMap<>();
        Huiyuan huiyuan = huiyuanService.login(cardno, pass);
        if (huiyuan != null) {
            result.put("success", true);
            result.put("message", "登录成功");
            result.put("data", huiyuan);
        } else {
            result.put("success", false);
            result.put("message", "卡号或密码错误");
        }
        return ResponseEntity.ok(result);
    }
}