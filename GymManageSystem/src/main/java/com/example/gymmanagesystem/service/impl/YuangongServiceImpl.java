package com.example.gymmanagesystem.service.impl;

import com.example.gymmanagesystem.mapper.YuangongMapper;
import com.example.gymmanagesystem.pojo.Yuangong;
import com.example.gymmanagesystem.service.YuangongService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class YuangongServiceImpl implements YuangongService {
    private final YuangongMapper yuangongMapper;
    @Override
    public Integer getYuangongCount() {
        return yuangongMapper.getYuangongCount();
    }

    @Override
    public List<Yuangong> getAllYuangong() {
        return yuangongMapper.getAllYuangong();
    }
}
