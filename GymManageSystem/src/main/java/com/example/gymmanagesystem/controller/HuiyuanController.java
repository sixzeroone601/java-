package com.example.gymmanagesystem.controller;

import com.example.gymmanagesystem.pojo.Huiyuan;
import com.example.gymmanagesystem.service.HuiyuanService;
import com.example.gymmanagesystem.service.QicaiService;
import com.example.gymmanagesystem.service.YuangongService;
import com.example.gymmanagesystem.utils.DateUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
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
    @Resource
    private YuangongService yuangongService;
    @Resource
    private QicaiService qicaiService;
    /**
     * 获取会员列表
     */
    @GetMapping("/huiyuan")
    public ResponseEntity<Map<String, Object>> getHuiyuan() {
        List<Huiyuan> allHuiyuan = huiyuanService.getAllHuiyuan();
        Map<String, Object> huiyuanMap = new HashMap<>();
        huiyuanMap.put("success", true);
        huiyuanMap.put("会员列表", allHuiyuan);
        return ResponseEntity.ok(huiyuanMap);
    }

    /**
     * 添加会员
     */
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

    /**
     * 删除会员
     */
    @PostMapping("/deleteHuiyuanById")
    public ResponseEntity<Map<String, Object>> deleteHuiyuanById(@RequestParam Integer id) {
        huiyuanService.deleteHuiyuanById(id);
        Map<String, Object> huiyuanMap = new HashMap<>();
        huiyuanMap.put("success", true);
        return ResponseEntity.ok(huiyuanMap);
    }

    /**
     * 修改会员信息
     */
    @PostMapping("/updateHuiyuanById")
    public ResponseEntity<Map<String, Object>> updateHuiyuanById(@RequestBody Huiyuan huiyuan) {
        String time = DateUtil.getTodayDate();
        huiyuan.setCreateTime(time);
        huiyuanService.updateHuiyuanById(huiyuan);
        Map<String, Object> huiyuanMap = new HashMap<>();
        huiyuanMap.put("success", true);
        return ResponseEntity.ok(huiyuanMap);
    }

    /**
     * 会员登录
     */
    @PostMapping("/huiyuanLogin")
    public ResponseEntity<Map<String, Object>> huiyuanLogin(HttpSession session, @RequestParam String cardno, @RequestParam String pass) {
        log.info("会员登录：cardno={}", cardno);
        Map<String, Object> result = new HashMap<>();
        Huiyuan huiyuan = huiyuanService.login(cardno, pass);
        if (huiyuan != null) {
            result.put("success", true);
            result.put("message", "登录成功");
            result.put("data", huiyuan);
            //将会员信息存入session中
            // 登录会员时清除管理员角色，避免与 admin 共存导致双角色越权
            session.removeAttribute("admin");
            session.setAttribute("member", huiyuan);
            //登录成功后，把总和信息也存入session中
            putUserInSession(session);
        } else {
            result.put("success", false);
            result.put("message", "卡号或密码错误");
        }
        return ResponseEntity.ok(result);
    }

    /**
     * 获取当前登录会员信息
     */
    @GetMapping("/getCurrentMember")
    public ResponseEntity<Map<String, Object>> getCurrentMember(HttpSession session) {
        Huiyuan member = (Huiyuan) session.getAttribute("member");
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", member);
        return ResponseEntity.ok(result);
    }

    /**
     *注销会员\管理员账号
     */
    @GetMapping("/logout")
    public ResponseEntity<Map<String, Object>> logOutCurrentMember(HttpSession session) {
        session.invalidate();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        return ResponseEntity.ok(result);
    }

    //获取总和信息并存入session
    private void putUserInSession(HttpSession session){
        saveInfoInSession(session, huiyuanService, yuangongService, qicaiService);
    }

    public static void saveInfoInSession(HttpSession session, HuiyuanService huiyuanService, YuangongService yuangongService, QicaiService qicaiService) {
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
