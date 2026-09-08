package com.example.crm.service.impl;

import com.example.crm.dto.FollowUpsDto;
import com.example.crm.entity.FollowUps;
import com.example.crm.exception.BusinessException;
import com.example.crm.repository.FollowUpsRepository;
import com.example.crm.service.FollowUpsService;
import com.example.crm.vo.FollowUpsVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FollowUpsServiceImpl implements FollowUpsService {

    private final FollowUpsRepository followUpsRepository;

    @Override
    public List<FollowUpsVo> findAll() {
        return followUpsRepository.findAll().stream()
                .map(FollowUpsVo::from)
                .collect(Collectors.toList());
    }

    @Override
    public FollowUpsVo findById(Integer id) {
        FollowUps followUp = followUpsRepository.findById(id)
                .orElseThrow(() -> new BusinessException("跟进记录不存在: id=" + id));
        return FollowUpsVo.from(followUp);
    }

    @Override
    public FollowUpsVo create(FollowUpsDto dto) {
        FollowUps followUp = new FollowUps();
        followUp.setCustomerId(dto.getCustomerId());
        followUp.setContactId(dto.getContactId());
        followUp.setSalesId(dto.getSalesId());
        followUp.setContent(dto.getContent());
        followUp.setNextFollowDate(dto.getNextFollowDate());
        FollowUps saved = followUpsRepository.save(followUp);
        return FollowUpsVo.from(saved);
    }

    @Override
    public FollowUpsVo update(Integer id, FollowUpsDto dto) {
        FollowUps followUp = followUpsRepository.findById(id)
                .orElseThrow(() -> new BusinessException("跟进记录不存在: id=" + id));
        followUp.setCustomerId(dto.getCustomerId());
        followUp.setContactId(dto.getContactId());
        followUp.setSalesId(dto.getSalesId());
        followUp.setContent(dto.getContent());
        followUp.setNextFollowDate(dto.getNextFollowDate());
        FollowUps saved = followUpsRepository.save(followUp);
        return FollowUpsVo.from(saved);
    }

    @Override
    public void delete(Integer id) {
        if (!followUpsRepository.existsById(id)) {
            throw new BusinessException("跟进记录不存在: id=" + id);
        }
        followUpsRepository.deleteById(id);
    }

    @Override
    public List<FollowUpsVo> findByCustomerId(Integer customerId) {
        return followUpsRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(FollowUpsVo::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<FollowUpsVo> findBySalesId(Integer salesId) {
        return followUpsRepository.findBySalesId(salesId).stream()
                .map(FollowUpsVo::from)
                .collect(Collectors.toList());
    }
}
