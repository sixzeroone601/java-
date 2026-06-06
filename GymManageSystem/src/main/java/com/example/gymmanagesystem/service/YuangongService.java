package com.example.gymmanagesystem.service;

import com.example.gymmanagesystem.pojo.Yuangong;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface YuangongService {
    Integer getYuangongCount();
    List<Yuangong> getAllYuangong();
}
