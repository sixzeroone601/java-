package com.example.gymmanagesystem.service.impl;

import com.example.gymmanagesystem.mapper.QicaiMapper;
import com.example.gymmanagesystem.pojo.Qicai;
import com.example.gymmanagesystem.service.QicaiService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
//自动创建构造方法
@AllArgsConstructor
public class QicaiServiceImpl implements QicaiService {
    private final QicaiMapper qicaiMapper;

    @Override
    public Integer getQicaiCount() {
        return qicaiMapper.getQicaiCount();
    }

    @Override
    public List<Qicai> getAllQicai() {
        return qicaiMapper.getAllQicai();
    }
}
