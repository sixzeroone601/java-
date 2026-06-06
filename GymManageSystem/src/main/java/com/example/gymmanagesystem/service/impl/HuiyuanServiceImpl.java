package com.example.gymmanagesystem.service.impl;

import com.example.gymmanagesystem.mapper.HuiyuanMapper;
import com.example.gymmanagesystem.pojo.Huiyuan;
import com.example.gymmanagesystem.service.HuiyuanService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class HuiyuanServiceImpl implements HuiyuanService {
    private final HuiyuanMapper huiyuanMapper;

    @Override
    public Integer getHuiyuanCount() {
        return huiyuanMapper.getHuiyuanCount();
    }

    @Override
    public List<Huiyuan> getAllHuiyuan() {
        return huiyuanMapper.getAllHuiyuan();
    }
}
