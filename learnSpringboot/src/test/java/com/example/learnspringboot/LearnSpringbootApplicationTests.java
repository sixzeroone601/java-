package com.example.learnspringboot;

import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.example.learnspringboot.entity.User;
import com.example.learnspringboot.mapper.UserMapper;
import com.example.learnspringboot.service.UserService;
import com.example.learnspringboot.util.RedisUtil;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.List;

@SpringBootTest
class LearnSpringbootApplicationTests {
    @Resource
    private UserMapper userMapper;
    @Autowired
    private UserService userService;
    @Resource
    private RedisUtil redisUtil;

    //测试查询所有数据
    @Test
    void contextLoads() {
        System.out.println(("----- selectAll method test ------"));
        List<User> userList = userMapper.selectList(null);
        Assert.isTrue(5 == userList.size(), "");
        userList.forEach(System.out::println);
    }

    //测试查询所有数据
    @Test
    void lookAll() {
        List<User> userList = userService.list();
        userList.forEach(System.out::println);
    }

    //测试把所有查到的数据存入redis
    @Test
    void lookAllAndSave() {
        List<User> userList = userService.list();
        redisUtil.set("userList", userList);
    }

}
