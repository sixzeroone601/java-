package com.example.crm.service;

import com.example.crm.dto.ContactsDto;
import com.example.crm.vo.ContactsVo;

import java.util.List;

public interface ContactsService {
    List<ContactsVo> findAll();
    ContactsVo findById(Integer id);
    ContactsVo create(ContactsDto dto);
    ContactsVo update(Integer id, ContactsDto dto);
    void delete(Integer id);
    List<ContactsVo> findByCustomerId(Integer customerId);
}
