package com.example.crm.service.impl;

import com.example.crm.dto.CustomersDto;
import com.example.crm.dto.CustomersQuery;
import com.example.crm.entity.Customers;
import com.example.crm.exception.BusinessException;
import com.example.crm.repository.CustomersRepository;
import com.example.crm.service.CustomersService;
import com.example.crm.vo.CustomersVo;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomersServiceImpl implements CustomersService {

    private final CustomersRepository customersRepository;

    @Override
    public List<CustomersVo> findAll() {
        return customersRepository.findAll().stream()
                .map(CustomersVo::from)
                .collect(Collectors.toList());
    }

    @Override
    public CustomersVo findById(Integer id) {
        Customers customer = customersRepository.findById(id)
                .orElseThrow(() -> new BusinessException("客户不存在: id=" + id));
        return CustomersVo.from(customer);
    }

    @Override
    public CustomersVo create(CustomersDto dto) {
        Customers customer = new Customers();
        customer.setName(dto.getName());
        customer.setIndustry(dto.getIndustry());
        customer.setSource(dto.getSource());
        customer.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        customer.setOwnerId(dto.getOwnerId());
        customer.setAddress(dto.getAddress());
        Customers saved = customersRepository.save(customer);
        return CustomersVo.from(saved);
    }

    @Override
    public CustomersVo update(Integer id, CustomersDto dto) {
        Customers customer = customersRepository.findById(id)
                .orElseThrow(() -> new BusinessException("客户不存在: id=" + id));
        customer.setName(dto.getName());
        customer.setIndustry(dto.getIndustry());
        customer.setSource(dto.getSource());
        if (dto.getStatus() != null) {
            customer.setStatus(dto.getStatus());
        }
        customer.setOwnerId(dto.getOwnerId());
        customer.setAddress(dto.getAddress());
        Customers saved = customersRepository.save(customer);
        return CustomersVo.from(saved);
    }

    @Override
    public void delete(Integer id) {
        if (!customersRepository.existsById(id)) {
            throw new BusinessException("客户不存在: id=" + id);
        }
        customersRepository.deleteById(id);
    }

    @Override
    public List<CustomersVo> findByOwnerId(Integer ownerId) {
        return customersRepository.findByOwnerId(ownerId).stream()
                .map(CustomersVo::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<CustomersVo> findByStatus(Integer status) {
        return customersRepository.findByStatus(status).stream()
                .map(CustomersVo::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<CustomersVo> findByName(String name) {
        return customersRepository.findByNameContaining(name).stream()
                .map(CustomersVo::from)
                .collect(Collectors.toList());
    }

    @Override
    public Page<CustomersVo> search(CustomersQuery query, Pageable pageable) {
        Specification<Customers> spec = (root, cq, cb) -> {
            List<Predicate> preds = new ArrayList<>();
            if (query.getName() != null && !query.getName().isBlank()) {
                preds.add(cb.like(root.get("name"), "%" + query.getName() + "%"));
            }
            if (query.getOwnerId() != null) {
                preds.add(cb.equal(root.get("ownerId"), query.getOwnerId()));
            }
            if (query.getStatus() != null) {
                preds.add(cb.equal(root.get("status"), query.getStatus()));
            }
            return cb.and(preds.toArray(new Predicate[0]));
        };
        return customersRepository.findAll(spec, pageable).map(CustomersVo::from);
    }
}
