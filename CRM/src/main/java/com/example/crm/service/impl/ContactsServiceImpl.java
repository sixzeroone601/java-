package com.example.crm.service.impl;

import com.example.crm.dto.ContactsDto;
import com.example.crm.entity.Contacts;
import com.example.crm.exception.BusinessException;
import com.example.crm.repository.ContactsRepository;
import com.example.crm.service.ContactsService;
import com.example.crm.vo.ContactsVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContactsServiceImpl implements ContactsService {

    private final ContactsRepository contactsRepository;

    @Override
    public List<ContactsVo> findAll() {
        return contactsRepository.findAll().stream()
                .map(ContactsVo::from)
                .collect(Collectors.toList());
    }

    @Override
    public ContactsVo findById(Integer id) {
        Contacts contact = contactsRepository.findById(id)
                .orElseThrow(() -> new BusinessException("联系人不存在: id=" + id));
        return ContactsVo.from(contact);
    }

    @Override
    public ContactsVo create(ContactsDto dto) {
        Contacts contact = new Contacts();
        contact.setCustomerId(dto.getCustomerId());
        contact.setName(dto.getName());
        contact.setPhone(dto.getPhone());
        contact.setEmail(dto.getEmail());
        contact.setPosition(dto.getPosition());
        contact.setIsPrimary(dto.getIsPrimary() != null ? dto.getIsPrimary() : 0);
        Contacts saved = contactsRepository.save(contact);
        return ContactsVo.from(saved);
    }

    @Override
    public ContactsVo update(Integer id, ContactsDto dto) {
        Contacts contact = contactsRepository.findById(id)
                .orElseThrow(() -> new BusinessException("联系人不存在: id=" + id));
        contact.setCustomerId(dto.getCustomerId());
        contact.setName(dto.getName());
        contact.setPhone(dto.getPhone());
        contact.setEmail(dto.getEmail());
        contact.setPosition(dto.getPosition());
        if (dto.getIsPrimary() != null) {
            contact.setIsPrimary(dto.getIsPrimary());
        }
        Contacts saved = contactsRepository.save(contact);
        return ContactsVo.from(saved);
    }

    @Override
    public void delete(Integer id) {
        if (!contactsRepository.existsById(id)) {
            throw new BusinessException("联系人不存在: id=" + id);
        }
        contactsRepository.deleteById(id);
    }

    @Override
    public List<ContactsVo> findByCustomerId(Integer customerId) {
        return contactsRepository.findByCustomerId(customerId).stream()
                .map(ContactsVo::from)
                .collect(Collectors.toList());
    }
}
