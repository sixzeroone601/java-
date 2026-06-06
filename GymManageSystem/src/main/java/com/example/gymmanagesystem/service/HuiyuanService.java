package com.example.gymmanagesystem.service;

import com.example.gymmanagesystem.pojo.Huiyuan;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface HuiyuanService {
    Integer getHuiyuanCount();
    List<Huiyuan> getAllHuiyuan();
}
