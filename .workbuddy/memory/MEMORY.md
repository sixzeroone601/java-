# 项目长期记忆：ruoyi-vue-pro（芋道 / Yudao 框架）

## 启动方式
- 后端：已预编译 `yudao-server/target/yudao-server.jar`。在 `yudao-server` 目录运行：
  `java -jar target/yudao-server.jar --spring.profiles.active=local --server.port=48080`
- **必须显式 `--server.port=48080`**：本机环境有 `SERVER__PORT=11617`（WorkBuddy 自身占用并映射为 `server.port`），不覆盖会导致 "Port 11617 was already in use"。
- 依赖：MySQL（root / 2629128l，库 `ruoyi-vue-pro` 已建且已灌种子数据） + Redis（`C:/redis/redis-server.exe`，无密码，端口 6379）。
- Redis 启动：`redis-server.exe --port 6379`（启动后 `redis-cli -p 6379 ping` 应返回 PONG）。

## 后台管理系统（Admin UI）
- 仓库 `ruoyi-vue-pro/yudao-ui/` **只有 README，无前端源码**。前端是独立仓库 `yudao-ui-admin-vue3`（gitee: yudaocode/yudao-ui-admin-vue3），已 clone 到 `C:/Users/27983/IdeaProjects/yudao-ui-admin-vue3`。
- 该前端用 npm 安装（pnpm/corepack 在此 Git Bash 不可用）。`npm install` 后 `npm run dev`（mode=env.local，端口 5173；已在 `.env.local` 设 `VITE_PORT=5173` / `VITE_OPEN=false`，避免 Windows 占用 80 与无 GUI 自动开浏览器）。
- 前端直连后端：`VITE_BASE_URL=http://localhost:48080`，`VITE_API_URL=/admin-api`（后端已开 CORS，vite proxy 在配置中被注释）。

## 登录信息（御道默认）
- 账号 `admin` / 密码 `admin123` / 租户 ID `1`（通过请求头 `tenant-id: 1` 传递）。
- 登录 API：`POST /admin-api/system/auth/login`。local 环境已关闭图形验证码（`yudao.captcha.enable=false`）。
- API 文档（Knife4j/Swagger）：`http://127.0.0.1:48080/doc.html` 或 `/swagger-ui`。

# 项目长期记忆：GymManageSystem（健身房管理系统）

## 架构（前后端分离）
- 后端：`C:/Users/27983/OneDrive/我的项目/IdeaProjects/GymManageSystem`（Spring Boot 3.5 + MyBatis + Spring AI，端口默认 8080，库 `gym_manage_system`）。
- 前端：**独立 Vue 工程** `C:/Users/27983/OneDrive/我的项目/WebstormProjects/gym_vue`（Vue 3 + Vite 8 + Element Plus + vue-router + axios + markdown-it）。后端 `static/templates` 是空目录属正常，不是缺前端。
- 前后端对接：`src/main.js` 设 `axios.defaults.baseURL='http://localhost:8080'`，所有 API 路径与后端 controller 一一对应（/api/login、/api/huiyuan、/api/qicai、/api/mysubject、/api/chat/stream 等）。
- "烂尾"的真实含义：git 778c285 提交原话"数据库的表和前端代码完全不一样"——指前后端字段对不上、联调困难，不是没写前端。

## 已知风险
- DeepSeek key `sk-913513af...` 写在 `GymManageSystem/src/main/resources/application.yaml`，且已进 git 历史（提交 778c285）。同一把 key 还出现在 CRM 项目的 TestAI.java（未跟踪）。
- 数据库密码 `2629128l` 明文入库。ChatController 系统提示词里"客服电话：2629128"疑为笔误。
- 跨域：后端有 CorsConfig；前端 axios 未设 withCredentials，Session 鉴权跨域可能丢 cookie（潜在联调坑）。
