package com.example.gymmanagesystem.service;

import com.example.gymmanagesystem.pojo.Qicai;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface QicaiService {
    Integer getQicaiCount();

    List<Qicai> getAllQicai();

    boolean addQicai(Qicai qicai);

    void deleteQicaiById(Integer id);

    void updateQicaiById(Qicai qicai);
}
