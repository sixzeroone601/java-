//package com.example.gymmanagesystem.huiyuan;
//
//import com.example.gymmanagesystem.mapper.HuiyuanMapper;
//import com.example.gymmanagesystem.pojo.Huiyuan;
//import com.example.gymmanagesystem.service.impl.HuiyuanServiceImpl;
//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import java.util.ArrayList;
//import java.util.List;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//
//// 开启 Mockito 单元测试（不启动 Spring！！！）
//@ExtendWith(MockitoExtension.class)
//public class HuiyuanServiceTest {
//
//    // 模拟 数据库层（不真的连库）
//    @Mock
//    private HuiyuanMapper huiyuanMapper;  // 如果你用 MyBatis
//    // 若是 JPA 则写：private HuiyuanRepository huiyuanRepository;
//
//    // 要测试的 Service（注入 mock 对象）
//    @InjectMocks
//    private HuiyuanServiceImpl huiyuanService;
//
//    // ====================== 测试1：查询所有会员 ======================
//    @Test
//    void getAllHuiyuanTest() {
//        // 1. 模拟数据
//        List<Huiyuan> mockList = new ArrayList<>();
//        Huiyuan h = new Huiyuan();
//        h.setId(1);
//        h.setName("测试会员");
//        mockList.add(h);
//
//        // 2. 模拟 mapper 返回值
//        when(huiyuanMapper.findAll()).thenReturn(mockList);
//
//        // 3. 执行要测试的方法
//        List<Huiyuan> result = huiyuanService.getAllHuiyuan();
//
//        // 4. 断言结果正确
//        Assertions.assertEquals(1, result.size());
//        Assertions.assertEquals("测试会员", result.get(0).getName());
//    }
//
//    // ====================== 测试2：添加会员 ======================
//    @Test
//    void addHuiyuanTest() {
//        Huiyuan huiyuan = new Huiyuan();
//        huiyuan.setCardno("123123");
//        huiyuan.setPass("123456");
//
//        // 模拟插入成功
//        when(huiyuanMapper.insert(any(Huiyuan.class))).thenReturn(1);
//
//        boolean result = huiyuanService.addHuiyuan(huiyuan);
//
//        Assertions.assertTrue(result);
//        verify(huiyuanMapper, times(1)).insert(any(Huiyuan.class));
//    }
//
//    // ====================== 测试3：根据ID删除 ======================
//    @Test
//    void deleteHuiyuanByIdTest() {
//        // 模拟删除成功
//        when(huiyuanMapper.deleteById(1)).thenReturn(1);
//
//        huiyuanService.deleteHuiyuanById(1);
//
//        verify(huiyuanMapper, times(1)).deleteById(1);
//    }
//
//    // ====================== 测试4：修改会员 ======================
//    @Test
//    void updateHuiyuanByIdTest() {
//        Huiyuan huiyuan = new Huiyuan();
//        huiyuan.setId(1);
//        huiyuan.setName("修改名");
//
//        when(huiyuanMapper.updateById(any(Huiyuan.class))).thenReturn(1);
//
//        huiyuanService.updateHuiyuanById(huiyuan);
//
//        verify(huiyuanMapper, times(1)).updateById(any(Huiyuan.class));
//    }
//
//    // ====================== 测试5：会员登录（核心业务逻辑） ======================
//    @Test
//    void loginSuccessTest() {
//        // 模拟正确用户
//        Huiyuan mockUser = new Huiyuan();
//        mockUser.setCardno("123456");
//        mockUser.setPass("123456");
//
//        when(huiyuanMapper.getByCardNoAndPass("123456", "123456")).thenReturn(mockUser);
//
//        // 调用登录方法
//        Huiyuan result = huiyuanService.login("123456", "123456");
//
//        // 断言登录成功
//        Assertions.assertNotNull(result);
//        Assertions.assertEquals("123456", result.getCardno());
//    }
//
//    @Test
//    void loginFailTest() {
//        when(huiyuanMapper.getByCardNoAndPass("wrong", "wrong")).thenReturn(null);
//
//        Huiyuan result = huiyuanService.login("wrong", "wrong");
//
//        Assertions.assertNull(result);
//    }
//}