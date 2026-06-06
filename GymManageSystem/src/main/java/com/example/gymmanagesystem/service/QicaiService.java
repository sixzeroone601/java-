package com.example.gymmanagesystem.service;

import com.example.gymmanagesystem.pojo.Qicai;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface QicaiService {
    //查询所有器材数量
    Integer getQicaiCount();
    List<Qicai> getAllQicai();
}
