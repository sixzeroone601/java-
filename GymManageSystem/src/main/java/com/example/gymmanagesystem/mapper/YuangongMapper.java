package com.example.gymmanagesystem.mapper;

import com.example.gymmanagesystem.pojo.Yuangong;

import java.util.List;

public interface YuangongMapper {
    Integer getYuangongCount();

    List<Yuangong> getAllYuangong();

    boolean addYuangong(Yuangong yuangong);

    void deleteEmployeeById(Integer id);

    void updateEmployeeById(Yuangong yuangong);
}
