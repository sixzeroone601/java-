package com.example.crm.service.impl;

import com.example.crm.dto.UsersDto;
import com.example.crm.entity.Users;
import com.example.crm.exception.BusinessException;
import com.example.crm.repository.UsersRepository;
import com.example.crm.service.UsersService;
import com.example.crm.vo.UsersVo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UsersServiceImpl implements UsersService {

    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<UsersVo> findAll() {
        return usersRepository.findAll().stream()
                .map(UsersVo::from)
                .collect(Collectors.toList());
    }

    @Override
    public UsersVo findById(Integer id) {
        Users user = usersRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在: id=" + id));
        return UsersVo.from(user);
    }

    @Override
    public UsersVo findByUsername(String username) {
        Users user = usersRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在: username=" + username));
        return UsersVo.from(user);
    }

    @Override
    public UsersVo create(UsersDto dto) {
        if (usersRepository.existsByUsername(dto.getUsername())) {
            throw new BusinessException("用户名已存在: " + dto.getUsername());
        }
        Users user = new Users();
        user.setUsername(dto.getUsername());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setRole(dto.getRole() != null ? dto.getRole() : "sales");
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        Users saved = usersRepository.save(user);
        return UsersVo.from(saved);
    }

    @Override
    public UsersVo update(Integer id, UsersDto dto) {
        Users user = usersRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在: id=" + id));
        if (!user.getUsername().equals(dto.getUsername()) && usersRepository.existsByUsername(dto.getUsername())) {
            throw new BusinessException("用户名已存在: " + dto.getUsername());
        }
        user.setUsername(dto.getUsername());
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        }
        user.setRealName(dto.getRealName());
        if (dto.getRole() != null) {
            user.setRole(dto.getRole());
        }
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }
        Users saved = usersRepository.save(user);
        return UsersVo.from(saved);
    }

    @Override
    public void delete(Integer id) {
        if (!usersRepository.existsById(id)) {
            throw new BusinessException("用户不存在: id=" + id);
        }
        usersRepository.deleteById(id);
    }

    @Override
    public List<UsersVo> findByRole(String role) {
        return usersRepository.findByRole(role).stream()
                .map(UsersVo::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<UsersVo> findByStatus(Integer status) {
        return usersRepository.findByStatus(status).stream()
                .map(UsersVo::from)
                .collect(Collectors.toList());
    }
}