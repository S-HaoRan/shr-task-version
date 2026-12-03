# 任务协作管理系统（Task Collaboration System）

一个前后端分离的任务协作管理系统，覆盖「用户与权限、任务管理、后台管理」三大模块。后端采用 Spring Boot 3 分层架构，前端参考 [RuoYi-Vue-Plus 6.x（plus-ui）](https://github.com/dromara/RuoYi-Vue-Plus) 的工程约定自研实现。

> 本仓库为独立作品，参考了 **oral-medicine**（作者本人做的口腔种植项目）与 **RuoYi-Vue-Plus**（开源后台框架）的**分层思想与工程约定**；其中 oral-medicine 为作者自有项目、RuoYi-Vue-Plus 为第三方开源框架，二者均只借鉴其架构与规范思路，本仓库代码为本次任务从零编写，非任何项目的拷贝。

---

## 一、技术选型及理由

### 后端

| 技术 | 版本 | 选型理由 |
|------|------|----------|
| Java | 17 | LTS，Spring Boot 3 的最低要求，生态成熟、评审环境普遍可用 |
| Spring Boot | 3.3.4 | 主流企业级框架，自动装配、约定优于配置，与参考项目一致，便于对照 |
| MyBatis-Plus | 3.5.7 | 单表 CRUD 零 SQL、`LambdaQueryWrapper` 类型安全防注入，分页插件开箱即用 |
| MySQL | 8.0 | 真实持久化数据库（满足"不接受内存/JSON 模拟"），团队熟悉、资料丰富 |
| Sa-Token | 1.39.0 | 轻量鉴权框架，登录态 + 角色校验注解/拦截器一行搞定，比手写 JWT 更省心、比 Spring Security 更易读 |
| spring-security-crypto | 6.x | 仅取 `BCryptPasswordEncoder` 做密码加密，不引入整套 Security 过滤器链，鉴权交给 Sa-Token，职责清晰 |
| springdoc-openapi | 2.6.0 | 自动生成 Swagger（OpenAPI 3）在线接口文档，降低沟通成本 |
| spring-boot-starter-actuator | 3.3.x | 提供 `/actuator/health`、`/actuator/metrics` 等健康检查与运行指标端点，便于部署后存活探测与运维监控 |

**为什么不用 Redis 存 token？** 演示环境为降低依赖、做到"拉起即用"，Sa-Token 使用默认内存存储；如需多实例/重启不掉线，只需引入 `sa-token-redis-jackson` 依赖并配置 Redis，业务代码零改动（见"可扩展点"）。

### 前端

| 技术 | 版本 | 选型理由 |
|------|------|----------|
| Vue 3 | 3.5 | `<script setup>` + Composition API，与参考项目 plus-ui 技术栈一致 |
| TypeScript | 5.6 | 接口出入参强类型，重构安全，`vue-tsc` 已通过类型检查 |
| Vite | 5.4 | 秒级冷启动、原生 ESM，dev 代理解决跨域 |
| Element Plus | 2.8 | 企业后台组件库标杆，与 RuoYi 前端同款，表格/表单/弹窗开箱即用 |
| Pinia | 2.2 | Vue3 官方推荐状态管理，管理登录态与用户信息 |
| Vue Router | 4.4 | 路由 + 全局前置守卫实现"未登录跳登录页 / 角色不符拦截" |
| Axios | 1.7 | 统一实例封装 token 注入与响应解包、401/403 集中处理 |

**为什么自研精简版而非直接跑 plus-ui？** plus-ui 完整框架包含数十个与需求无关的业务/权限/字典模块，直接套用既不符合"独立开发"要求也不利于聚焦评审。这里沿用其**目录分层与 request/router/store 约定**，只实现需求所需页面，干净可控。

---

## 二、本地运行步骤

### 环境依赖

- JDK 17+（已在 JDK 21 验证）
- Maven 3.6+
- MySQL 8.0（或用 Docker 一键启动）
- Node.js 18+ / npm 9+（已在 Node 24 验证）

### 1. 启动数据库

方式 A（推荐，Docker 一键）：

```bash
docker compose up -d        # 在项目根目录执行
```

方式 B（本机已有 MySQL）：跳过建库建表，后端启动时会**自动执行 `schema.sql` 建表**（库需已存在，JDBC URL 已带 `createDatabaseIfNotExist=true` 会自动建库）。默认按 `root/123456` 连接；若你的账号密码不同，通过环境变量覆盖即可（见下）。

### 2. 启动后端

```bash
cd backend
# 默认连接 localhost:3306 / root / 123456 / task_collab
mvn spring-boot:run

# 若你的 MySQL 账号密码不同，用环境变量覆盖（示例）：
# Windows PowerShell:  $env:MYSQL_PASSWORD="你的密码"; mvn spring-boot:run
# Linux/macOS:         MYSQL_PASSWORD="你的密码" mvn spring-boot:run
```

启动后：
- 后端地址：`http://localhost:8080`
- 在线接口文档（Swagger）：`http://localhost:8080/swagger-ui.html`
- 健康检查（Actuator）：`http://localhost:8080/actuator/health`
- **种子数据会在首次启动且用户表为空时自动写入**（密码运行时 BCrypt 加密）；仅给普通用户分配示例任务，管理员账号不分配任务。

### 3. 启动前端

```bash
cd frontend
npm install        # 首次需要，若本机网络受限可能需配置镜像源
npm run dev        # 开发模式，默认 http://localhost:5173
# npm run build    # 生产打包，产物在 frontend/dist（需部署时配合 Nginx 反代 /api）
```

浏览器访问 `http://localhost:5173`，前端通过 Vite 代理把 `/api` 转发到后端 `http://localhost:8080`，无需额外配置跨域。

### 4. 默认账号密码

| 账号 | 密码 | 角色 | 说明 |
|------|------|------|------|
| `admin` | `admin123` | 管理员 | 登录后直接进入后台（用户统计 / 全站任务），**不分配任务、无"我的任务"入口** |
| `alice` | `user123` | 普通用户 | 昵称"张三"，约 12~13 条示例任务，用于演示筛选/排序/分页 |
| `bob` | `user123` | 普通用户 | 昵称"李四"，约 12 条示例任务，覆盖多状态/优先级与逾期场景 |

> 也可在登录页点"立即注册"自行创建普通用户账号（注册接口强制为 USER 角色，无法自封管理员）。

---

## 三、项目目录结构

```
task-collab-system/
├── README.md                  # 本文件
├── docker-compose.yml         # 一键启动 MySQL 8
├── .gitignore
│
├── backend/                   # 后端：Spring Boot 3 单体分层
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/taskcollab/
│       │   ├── TaskCollabApplication.java   # 启动类
│       │   ├── common/        # 统一返回 Result / 分页 PageResult / 异常 / 错误码 / 常量 / 登录上下文
│       │   ├── config/        # MyBatis-Plus、Sa-Token、CORS、密码加密器、OpenAPI、字段自动填充
│       │   ├── handler/       # 全局异常处理
│       │   ├── domain/        # 领域对象按类型归组
│       │   │   ├── entity/    # DO：SysUser、Task
│       │   │   ├── dto/       # 入参：登录/注册/任务增改/各类查询
│       │   │   └── vo/        # 出参：LoginVO、UserVO、TaskVO、UserStatVO 等
│       │   ├── enums/         # RoleType、TaskStatus、TaskPriority
│       │   ├── mapper/        # MyBatis-Plus Mapper（含聚合统计、管理端联表分页）
│       │   ├── service/       # 业务接口 + impl（认证 / 任务 / 用户）
│       │   ├── controller/    # AuthController / TaskController / AdminController
│       │   └── init/          # DataInitializer：种子数据初始化
│       └── resources/
│           ├── application.yml
│           ├── sql/schema.sql # 建表 DDL（启动自动执行，幂等）
│           └── mapper/TaskMapper.xml  # 管理端联表分页 SQL
│
└── frontend/                  # 前端：Vue3 + Vite + TS + Element Plus（参考 plus-ui 分层）
    ├── package.json / vite.config.ts / tsconfig.json / .env.*
    ├── index.html
    └── src/
        ├── main.ts            # 应用入口
        ├── App.vue
        ├── api/               # auth.ts / task.ts / admin.ts —— 所有请求集中封装
        ├── types/             # 与后端 VO/DTO 对齐的 TS 类型
        ├── utils/             # request.ts（axios 实例 + 拦截器）、auth.ts（token 存取）
        ├── store/modules/     # Pinia：user.ts（登录态、用户信息、isAdmin）
        ├── router/            # 路由 + 全局权限守卫
        ├── layout/            # 侧边栏 + 顶栏骨架
        ├── styles/
        └── views/
            ├── login/         # 登录页 index.vue、注册页 register.vue
            ├── task/          # 我的任务（CRUD + 筛选/搜索/分页）
            └── admin/         # users.vue（用户统计+启停）、tasks.vue（全站任务）
```

---

## 四、功能实现清单

**用户与权限**
- 注册 / 登录 / 登出；密码 **BCrypt 加盐存储，任何接口都不返回密码字段**
- 两种角色：`USER` / `ADMIN`
- 未登录访问受保护接口返回 **401**，前端路由守卫自动跳转登录页

**任务管理（普通用户）**
- 创建任务（标题、描述、截止日期、优先级高/中/低、状态待处理/进行中/已完成）
- 查看**自己的**任务列表，支持按状态、优先级筛选，按标题关键词模糊搜索
- 支持按「截止日期 / 创建时间」升降序排序（后端白名单校验，防 ORDER BY 注入）
- 编辑、删除自己的任务；列表分页；页面 keep-alive，切后台再回来保留筛选/翻页状态
- 截止日期早于今天且未完成时前端标红提示"逾期"

**后台管理（管理员）**
- 管理员**没有"我的任务"入口**，登录后默认落地"用户统计"；路由按角色分流，访问 `/tasks` 会被静默改跳后台
- 查看所有用户及其任务统计（任务总数、已完成数、完成率进度条，聚合查询避免 N+1）
- 查看 / 禁用 / 启用 用户账号（**禁止禁用当前登录管理员**）；可查看单个用户详情
- 查看全站任务列表：按用户、状态、优先级筛选 + 标题关键词搜索，联表展示所属用户名
- 全站任务同样支持按「截止日期 / 创建时间」排序；"用户"筛选下拉自动排除管理员账号，且每次展开实时重新拉取

**其他**
- 前后端双重输入校验：必填、长度、日期格式、枚举取值、两次密码一致
- 统一错误码与友好中文提示；重复提交通过按钮 loading + 唯一约束防护

---

## 五、安全设计（对应"安全意识"评估维度）

- **密码存储**：BCrypt（单向、自带随机盐），杜绝明文；登录失败统一返回"用户名或密码错误"，不暴露用户是否存在，防账号枚举。
- **越权防护（三层）**：
  1. 路由/角色：`/admin/**` 由 Sa-Token 拦截器 `checkRole("ADMIN")` + 控制器 `@SaCheckRole` 双重校验，普通用户访问返回 403；
  2. 数据归属：`user_id` 由**服务端从登录态写入**，绝不信任前端传参；"我的任务"查询强制拼接 `user_id = 当前用户`；
  3. 单条操作：`getDetail/update/delete` 先按 id 取记录并比对归属，非本人抛 `20002 无权操作他人的任务`。
- **SQL 注入**：全部使用 MyBatis-Plus 参数占位 / XML `#{}` 预编译，联表与统计 SQL 亦无字符串拼接。
- **敏感信息**：VO 层剥离 password 字段；未预期异常对外仅返回通用文案，堆栈只落服务端日志。
- **分页兜底**：`size` 上限 100，分页插件设 `maxLimit`，防止超大分页拖垮库。

---

## 六、关键设计假设（README 说明，避免反复确认）

1. **角色建模**：仅"普通用户 / 管理员"两种固定角色，采用 `sys_user.role` 枚举字段而非独立角色表，降低理解成本；若需 RBAC 多角色可扩展为 `user_role` 关联表。
2. **管理员来源**：按理想设计，管理员账号应由"系统后台"专门创建（即管理员在后台新建/管理其他管理员账号）。但本次需求的功能清单并未包含"后台创建管理员"这一项，故未做额外扩展实现；当前唯一的 `admin` 由种子数据提供，`/auth/register` 也强制只能注册普通用户（`USER`），从源头杜绝越权自封管理员。
3. **数据隔离粒度**：写操作（编辑/删除）严格 owner-only，管理员也**不能**修改他人任务，仅可查看全部与启停账号——以最严格方式演示越权防护。
4. **管理员不产生任务**：管理员是纯管理角色，不分配任何任务、无"我的任务"页面，因此用户统计里 admin 恒为 0 任务 / 完成率 0%，全站任务的用户筛选下拉也不含管理员。
5. **登录态存储**：默认内存存储；生产多实例建议接 Redis。

---

## 七、开发自测情况

- 后端：`mvn compile` 通过；真实 MySQL 启动，库/表不存在时自动创建、种子数据自动写入；curl 用例覆盖登录/错误密码/禁用登录、任务增删改查、状态与优先级筛选、标题搜索、按截止日期/创建时间排序、分页、跨用户越权 403、管理员接口权限、用户统计、账号启停、自禁用拦截、注册/重复注册、Swagger 与 Actuator 健康检查可达。
- 前端：`vue-tsc` 类型检查 0 错误；`vite build` 成功产出 `dist`。已做性能与体验优化——移除全局图标全量注册以恢复 tree-shaking、按 vendor 分包（vue/ui/icons/http）、生产环境剥离 console、我的任务页 keep-alive、侧边栏/表头响应式适配移动端。

---

## 八、可扩展点

- 接 Redis：加 `sa-token-redis-jackson` + 配置连接即可，业务代码不改。
- 细化到权限码：实现 `StpInterface.getPermissionList` 返回按钮级权限。
- 任务分配/协作：`biz_task` 增加 `assignee_id`、参与人关联表，扩展为真正的多人协作。
