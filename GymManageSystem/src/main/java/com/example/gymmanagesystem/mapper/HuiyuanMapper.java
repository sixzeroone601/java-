package com.example.gymmanagesystem.mapper;

import com.example.gymmanagesystem.pojo.Huiyuan;

import java.util.List;

public interface HuiyuanMapper {
    Integer getHuiyuanCount();

    List<Huiyuan> getAllHuiyuan();
}
