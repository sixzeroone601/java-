package com.example.gymmanagesystem.service;

import com.example.gymmanagesystem.pojo.Yuangong;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface YuangongService {
    Integer getYuangongCount();

    List<Yuangong> getAllYuangong();

    boolean addYuangong(Yuangong yuangong);

    void deleteEmployeeById(Integer id);

    void updateEmployeeById(Yuangong yuangong);
}
