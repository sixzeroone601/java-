package com.example.crm.service.impl;

import com.example.crm.dto.CustomerTagsDto;
import com.example.crm.entity.CustomerTags;
import com.example.crm.exception.BusinessException;
import com.example.crm.repository.CustomerTagsRepository;
import com.example.crm.service.CustomerTagsService;
import com.example.crm.vo.CustomerTagsVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerTagsServiceImpl implements CustomerTagsService {

    private final CustomerTagsRepository customerTagsRepository;

    @Override
    public List<CustomerTagsVo> findAll() {
        return customerTagsRepository.findAll().stream()
                .map(CustomerTagsVo::from)
                .collect(Collectors.toList());
    }

    @Override
    public CustomerTagsVo findById(Integer id) {
        CustomerTags tag = customerTagsRepository.findById(id)
                .orElseThrow(() -> new BusinessException("标签不存在: id=" + id));
        return CustomerTagsVo.from(tag);
    }

    @Override
    public CustomerTagsVo create(CustomerTagsDto dto) {
        CustomerTags tag = new CustomerTags();
        tag.setCustomerId(dto.getCustomerId());
        tag.setTagName(dto.getTagName());
        CustomerTags saved = customerTagsRepository.save(tag);
        return CustomerTagsVo.from(saved);
    }

    @Override
    public void delete(Integer id) {
        if (!customerTagsRepository.existsById(id)) {
            throw new BusinessException("标签不存在: id=" + id);
        }
        customerTagsRepository.deleteById(id);
    }

    @Override
    public List<CustomerTagsVo> findByCustomerId(Integer customerId) {
        return customerTagsRepository.findByCustomerId(customerId).stream()
                .map(CustomerTagsVo::from)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteByCustomerId(Integer customerId) {
        customerTagsRepository.deleteByCustomerId(customerId);
    }
}
