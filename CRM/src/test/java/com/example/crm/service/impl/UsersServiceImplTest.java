package com.example.crm.service.impl;

import com.example.crm.dto.UsersDto;
import com.example.crm.entity.Users;
import com.example.crm.exception.BusinessException;
import com.example.crm.repository.UsersRepository;
import com.example.crm.vo.UsersVo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 单元测试：隔离 UsersRepository 与 PasswordEncoder，验证 UsersServiceImpl 的核心业务逻辑。
 * 覆盖：用户名重复校验、密码加密、默认角色 / 状态、更新时仅非空字段覆盖、
 * 仅当提供密码时才重新加密、以及各类"不存在"异常分支。
 */
@ExtendWith(MockitoExtension.class)
class UsersServiceImplTest {

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsersServiceImpl service;

    @Test
    void create_whenUsernameExists_throwsBusinessException() {
        UsersDto dto = new UsersDto();
        dto.setUsername("admin");
        dto.setPassword("123456");
        when(usersRepository.existsByUsername("admin")).thenReturn(true);

        assertThatThrownBy(() -> service.create(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("用户名已存在");
        verify(usersRepository, never()).save(any());
    }

    @Test
    void create_passwordEncodedAndDefaultsApplied() {
        UsersDto dto = new UsersDto();
        dto.setUsername("newuser");
        dto.setPassword("secret");
        dto.setRealName("新人");
        dto.setRole(null);
        dto.setStatus(null);
        when(usersRepository.existsByUsername("newuser")).thenReturn(false);
        when(passwordEncoder.encode("secret")).thenReturn("ENC_HASH");
        when(usersRepository.save(any(Users.class))).thenAnswer(inv -> inv.getArgument(0));

        UsersVo vo = service.create(dto);

        ArgumentCaptor<Users> captor = ArgumentCaptor.forClass(Users.class);
        verify(usersRepository).save(captor.capture());
        Users saved = captor.getValue();
        assertThat(saved.getPasswordHash()).isEqualTo("ENC_HASH");
        assertThat(saved.getRole()).isEqualTo("sales"); // 默认角色
        assertThat(saved.getStatus()).isEqualTo(1);     // 默认状态
        assertThat(vo.getUsername()).isEqualTo("newuser");
        verify(passwordEncoder).encode("secret");
    }

    @Test
    void create_withProvidedRoleAndStatus_keepsThem() {
        UsersDto dto = new UsersDto();
        dto.setUsername("mgr");
        dto.setPassword("pw");
        dto.setRole("admin");
        dto.setStatus(2);
        when(usersRepository.existsByUsername("mgr")).thenReturn(false);
        when(passwordEncoder.encode("pw")).thenReturn("H");
        when(usersRepository.save(any(Users.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(dto);

        ArgumentCaptor<Users> captor = ArgumentCaptor.forClass(Users.class);
        verify(usersRepository).save(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo("admin");
        assertThat(captor.getValue().getStatus()).isEqualTo(2);
    }

    @Test
    void update_whenUsernameChangedToExisting_throws() {
        Users existing = user(1, "alice");
        when(usersRepository.findById(1)).thenReturn(Optional.of(existing));
        when(usersRepository.existsByUsername("bob")).thenReturn(true);

        UsersDto dto = new UsersDto();
        dto.setUsername("bob");

        assertThatThrownBy(() -> service.update(1, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("用户名已存在");
        verify(usersRepository, never()).save(any());
    }

    @Test
    void update_sameUsernameNoDuplicateCheck_passwordNull_keepsOldHash() {
        Users existing = user(1, "alice");
        existing.setPasswordHash("OLD_HASH");
        existing.setRole("sales");
        existing.setStatus(1);
        when(usersRepository.findById(1)).thenReturn(Optional.of(existing));
        when(usersRepository.save(any(Users.class))).thenAnswer(inv -> inv.getArgument(0));

        UsersDto dto = new UsersDto();
        dto.setUsername("alice"); // 未改
        dto.setPassword(null);    // 未改密码
        dto.setRole(null);
        dto.setStatus(null);

        service.update(1, dto);

        ArgumentCaptor<Users> captor = ArgumentCaptor.forClass(Users.class);
        verify(usersRepository).save(captor.capture());
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("OLD_HASH"); // 保持不变
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void update_passwordProvided_reEncodesAndUpdatesFields() {
        Users existing = user(1, "alice");
        existing.setPasswordHash("OLD_HASH");
        existing.setRole("sales");
        existing.setStatus(1);
        when(usersRepository.findById(1)).thenReturn(Optional.of(existing));
        when(passwordEncoder.encode("newpw")).thenReturn("NEW_HASH");
        when(usersRepository.save(any(Users.class))).thenAnswer(inv -> inv.getArgument(0));

        UsersDto dto = new UsersDto();
        dto.setUsername("alice");
        dto.setPassword("newpw");
        dto.setRole("admin");
        dto.setStatus(2);

        service.update(1, dto);

        ArgumentCaptor<Users> captor = ArgumentCaptor.forClass(Users.class);
        verify(usersRepository).save(captor.capture());
        Users saved = captor.getValue();
        assertThat(saved.getPasswordHash()).isEqualTo("NEW_HASH");
        assertThat(saved.getRole()).isEqualTo("admin");
        assertThat(saved.getStatus()).isEqualTo(2);
        verify(passwordEncoder).encode("newpw");
    }

    @Test
    void update_whenNotExists_throws() {
        when(usersRepository.findById(99)).thenReturn(Optional.empty());
        UsersDto dto = new UsersDto();
        dto.setUsername("x");

        assertThatThrownBy(() -> service.update(99, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("用户不存在");
    }

    @Test
    void findById_whenNotExists_throws() {
        when(usersRepository.findById(5)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(5))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("用户不存在");
    }

    @Test
    void findByUsername_whenNotExists_throws() {
        when(usersRepository.findByUsername("ghost")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findByUsername("ghost"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("用户不存在");
    }

    @Test
    void delete_whenNotExists_throws() {
        when(usersRepository.existsById(9)).thenReturn(false);
        assertThatThrownBy(() -> service.delete(9))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("用户不存在");
        verify(usersRepository, never()).deleteById(any());
    }

    @Test
    void delete_whenExists_deletes() {
        when(usersRepository.existsById(1)).thenReturn(true);
        service.delete(1);
        verify(usersRepository).deleteById(1);
    }

    @Test
    void findAll_findByRole_findByStatus_mapCorrectly() {
        Users u = user(1, "alice");
        when(usersRepository.findAll()).thenReturn(List.of(u));
        when(usersRepository.findByRole("sales")).thenReturn(List.of(u));
        when(usersRepository.findByStatus(1)).thenReturn(List.of(u));

        assertThat(service.findAll()).hasSize(1);
        assertThat(service.findByRole("sales")).hasSize(1);
        assertThat(service.findByStatus(1)).hasSize(1);
    }

    private Users user(Integer id, String username) {
        Users u = new Users();
        u.setId(id);
        u.setUsername(username);
        u.setStatus(1);
        return u;
    }
}
