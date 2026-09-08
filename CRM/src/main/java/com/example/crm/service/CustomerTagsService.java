package com.example.crm.service;

import com.example.crm.dto.CustomerTagsDto;
import com.example.crm.vo.CustomerTagsVo;

import java.util.List;

public interface CustomerTagsService {
    List<CustomerTagsVo> findAll();
    CustomerTagsVo findById(Integer id);
    CustomerTagsVo create(CustomerTagsDto dto);
    void delete(Integer id);
    List<CustomerTagsVo> findByCustomerId(Integer customerId);
    void deleteByCustomerId(Integer customerId);
}
