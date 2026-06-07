package com.example.gymmanagesystem.controller;

import com.example.gymmanagesystem.pojo.Qicai;
import com.example.gymmanagesystem.service.QicaiService;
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
public class QicaiController {
    @Resource
    private QicaiService qicaiService;

    @GetMapping("/qicai")
    public ResponseEntity<Map<String, Object>> getQicai() {
        List<Qicai> allQicai = qicaiService.getAllQicai();
        Map<String, Object> qicaiMap = new HashMap<>();
        qicaiMap.put("success", true);
        qicaiMap.put("器材列表", allQicai);
        return ResponseEntity.ok(qicaiMap);
    }

    @PostMapping("/addQicai")
    public ResponseEntity<Map<String, Object>> addQicai(@RequestBody Qicai qicai) {
        log.info("器材信息：{}", qicai);
        Map<String, Object> qicaiMap = new HashMap<>();
        boolean isAdd = qicaiService.addQicai(qicai);
        if (isAdd) {
            qicaiMap.put("success", true);
        } else {
            qicaiMap.put("success", false);
        }
        return ResponseEntity.ok(qicaiMap);
    }

    @PostMapping("/deleteQicaiById")
    public ResponseEntity<Map<String, Object>> deleteQicaiById(@RequestParam Integer id) {
        qicaiService.deleteQicaiById(id);
        Map<String, Object> qicaiMap = new HashMap<>();
        qicaiMap.put("success", true);
        return ResponseEntity.ok(qicaiMap);
    }

    @PostMapping("/updateQicaiById")
    public ResponseEntity<Map<String, Object>> updateQicaiById(@RequestBody Qicai qicai) {
        qicaiService.updateQicaiById(qicai);
        Map<String, Object> qicaiMap = new HashMap<>();
        qicaiMap.put("success", true);
        return ResponseEntity.ok(qicaiMap);
    }
}