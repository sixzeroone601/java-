package com.example.crm.service.impl;

import com.example.crm.dto.CustomerTagsDto;
import com.example.crm.entity.CustomerTags;
import com.example.crm.exception.BusinessException;
import com.example.crm.repository.CustomerTagsRepository;
import com.example.crm.vo.CustomerTagsVo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 单元测试：隔离 CustomerTagsRepository，验证 CustomerTagsServiceImpl 的核心业务逻辑。
 * 覆盖：新增映射、按 ID 查询 / 删除（不存在抛异常）、按客户查询、按客户批量删除。
 */
@ExtendWith(MockitoExtension.class)
class CustomerTagsServiceImplTest {

    @Mock
    private CustomerTagsRepository customerTagsRepository;

    @InjectMocks
    private CustomerTagsServiceImpl service;

    @Test
    void create_mapsAndSaves() {
        CustomerTagsDto dto = new CustomerTagsDto();
        dto.setCustomerId(1);
        dto.setTagName("VIP");
        when(customerTagsRepository.save(any(CustomerTags.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(dto);

        ArgumentCaptor<CustomerTags> captor = ArgumentCaptor.forClass(CustomerTags.class);
        verify(customerTagsRepository).save(captor.capture());
        assertThat(captor.getValue().getCustomerId()).isEqualTo(1);
        assertThat(captor.getValue().getTagName()).isEqualTo("VIP");
    }

    @Test
    void findById_whenNotExists_throws() {
        when(customerTagsRepository.findById(99)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(99))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("标签不存在");
    }

    @Test
    void delete_whenNotExists_throws() {
        when(customerTagsRepository.existsById(99)).thenReturn(false);
        assertThatThrownBy(() -> service.delete(99))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("标签不存在");
        verify(customerTagsRepository, never()).deleteById(any());
    }

    @Test
    void delete_whenExists_deletes() {
        when(customerTagsRepository.existsById(1)).thenReturn(true);
        service.delete(1);
        verify(customerTagsRepository).deleteById(1);
    }

    @Test
    void findByCustomerId_delegatesAndMaps() {
        CustomerTags t = tag(1, "VIP");
        when(customerTagsRepository.findByCustomerId(1)).thenReturn(List.of(t));

        List<CustomerTagsVo> result = service.findByCustomerId(1);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTagName()).isEqualTo("VIP");
        verify(customerTagsRepository).findByCustomerId(1);
    }

    @Test
    void deleteByCustomerId_delegates() {
        service.deleteByCustomerId(1);
        verify(customerTagsRepository).deleteByCustomerId(1);
    }

    private CustomerTags tag(Integer id, String name) {
        CustomerTags t = new CustomerTags();
        t.setId(id);
        t.setCustomerId(1);
        t.setTagName(name);
        return t;
    }
}
