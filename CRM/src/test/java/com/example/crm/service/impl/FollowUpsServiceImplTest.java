package com.example.crm.service.impl;

import com.example.crm.dto.FollowUpsDto;
import com.example.crm.entity.FollowUps;
import com.example.crm.exception.BusinessException;
import com.example.crm.repository.FollowUpsRepository;
import com.example.crm.vo.FollowUpsVo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 单元测试：隔离 FollowUpsRepository，验证 FollowUpsServiceImpl 的核心业务逻辑。
 * 覆盖：新增 / 更新映射、按 ID 查询 / 删除（不存在抛异常）、
 * 按客户查询（使用按创建时间倒序的查询方法）、按跟进人查询。
 */
@ExtendWith(MockitoExtension.class)
class FollowUpsServiceImplTest {

    @Mock
    private FollowUpsRepository followUpsRepository;

    @InjectMocks
    private FollowUpsServiceImpl service;

    @Test
    void create_mapsAndSaves() {
        FollowUpsDto dto = new FollowUpsDto();
        dto.setCustomerId(1);
        dto.setContactId(2);
        dto.setSalesId(3);
        dto.setContent("初次沟通");
        dto.setNextFollowDate(LocalDate.now().plusDays(7));
        when(followUpsRepository.save(any(FollowUps.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(dto);

        ArgumentCaptor<FollowUps> captor = ArgumentCaptor.forClass(FollowUps.class);
        verify(followUpsRepository).save(captor.capture());
        assertThat(captor.getValue().getCustomerId()).isEqualTo(1);
        assertThat(captor.getValue().getSalesId()).isEqualTo(3);
        assertThat(captor.getValue().getContent()).isEqualTo("初次沟通");
    }

    @Test
    void update_mapsAndSaves() {
        FollowUps existing = followUp(1);
        when(followUpsRepository.findById(1)).thenReturn(Optional.of(existing));
        when(followUpsRepository.save(any(FollowUps.class))).thenAnswer(inv -> inv.getArgument(0));

        FollowUpsDto dto = new FollowUpsDto();
        dto.setCustomerId(1);
        dto.setContactId(5);
        dto.setSalesId(3);
        dto.setContent("二次沟通");
        dto.setNextFollowDate(LocalDate.now().plusDays(3));

        service.update(1, dto);

        ArgumentCaptor<FollowUps> captor = ArgumentCaptor.forClass(FollowUps.class);
        verify(followUpsRepository).save(captor.capture());
        assertThat(captor.getValue().getContactId()).isEqualTo(5);
        assertThat(captor.getValue().getContent()).isEqualTo("二次沟通");
    }

    @Test
    void findById_whenNotExists_throws() {
        when(followUpsRepository.findById(99)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(99))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("跟进记录不存在");
    }

    @Test
    void update_whenNotExists_throws() {
        when(followUpsRepository.findById(99)).thenReturn(Optional.empty());
        FollowUpsDto dto = new FollowUpsDto();
        assertThatThrownBy(() -> service.update(99, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("跟进记录不存在");
    }

    @Test
    void delete_whenNotExists_throws() {
        when(followUpsRepository.existsById(99)).thenReturn(false);
        assertThatThrownBy(() -> service.delete(99))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("跟进记录不存在");
        verify(followUpsRepository, never()).deleteById(any());
    }

    @Test
    void findByCustomerId_usesCreatedAtDescQuery() {
        FollowUps f = followUp(1);
        when(followUpsRepository.findByCustomerIdOrderByCreatedAtDesc(1)).thenReturn(List.of(f));

        List<FollowUpsVo> result = service.findByCustomerId(1);

        assertThat(result).hasSize(1);
        verify(followUpsRepository).findByCustomerIdOrderByCreatedAtDesc(1);
    }

    @Test
    void findBySalesId_delegatesAndMaps() {
        FollowUps f = followUp(1);
        when(followUpsRepository.findBySalesId(3)).thenReturn(List.of(f));

        List<FollowUpsVo> result = service.findBySalesId(3);

        assertThat(result).hasSize(1);
        verify(followUpsRepository).findBySalesId(3);
    }

    private FollowUps followUp(Integer id) {
        FollowUps f = new FollowUps();
        f.setId(id);
        f.setCustomerId(1);
        f.setSalesId(3);
        return f;
    }
}
