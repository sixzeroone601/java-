# java-
java项目仓库

---

## 项目一览

| 项目 | 技术栈 | 说明 |
|---|---|---|
| **InventorySystem** | Spring Boot 3.5 / Spring Data JPA / MySQL | 进销存系统：采购、销售、库存管理 + 金额统计看板与低库存预警 |
| **CRM** | Spring Boot 3.5 / Spring Data JPA / Hutool | 客户管理系统：客户与联系人、跟进记录；分页 + 多条件动态筛选 |
| **GymManageSystem** | Spring Boot 3.5 / MyBatis / Spring AI(DeepSeek) / Vue3 | 健身房管理系统：会员、课程、器材、员工 + AI 健身助手（SSE 流式） |

## 运行前准备

配置文件中的数据库账号密码、AI 接口 Key 均使用环境变量占位符，请复制 `.env.example` 为 `.env` 后填写：

```bash
cp .env.example .env
export DB_USERNAME=your_user
export DB_PASSWORD=your_password
export DEEPSEEK_API_KEY=your_key   # 仅健身房项目 AI 功能需要
```

## 目录说明

- 各项目均为标准 Maven 工程，`mvn spring-boot:run` 启动
- 已排除 `target/`、`node_modules/` 等构建产物
