package com.example.gymmanagesystem.service.impl;

import com.example.gymmanagesystem.mapper.QicaiMapper;
import com.example.gymmanagesystem.pojo.Qicai;
import com.example.gymmanagesystem.service.QicaiService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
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

    @Override
    public boolean addQicai(Qicai qicai) {
        return qicaiMapper.addQicai(qicai);
    }

    @Override
    public void deleteQicaiById(Integer id) {
        qicaiMapper.deleteQicaiById(id);
    }

    @Override
    public void updateQicaiById(Qicai qicai) {
        qicaiMapper.updateQicaiById(qicai);
    }
}
