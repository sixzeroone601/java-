package com.example.gymmanagesystem.service;

import com.example.gymmanagesystem.pojo.Huiyuan;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface HuiyuanService {
    Integer getHuiyuanCount();

    List<Huiyuan> getAllHuiyuan();

    boolean addHuiyuan(Huiyuan huiyuan);

    void deleteHuiyuanById(Integer id);

    void updateHuiyuanById(Huiyuan huiyuan);

    Huiyuan login(String cardno, String pass);
}
