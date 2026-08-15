package com.example.crm.service.impl;

import com.example.crm.dto.ContactsDto;
import com.example.crm.entity.Contacts;
import com.example.crm.exception.BusinessException;
import com.example.crm.repository.ContactsRepository;
import com.example.crm.vo.ContactsVo;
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
 * 单元测试：隔离 ContactsRepository，验证 ContactsServiceImpl 的核心业务逻辑。
 * 覆盖：新增（默认 isPrimary=0）、更新（仅非空覆盖）、按 ID 查询 / 删除（不存在抛异常）、按客户查询。
 */
@ExtendWith(MockitoExtension.class)
class ContactsServiceImplTest {

    @Mock
    private ContactsRepository contactsRepository;

    @InjectMocks
    private ContactsServiceImpl service;

    @Test
    void create_whenIsPrimaryNull_defaultsToZero() {
        ContactsDto dto = new ContactsDto();
        dto.setCustomerId(1);
        dto.setName("李明");
        dto.setIsPrimary(null);
        when(contactsRepository.save(any(Contacts.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(dto);

        ArgumentCaptor<Contacts> captor = ArgumentCaptor.forClass(Contacts.class);
        verify(contactsRepository).save(captor.capture());
        assertThat(captor.getValue().getIsPrimary()).isEqualTo(0);
    }

    @Test
    void create_whenIsPrimaryProvided_keepsIt() {
        ContactsDto dto = new ContactsDto();
        dto.setCustomerId(1);
        dto.setName("李明");
        dto.setIsPrimary(1);
        when(contactsRepository.save(any(Contacts.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(dto);

        ArgumentCaptor<Contacts> captor = ArgumentCaptor.forClass(Contacts.class);
        verify(contactsRepository).save(captor.capture());
        assertThat(captor.getValue().getIsPrimary()).isEqualTo(1);
    }

    @Test
    void update_whenIsPrimaryNull_keepsExisting() {
        Contacts existing = contact(1, 0);
        when(contactsRepository.findById(1)).thenReturn(Optional.of(existing));
        when(contactsRepository.save(any(Contacts.class))).thenAnswer(inv -> inv.getArgument(0));

        ContactsDto dto = new ContactsDto();
        dto.setCustomerId(1);
        dto.setName("王五");
        dto.setIsPrimary(null);

        service.update(1, dto);

        ArgumentCaptor<Contacts> captor = ArgumentCaptor.forClass(Contacts.class);
        verify(contactsRepository).save(captor.capture());
        assertThat(captor.getValue().getIsPrimary()).isEqualTo(0); // 保留
    }

    @Test
    void update_whenIsPrimaryProvided_overrides() {
        Contacts existing = contact(1, 0);
        when(contactsRepository.findById(1)).thenReturn(Optional.of(existing));
        when(contactsRepository.save(any(Contacts.class))).thenAnswer(inv -> inv.getArgument(0));

        ContactsDto dto = new ContactsDto();
        dto.setCustomerId(1);
        dto.setName("王五");
        dto.setIsPrimary(1);

        service.update(1, dto);

        ArgumentCaptor<Contacts> captor = ArgumentCaptor.forClass(Contacts.class);
        verify(contactsRepository).save(captor.capture());
        assertThat(captor.getValue().getIsPrimary()).isEqualTo(1);
    }

    @Test
    void findById_whenNotExists_throws() {
        when(contactsRepository.findById(99)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(99))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("联系人不存在");
    }

    @Test
    void update_whenNotExists_throws() {
        when(contactsRepository.findById(99)).thenReturn(Optional.empty());
        ContactsDto dto = new ContactsDto();
        dto.setCustomerId(1);
        assertThatThrownBy(() -> service.update(99, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("联系人不存在");
    }

    @Test
    void delete_whenNotExists_throws() {
        when(contactsRepository.existsById(99)).thenReturn(false);
        assertThatThrownBy(() -> service.delete(99))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("联系人不存在");
        verify(contactsRepository, never()).deleteById(any());
    }

    @Test
    void findByCustomerId_delegatesAndMaps() {
        Contacts c = contact(1, 1);
        when(contactsRepository.findByCustomerId(1)).thenReturn(List.of(c));

        List<ContactsVo> result = service.findByCustomerId(1);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCustomerId()).isEqualTo(1);
        verify(contactsRepository).findByCustomerId(1);
    }

    private Contacts contact(Integer id, Integer isPrimary) {
        Contacts c = new Contacts();
        c.setId(id);
        c.setCustomerId(1);
        c.setName("联系人");
        c.setIsPrimary(isPrimary);
        return c;
    }
}
