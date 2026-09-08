package com.example.gymmanagesystem.service.impl;

import com.example.gymmanagesystem.mapper.HuiyuanMapper;
import com.example.gymmanagesystem.pojo.Huiyuan;
import com.example.gymmanagesystem.service.HuiyuanService;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HuiyuanServiceImpl implements HuiyuanService {
    @Resource
    private HuiyuanMapper huiyuanMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public Integer getHuiyuanCount() {
        return huiyuanMapper.getHuiyuanCount();
    }

    @Override
    public List<Huiyuan> getAllHuiyuan() {
        return huiyuanMapper.getAllHuiyuan();
    }

    @Override
    public boolean addHuiyuan(Huiyuan huiyuan) {
        huiyuan.setPass(encoder.encode(huiyuan.getPass()));
        return huiyuanMapper.addHuiyuan(huiyuan);
    }

    @Override
    public void deleteHuiyuanById(Integer id) {
        huiyuanMapper.deleteHuiyuanById(id);
    }

    @Override
    public void updateHuiyuanById(Huiyuan huiyuan) {
        huiyuanMapper.updateHuiyuanById(huiyuan);
    }

    @Override
    public Huiyuan login(String cardno, String pass) {
        Huiyuan huiyuan = huiyuanMapper.login(cardno);
        if (huiyuan == null) {
            return null;
        }
        // 已哈希：直接比对
        if (encoder.matches(pass, huiyuan.getPass())) {
            return huiyuan;
        }
        // 兼容旧明文密码：首次登录自动升级为 BCrypt 哈希
        if (pass.equals(huiyuan.getPass())) {
            huiyuan.setPass(encoder.encode(pass));
            huiyuanMapper.updateHuiyuanById(huiyuan);
            return huiyuan;
        }
        return null;
    }
}
