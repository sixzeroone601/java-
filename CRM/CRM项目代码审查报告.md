# CRM 项目代码审查报告

> 审查时间：2026-07-14  
> 审查范围：`CRM` 项目全量后端代码、配置文件、前端静态页面及测试用例  
> 构建结果：`mvn compile` 成功，`mvn test` 通过  
> 审查结论：**项目可以运行，但存在严重安全风险、若干功能缺陷和明显性能隐患，不建议直接用于生产。**

---

## 一、严重问题（必须修复）

### 1. Spring Security 完全失效 —— 所有接口裸奔

**位置：** [`SecurityConfig.java`](src/main/java/com/example/crm/config/SecurityConfig.java#L17-L22)

```java
http
    .csrf(AbstractHttpConfigurer::disable)
    .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
```

**问题描述：**  
虽然项目引入了 `spring-boot-starter-security` 并实现了 `UsersService`（密码使用 BCrypt 加密），但 `SecurityConfig` 把所有请求都放行。任何人无需登录即可调用 `/api/users`、`/api/customers` 等所有接口，包括创建、修改、删除。

**影响：** 数据可被任意增删改查，无身份认证和授权。

**修复建议：**
- 保留登录、注册等白名单接口；
- 其它接口要求认证；
- 为不同角色（admin / sales / manager）配置方法级权限 `@PreAuthorize`。

---

### 2. 缺少登录/认证入口

**位置：** 全局

**问题描述：**  
`UsersService` 负责创建用户和密码加密，但项目中没有任何 `AuthController` 或 `/login` 接口。前端页面也没有登录流程。即：密码加密了，但没有任何地方使用它。

**影响：** 安全模块不完整，无法投入使用。

**修复建议：**
- 新增 `AuthController`，提供 `/api/auth/login` 等接口；
- 使用 JWT 或 Session 方案签发 Token；
- 前端 `common.js` 的 `apiRequest` 增加 Token 注入逻辑。

---

### 3. VO 中的显示字段全是 null（数据不完整）

多个 VO 声明了关联名称字段，但 `from()` 方法从未赋值，导致接口返回时这些字段恒为 `null`。

| VO | 未赋值的字段 | 位置 |
|---|---|---|
| `CustomersVo` | `ownerName` | [`CustomersVo.java`](src/main/java/com/example/crm/vo/CustomersVo.java#L17) |
| `ContactsVo` | `customerName` | [`ContactsVo.java`](src/main/java/com/example/crm/vo/ContactsVo.java#L12) |
| `FollowUpsVo` | `customerName`、`contactName`、`salesName` | [`FollowUpsVo.java`](src/main/java/com/example/crm/vo/FollowUpsVo.java#L13-L17) |
| `CustomerTagsVo` | `customerName` | [`CustomerTagsVo.java`](src/main/java/com/example/crm/vo/CustomerTagsVo.java#L12) |

**修复建议：**
- 在 Service 层通过 Repository 查询关联实体并填充名称；
- 或改用 JPA `@ManyToOne` 关联，由 ORM 自动映射。

---

### 4. 删除客户不会级联删除关联数据

**位置：** [`CustomersServiceImpl.java`](src/main/java/com/example/crm/service/impl/CustomersServiceImpl.java#L65-L70)

**问题描述：**  
前端删除提示写得很清楚：“相关联系人和跟进记录也会被删除”，但后端 `delete` 只执行 `customersRepository.deleteById(id)`，没有清理 `contacts`、`follow_ups`、`customer_tags` 表中的关联数据。

**影响：** 产生大量孤儿数据，且由于 `contacts`、`follow-ups` 等接口仍通过 `customerId` 查询，会返回已删除客户的关联记录。

**修复建议：**
- 在 `CustomersServiceImpl.delete` 中增加级联删除逻辑；
- 或在 Entity 上配置 `cascade = CascadeType.REMOVE` / `orphanRemoval = true`。

---

### 5. 关联 ID 没有校验，可引用不存在的实体

**问题描述：**  
`ContactsDto.customerId`、`FollowUpsDto.customerId` / `salesId`、`CustomersDto.ownerId` 等字段只做了 `@NotNull` 校验，没有校验目标实体是否存在。可以成功创建 `customerId=99999` 的联系人。

**修复建议：**
- 在 Service 创建逻辑中查询关联实体，不存在则抛出 `BusinessException`；
- 或添加数据库外键约束。

---

## 二、中等问题（建议修复）

### 6. CORS 配置过于宽松

**位置：** [`CorsConfig.java`](src/main/java/com/example/crm/config/CorsConfig.java#L10-L17)

```java
registry.addMapping("/**")
        .allowedOriginPatterns("*")
        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
        .allowedHeaders("*")
        .allowCredentials(true)
        .maxAge(3600);
```

**问题描述：**  `*` 通配源 + `allowCredentials(true)` 同时启用，浏览器不会允许，且存在 CSRF 绕过风险。

**修复建议：**  生产环境明确列出前端域名，例如 `http://localhost:8080`。

---

### 7. 全局异常返回 HTTP 200

**位置：** [`GlobalExceptionHandler.java`](src/main/java/com/example/crm/exception/GlobalExceptionHandler.java#L18-L52)

所有 `@ExceptionHandler` 都包装成 `ResponseEntity.ok(Result.error(...))`。即使 500 内部错误，HTTP 状态码也是 200。

**影响：**  调用方无法通过 HTTP 状态码判断请求是否成功，必须解析 JSON。

**修复建议：**  按异常类型返回对应 HTTP 状态码（400、404、500 等）。

---

### 8. 软删除策略不统一

| 实体 | 是否启用软删除 |
|---|---|
| `Customers` | 是（`@SoftDelete`） |
| `Contacts` | 是（`@SoftDelete`） |
| `Users` | 否 |
| `FollowUps` | 否 |
| `CustomerTags` | 否 |

**影响：**  业务逻辑不一致，有的数据可恢复，有的直接物理删除。

**修复建议：**  统一是否使用软删除，并在全局保持一致。

---

### 9. `CustomerTagsController` 缺少更新接口

**位置：** [`CustomerTagsController.java`](src/main/java/com/example/crm/controller/CustomerTagsController.java)

其它控制器都有 `POST /`、`PUT /{id}`、`DELETE /{id}`，只有 `CustomerTagsController` 缺少 `PUT` 更新方法，与整体 REST 风格不一致。

---

### 10. DTO 中多余的 `id` 字段

所有 DTO 都包含 `private Integer id`，但创建时 ID 由数据库自动生成，更新时 ID 来自路径参数，DTO 中的 `id` 从未被使用，容易误导调用方。

**修复建议：**  创建专用 DTO（不带 id）和更新专用 DTO，或删除该字段。

---

### 11. Service 层缺少事务

所有 Service 的写操作都没有 `@Transactional`。虽然 JPA `save`/`delete` 内部有事务，但涉及多表操作时无法保证原子性。

**修复建议：**  在 `create`、`update`、`delete` 等写方法上添加 `@Transactional`。

---

### 12. 状态码等枚举值无约束

`status`、`gender`、`isPrimary` 等字段使用 Integer，没有任何枚举或范围校验。可以传入任意非法值（如 `status=999`）。

**修复建议：**
- 使用 Java Enum 替代 Integer；
- 或在 DTO 上增加 `@Min/@Max` 校验注解。

---

## 三、性能问题

### 13. 所有列表接口全量加载，无分页

**位置：** 所有 `Controller` 的 `list` 方法和 `findAll` 调用

```java
return customersRepository.findAll().stream()...
```

**影响：**  数据量增大后，会把整张表数据加载到内存并返回给前端，响应慢、内存占用高。

**修复建议：**
- 使用 Spring Data JPA 的 `Pageable` 参数；
- 列表接口统一返回 `Page<T>`，前端使用分页组件。

---

### 14. 前端页面全量加载后本地过滤

**位置：** [`customers.html`](src/main/resources/static/customers.html#L226-L242)

```javascript
const customers = await crm.apiRequest(endpoint);
let filtered = customers;
if (search) {
    filtered = customers.filter(...);
}
```

**影响：**  搜索、状态筛选、归属人筛选等功能全部在浏览器端完成，无法处理大数据量。

**修复建议：**  把筛选条件传到后端，后端分页返回。

---

### 15. `findByNameContaining` 导致全表扫描

**位置：** [`CustomersRepository.java`](src/main/java/com/example/crm/repository/CustomersRepository.java#L13)

`LIKE '%name%'` 无法使用普通索引，大数据量时查询缓慢。

**修复建议：**
- 改为 `findByNameStartingWith`（前缀匹配可走索引）；
- 或引入 MySQL 全文索引 / Elasticsearch。

---

### 16. 前端一次性拉取全部用户填充下拉框

**位置：** [`customers.html`](src/main/resources/static/customers.html#L206-L214)

用户数量多时，加载所有用户数据用于下拉框选择会造成性能压力。

**修复建议：**  使用异步搜索下拉框，按需查询用户。

---

### 17. 无缓存机制

项目中没有任何缓存（如 Caffeine、Redis），重复查询会每次都访问数据库。

**修复建议：**  对字典类、用户基础信息等读多写少的数据加缓存。

---

## 四、前端问题

### 18. CDN 资源无法离线使用

**位置：** [`customers.html`](src/main/resources/static/customers.html#L7-L10) 等所有 HTML

Bootstrap、Bootstrap Icons、Google Fonts 均使用 CDN。内网或无网络环境下页面样式失效。

---

### 19. 筛选条件互斥

**位置：** [`customers.html`](src/main/resources/static/customers.html#L231-L234)

```javascript
if (status) endpoint += `?status=${status}`;
else if (ownerId) endpoint += `?ownerId=${ownerId}`;
```

状态和销售归属人不能同时筛选。

---

### 20. 搜索框仅做前端过滤

输入关键词后，前端从已加载的数据中过滤。如果后台返回的是第一页数据，搜索就不准确。

---

## 五、测试与配置问题

### 21. 测试用例缺少空指针保护

**位置：** [`CrmApplicationTests.java`](src/test/java/com/example/crm/CrmApplicationTests.java)

大量断言使用 `response.getBody().getCode()`，如果 `getBody()` 返回 null 会抛 NPE。

**修复建议：**
```java
assertNotNull(response.getBody());
assertEquals(200, response.getBody().getCode());
```

---

### 22. 配置文件硬编码数据库密码

**位置：** [`application.yaml`](src/main/resources/application.yaml#L8)

```yaml
password: 2629128l
```

**修复建议：**  使用环境变量或外部配置中心注入。

---

### 23. `ddl-auto: update` 不适合生产

**位置：** [`application.yaml`](src/main/resources/application.yaml#L11)

```yaml
jpa:
  hibernate:
    ddl-auto: update
```

**影响：**  生产环境自动改表结构风险高。

**修复建议：**  生产环境改为 `validate` 或 `none`，使用 Flyway / Liquibase 管理数据库变更。

---

### 24. 运行期警告未处理

`mvn test` 中出现以下警告：
- `spring.jpa.open-in-view is enabled by default` —— 可能导致 N+1 查询和内存泄漏风险；
- `H2Dialect does not need to be specified explicitly` —— 可移除显式方言配置；
- Spring Security 生成默认密码 —— 说明安全配置未生效。

---

## 六、缺少的能力

| 能力 | 现状 | 建议 |
|---|---|---|
| API 文档 | 无 Swagger / Knife4j / SpringDoc | 引入 `springdoc-openapi` |
| 操作日志 | 无 | 增加 AOP 记录关键操作 |
| 数据权限 | 无 | sales 只能看自己的客户 |
| 分页 | 无 | 使用 Spring Data `Pageable` |
| 导出 | 无 | 可新增 Excel 导出 |
| 审计字段 | 部分有，部分无 | 统一 `@CreatedBy`、`@LastModifiedBy` |

---

## 七、审查总结

| 维度 | 评分 | 说明 |
|---|---|---|
| 功能完整性 | ⭐⭐⭐ | CRUD 基本可用，但缺少登录、VO 字段缺失、级联删除未实现 |
| 代码规范 | ⭐⭐⭐ | 分层清晰，但 DTO/VO 设计有缺陷，事务缺失 |
| 安全性 | ⭐ | Spring Security 完全失效，所有接口裸奔 |
| 性能 | ⭐⭐ | 全量加载、无分页、无缓存 |
| 可维护性 | ⭐⭐⭐ | 结构简单易懂，但异常处理、软删除策略不一致 |

### 优先修复清单（按重要性排序）

1. 修复 `SecurityConfig`，实现真正的认证与授权；
2. 新增登录接口（`AuthController`）；
3. 修复 VO 中 `ownerName`、`customerName` 等显示字段；
4. 实现客户删除时的级联清理；
5. 增加关联实体存在性校验；
6. 所有列表接口增加分页和服务器端筛选；
7. Service 写操作添加 `@Transactional`；
8. 修复 `GlobalExceptionHandler` 的 HTTP 状态码；
9. 统一软删除策略；
10. 生产环境移除 `ddl-auto: update` 和硬编码密码。

---

*报告生成工具：Qoder 代码审查*
