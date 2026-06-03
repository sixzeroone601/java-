package com.example.nvidiacrm.service;

import com.example.nvidiacrm.dao.User;
import com.example.nvidiacrm.dao.UserRepository;
import com.example.nvidiacrm.dto.UserDto;
import com.example.nvidiacrm.vo.UserVo;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public UserVo getUserById(long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("未找到该用户！"));
        UserVo userVo = new UserVo();
        BeanUtils.copyProperties(user, userVo);
        return userVo;
    }


    public User createUser(UserDto userDto) {
        //判断该用户是否已存在
        User user = new User();
        boolean exist = userRepository.existsByUserName(userDto.getUserName());
        if (exist) {
            throw new RuntimeException("该用户已存在！");
        }
        BeanUtils.copyProperties(userDto, user);
        user.setCreateTime(new Date());
        return userRepository.save(user);
    }

    public void deleteUser(long id) {
        userRepository.findById(id).orElseThrow(() -> new RuntimeException("该用户不存在！"));
        userRepository.deleteById(id);
    }

    public User updateUser(long id, UserDto userDto) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("该用户不存在！"));
        BeanUtils.copyProperties(userDto, user);
        return userRepository.save(user);
    }

    public List<UserVo> getAllUsers() {
        List<User> users = userRepository.findAll();
        List<UserVo> userVos = new ArrayList<>();
        for (User user : users) {
            UserVo userVo = new UserVo();
            BeanUtils.copyProperties(user, userVo);
            userVos.add(userVo);
        }
        return userVos;
    }

    public User registerUser( UserDto userDto) {
        //判断该用户是否已存在
        boolean exist = userRepository.existsByUserName(userDto.getUserName());
        if (exist) {
            throw new RuntimeException("该用户已存在！");
        }
        User user = new User();
        BeanUtils.copyProperties(userDto, user);
        user.setCreateTime(new Date());
        return userRepository.save(user);
    }

    public User login(UserDto userDto) {

        return null;
    }
}