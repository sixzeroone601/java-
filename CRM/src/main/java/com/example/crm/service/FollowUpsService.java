package com.example.crm.service;

import com.example.crm.dto.FollowUpsDto;
import com.example.crm.vo.FollowUpsVo;

import java.util.List;

public interface FollowUpsService {
    List<FollowUpsVo> findAll();
    FollowUpsVo findById(Integer id);
    FollowUpsVo create(FollowUpsDto dto);
    FollowUpsVo update(Integer id, FollowUpsDto dto);
    void delete(Integer id);
    List<FollowUpsVo> findByCustomerId(Integer customerId);
    List<FollowUpsVo> findBySalesId(Integer salesId);
}
