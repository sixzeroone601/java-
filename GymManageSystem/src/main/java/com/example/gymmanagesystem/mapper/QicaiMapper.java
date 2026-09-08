package com.example.gymmanagesystem.mapper;

import com.example.gymmanagesystem.pojo.Qicai;

import java.util.List;

public interface QicaiMapper {

    Integer getQicaiCount();

    List<Qicai> getAllQicai();

    boolean addQicai(Qicai qicai);

    void deleteQicaiById(Integer id);

    void updateQicaiById(Qicai qicai);

    
}
