package com.example.gymmanagesystem.mapper;

import com.example.gymmanagesystem.pojo.Huiyuan;

import java.util.List;

public interface HuiyuanMapper {
    Integer getHuiyuanCount();

    List<Huiyuan> getAllHuiyuan();

    boolean addHuiyuan(Huiyuan huiyuan);

    void deleteHuiyuanById(Integer id);

    void updateHuiyuanById(Huiyuan huiyuan);

    Huiyuan login(String cardno, String pass);
}
