package com.example.gymmanagesystem.mapper;

import com.example.gymmanagesystem.pojo.Yuangong;

import java.util.List;

public interface YuangongMapper {
    Integer getYuangongCount();

    List<Yuangong> getAllYuangong();
}
