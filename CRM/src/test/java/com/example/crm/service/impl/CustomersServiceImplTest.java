package com.example.crm.service.impl;

import com.example.crm.dto.CustomersDto;
import com.example.crm.entity.Customers;
import com.example.crm.exception.BusinessException;
import com.example.crm.repository.CustomersRepository;
import com.example.crm.vo.CustomersVo;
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
 * 单元测试：隔离 CustomersRepository，验证 CustomersServiceImpl 的核心业务逻辑。
 * 覆盖：列表映射、按 ID 查询（含不存在抛异常）、新增（默认状态）、更新（仅非空覆盖）、
 * 删除（不存在抛异常）、按负责人 / 状态 / 名称查询。
 */
@ExtendWith(MockitoExtension.class)
class CustomersServiceImplTest {

    @Mock
    private CustomersRepository customersRepository;

    @InjectMocks
    private CustomersServiceImpl service;

    @Test
    void findAll_mapsAllEntitiesToVos() {
        Customers c1 = customer(1, "华为");
        Customers c2 = customer(2, "阿里");
        when(customersRepository.findAll()).thenReturn(List.of(c1, c2));

        List<CustomersVo> result = service.findAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(CustomersVo::getName).containsExactly("华为", "阿里");
        verify(customersRepository).findAll();
    }

    @Test
    void findById_whenExists_returnsMappedVo() {
        Customers c = customer(1, "华为");
        when(customersRepository.findById(1)).thenReturn(Optional.of(c));

        CustomersVo vo = service.findById(1);

        assertThat(vo.getId()).isEqualTo(1);
        assertThat(vo.getName()).isEqualTo("华为");
    }

    @Test
    void findById_whenNotExists_throwsBusinessException() {
        when(customersRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("客户不存在");
    }

    @Test
    void create_whenStatusNull_defaultsToActive() {
        CustomersDto dto = new CustomersDto();
        dto.setName("腾讯");
        dto.setStatus(null);
        when(customersRepository.save(any(Customers.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(dto);

        ArgumentCaptor<Customers> captor = ArgumentCaptor.forClass(Customers.class);
        verify(customersRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(1);
        assertThat(captor.getValue().getName()).isEqualTo("腾讯");
    }

    @Test
    void create_whenStatusProvided_keepsProvidedStatus() {
        CustomersDto dto = new CustomersDto();
        dto.setName("腾讯");
        dto.setStatus(3);
        when(customersRepository.save(any(Customers.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(dto);

        ArgumentCaptor<Customers> captor = ArgumentCaptor.forClass(Customers.class);
        verify(customersRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(3);
    }

    @Test
    void update_whenExists_overridesOnlyNonNullFields() {
        Customers existing = customer(1, "华为");
        existing.setStatus(1);
        when(customersRepository.findById(1)).thenReturn(Optional.of(existing));
        when(customersRepository.save(any(Customers.class))).thenAnswer(inv -> inv.getArgument(0));

        CustomersDto dto = new CustomersDto();
        dto.setName("华为更新");
        dto.setStatus(null); // 状态应保留原值

        service.update(1, dto);

        ArgumentCaptor<Customers> captor = ArgumentCaptor.forClass(Customers.class);
        verify(customersRepository).save(captor.capture());
        Customers saved = captor.getValue();
        assertThat(saved.getName()).isEqualTo("华为更新");
        assertThat(saved.getStatus()).isEqualTo(1); // 保留
    }

    @Test
    void update_whenStatusProvided_overridesStatus() {
        Customers existing = customer(1, "华为");
        existing.setStatus(1);
        when(customersRepository.findById(1)).thenReturn(Optional.of(existing));
        when(customersRepository.save(any(Customers.class))).thenAnswer(inv -> inv.getArgument(0));

        CustomersDto dto = new CustomersDto();
        dto.setName("华为");
        dto.setStatus(4);

        service.update(1, dto);

        ArgumentCaptor<Customers> captor = ArgumentCaptor.forClass(Customers.class);
        verify(customersRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(4);
    }

    @Test
    void update_whenNotExists_throwsBusinessException() {
        when(customersRepository.findById(99)).thenReturn(Optional.empty());
        CustomersDto dto = new CustomersDto();
        dto.setName("X");

        assertThatThrownBy(() -> service.update(99, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("客户不存在");
        verify(customersRepository, never()).save(any());
    }

    @Test
    void delete_whenExists_deletes() {
        when(customersRepository.existsById(1)).thenReturn(true);

        service.delete(1);

        verify(customersRepository).deleteById(1);
    }

    @Test
    void delete_whenNotExists_throwsBusinessException() {
        when(customersRepository.existsById(99)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(99))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("客户不存在");
        verify(customersRepository, never()).deleteById(any());
    }

    @Test
    void findByOwnerId_delegatesAndMaps() {
        Customers c = customer(7, "客户A");
        c.setOwnerId(7);
        when(customersRepository.findByOwnerId(7)).thenReturn(List.of(c));

        List<CustomersVo> result = service.findByOwnerId(7);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getOwnerId()).isEqualTo(7);
        verify(customersRepository).findByOwnerId(7);
    }

    @Test
    void findByStatus_delegatesAndMaps() {
        Customers c = customer(1, "客户B");
        when(customersRepository.findByStatus(2)).thenReturn(List.of(c));

        List<CustomersVo> result = service.findByStatus(2);

        assertThat(result).hasSize(1);
        verify(customersRepository).findByStatus(2);
    }

    @Test
    void findByName_delegatesAndMaps() {
        Customers c = customer(1, "华为技术");
        when(customersRepository.findByNameContaining("华为")).thenReturn(List.of(c));

        List<CustomersVo> result = service.findByName("华为");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("华为技术");
        verify(customersRepository).findByNameContaining("华为");
    }

    private Customers customer(Integer id, String name) {
        Customers c = new Customers();
        c.setId(id);
        c.setName(name);
        c.setStatus(1);
        return c;
    }
}
