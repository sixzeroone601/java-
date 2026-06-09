package com.example.learnspringboot;

import com.baomidou.mybatisplus.test.autoconfigure.MybatisPlusTest;
import com.example.learnspringboot.entity.User;
import com.example.learnspringboot.mapper.UserMapper;
import org.apache.ibatis.javassist.tools.reflect.Sample;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

import static org.assertj.core.api.Assertions.assertThat;

@MybatisPlusTest
// 🔥 核心关键：不使用内置内存库，使用你配置的真实 MySQL
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@MapperScan("com.example.learnspringboot.mapper")
class MybatisPlusSampleTest {
    /*
    五、最终超级大白话总结（你一定能记住）
    @MybatisPlusTest：只测数据库，轻量，快
    @SpringBootTest：启动整个项目，全能，慢
     */
    @Autowired
    private UserMapper userMapper;

    // 测试：插入用户
    @Test
    void testInsert() {
        // 1. 构建实体
        User user = new User();
        user.setName("张三");
        user.setAge(20);
        user.setEmail("zhangsan@test.com");

        // 2. 执行插入
        int rows = userMapper.insert(user);

        // 3. 断言：插入成功1条
        assertThat(rows).isEqualTo(1);
        // 断言：id自动生成
//        assertThat(user.getId()).isNotNull();
        // 断言：自动填充字段 createTime、updateTime 不为空
        assertThat(user.getCreateTime()).isNotNull();
//        assertThat(user.getUpdateTime()).isNotNull();
    }

    // 测试：根据ID查询
    @Test
    void testSelectById() {
        // 先插入
        User user = new User();
        user.setName("李四");
        user.setAge(22);
        user.setEmail("lisi@test.com");
        userMapper.insert(user);

        // 查询
        User dbUser = userMapper.selectById(user.getId());

        assertThat(dbUser).isNotNull();
        assertThat(dbUser.getName()).isEqualTo("李四");
    }
}