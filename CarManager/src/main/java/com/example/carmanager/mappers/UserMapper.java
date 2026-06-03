package com.example.carmanager.mappers;

import com.example.carmanager.pojo.dto.UserLoginParam;
import com.example.carmanager.pojo.entity.User;
import com.example.carmanager.pojo.vo.UserVo;

public interface UserMapper {

    int selectByUsername(String username);

    void insertUser(User user);

    UserVo selectByUserInfo(UserLoginParam userLoginParam);
}
