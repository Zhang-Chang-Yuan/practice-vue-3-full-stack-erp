# ERP 全栈实战题库 · Vue 3 入门到精通（24 题）

一套能跑起来的「ERP / MES / BI / 财务」业务系统，**24 道题（V01~V24）已全部实现**。
前后端、数据库、Docker 部署都是完整的，不是代码片段拼贴。

- 前端：Vue 3.5 + Vite 5 + Element Plus 2.8 + Vue Router 4 + Pinia 2 + ECharts 5（目录与分层照搬**若依 RuoYi-Vue3**）
- 后端：Spring Boot 2.7 + MyBatis + PageHelper，JDK8（**若依 RuoYi** 的 Controller / Service / Mapper / AjaxResult / startPage 那一套）
- 数据库：MySQL 8，7 张表、约 380 行 2026 全年业务数据，`docker compose` 起
- 完成情况：运行 `bash tools/check-todos.sh` 可查看 24 / 24 完成

> 目录里的 `questions/01/Vxx/README.md` 保存每题题面与验收锚点，`frontend/src` 已包含对应实现。
> 用 `bash tools/check-todos.sh` 看进度，用 `questions/01/Vxx/README.md` 的自查锚点对数字；公共数据集口径和排查顺序见 `questions/self-check.md`。

---

## 1. 五分钟跑起来

### 方式 A：Docker 一键（推荐先跑通，看全貌）

```bash
cd docker
docker compose up -d --build
```

- 前端 http://localhost:8090
- 后端 http://localhost:8080/api/bi/kpi
- MySQL 127.0.0.1:3307（erp / erp123456）

详见 `docker/DEPLOYMENT.md`。

### 方式 B：本地热更新（做题用这个）

```bash
# 1) 只要数据库（或自己装 MySQL 8 后执行 docker/mysql/init 下的两个 sql）
cd docker && docker compose up -d mysql

# 2) 后端（另开终端）
cd backend
mvn -DskipTests package
java -jar target/erp-server.jar \
  --spring.datasource.url="jdbc:mysql://127.0.0.1:3307/erp_practice?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai" \
  --spring.datasource.username=erp --spring.datasource.password=erp123456

# 3) 前端
cd frontend
npm install
npm run dev      # http://localhost:5173
```

登录账号：`admin/admin123`（也有 wangfang / lichen / zhaolei，密码都是 123456）。

24 题均已实现；图表、分页、金额格式化等都可以正常展示。实现取舍见第 8 节。

---

## 2. 题目怎么排的

| 档位 | 题目 | 主题 | 你会学到 |
|---|---|---|---|
| L1 入门 | V01~V05 | 模板、插值、v-for/v-if、computed、事件、组件插槽 | 数据怎么摆到页面上 |
| L2 进阶 | V06~V10 | 查询表单、rules 校验、分页组件（props/emit）、提交、状态渲染 | 一个 CRUD 页面的完整骨架 |
| L3 提高 | V11~V15 | axios 拦截器、API 模块、路由守卫、路由参数、参数组装 | 页面如何和后端正确对接 |
| L4 组合式 | V16~V19 | useTable、useDict、Pinia、防抖 | 从「会写页面」到「会写项目」 |
| L5 精通 | V20~V24 | ECharts 封装、并行取数兜底、CSV 导出、权限指令、keep-alive | 通用组件与工程细节 |

逐题表（文件、TODO 标记、依赖、用时）见 `questions/index.md`。
**建议先做 L1 全 5 题再往下**，成本低、正反馈快。

---

## 3. 目录结构

```
practice-vue-3-full-stack-erp/
├── README.md                     ← 你在这里
├── schema-and-api.md             ← 7 张表字段 + 全部接口 + 后端代码地图
├── questions/                    ← 题目根目录（questions 是期目录的父级）
│   ├── index.md                  ← 出题范围与 24 题索引（题号 ↔ TODO ↔ 文件 ↔ 依赖）
│   ├── L1-basics.md … L5-advanced.md  ← 出题范围
│   ├── self-check.md             ← 数据集口径与排查顺序
│   └── 01/                       ← 第 01 期（当前 24 题全部归入本期）
│       └── V01/ … V24/           ← 每题一个目录，内含 README.md
├── tools/
│   ├── check-todos.sh            ← 扫描 TODO，输出每题完成情况
│   └── smoke-api.sh              ← 后端接口冒烟
├── backend/                      ← Spring Boot（可独立 mvn package）
│   ├── pom.xml  Dockerfile
│   └── src/main/java/com/erp/{common,config,controller,service,mapper,domain}
│       src/main/resources/{application.yml, mapper/*.xml}
├── frontend/                     ← Vue 3（可独立 npm run dev/build）
│   ├── package.json  vite.config.js  Dockerfile  nginx.conf
│   └── src/
│       ├── api/          接口模块（V12 在这）
│       ├── components/   StatCard / Pagination / BaseChart（V01/V08/V20）
│       ├── composables/  useTable / useDict / useDebounce（V16/V17/V19）
│       ├── directive/    permission.js（V23）
│       ├── layout/       侧边栏 + 顶栏（V04/V24）
│       ├── router/       路由表 + 守卫（V13）
│       ├── store/        pinia user（V18）
│       ├── utils/        request / auth / download（V11/V22）
│       └── views/        dashboard、erp、mes、fi、bi 五个业务域
└── docker/
    ├── docker-compose.yml  .env.example  DEPLOYMENT.md
    └── mysql/init/{01-schema.sql, 02-data.sql}
```

---

## 4. 和若依（RuoYi）的关系

没有直接 clone 若依仓库（那样 3 万行代码里找 24 个 TODO 不现实），而是**把若依的分层、命名、目录约定搬过来，裁成能独立跑的最小闭环**，你会看到熟悉的这些东西：

| 若依里的东西 | 本项目对应 |
|---|---|
| `com.ruoyi.common.core.domain.AjaxResult` | `com.erp.common.AjaxResult` |
| `TableDataInfo` / `BaseController.startPage()` / `getDataTable()` | 同名同用法 |
| `@MapperScan` + `mapper/*.xml` + 动态 SQL | 一致 |
| `ruoyi-ui/src/api/*.js` + `utils/request.js` | `frontend/src/api` + `utils/request.js` |
| `store/modules/user.js` | 一致（新增 `hasPermi` 练习） |
| `v-hasPermi` 指令 | `directive/permission.js`（待你实现） |
| nginx `/prod-api/` 代理 | `frontend/nginx.conf` 的 `/api/` |

差异（都是为了让「不装一堆中间件也能跑」）：
- 去掉了 Redis / JWT 校验 / Swagger / 多数据源 / 代码生成器；登录只是个假 token。
- 前端用 Vue 3 + Element Plus（若依新分支 RuoYi-Vue3 的技术栈），不是 Vue 2 + Element UI。
- 没有 Lombok（避免 IDE 插件差异导致编译不过），实体是纯 getter/setter。

想换成真若依继续练：把 `backend` 的 `domain/service/mapper` 照抄进去、前端把 `views/api` 拷进 ruoyi-ui，路由按 `questions/index.md` 里的一一对应即可。

---

## 5. 评分标准（写完交回来评审时按这个打分）

| 维度 | 权重 | 看什么 |
|---|---|---|
| 功能正确性 | 30 | 验收清单逐条过；数字对不对得上各题 `README.md` 的自查锚点 |
| 边界与健壮性 | 20 | null / 空数组 / 0 / 超长文本 / 后端挂掉 / 快速连点 |
| 代码质量 | 20 | 命名、重复代码、computed vs watch 的选择、有没有 `console.log` 残留 |
| Vue 特性使用是否恰当 | 15 | 该用 computed 的地方没用 watch；该拆组件的地方堆在一个文件；`v-if` vs `v-show` |
| 工程意识 | 15 | 是否复用已有工具（request / dict / Pagination）；改动是否影响其它页面 |

每题题面里有「验收清单」，勾完再交。评审时我会重点看你**没做到的那几条**和**打算怎么改**。

---

## 6. 约定（避免你猜）

- **枚举值就是中文**：`已完成`、`未收款`——真实项目里通常是数字码 + 字典表，这里简化成中文，方便肉眼对数据。
- **金额**：后端 `BigDecimal`，JSON 里是数字；前端展示统一千分位 + 2 位小数，单位「元」。
- **日期**：`yyyy-MM-dd` 字符串传输，`LocalDate` 落地，时区 `Asia/Shanghai`。
- **分页参数**：`pageNum` 从 1 开始，`pageSize` 默认 10、上限 200。
- **错误处理**：后端业务错误统一 `code=500` + 中文 `msg`，HTTP 状态仍是 200（若依风格），所以前端要判 `code` 而不只是看 HTTP 状态。
- **实现说明**：题面与验收锚点保留在 `questions/01/<题目>/README.md` 中；本次完成的取舍记录在第 8 节。

---

## 7. 常被问到的几个点

**Q：页面打开图表是空的、分页也不见？**
A：V20 / V08 已实现；如果 Docker 环境仍是旧页面，请执行 `cd docker && docker compose up -d --build frontend` 重新构建并强制刷新浏览器。

**Q：我能直接改后端吗？**
A：可以。后端是完整实现，但题目只考前端；如果你想加接口（比如 V22 改成后端导出），把改动说明写进 README 一起交。

**Q：check-todos.sh 显示"完成"但页面还是不对？**
A：它只检查 `TODO Vxx` 注释有没有被删。真正的验收看各题 `README.md` 的自查锚点和自己的验收清单（公共口径见 `questions/self-check.md`）。

**Q：数据被我改乱了怎么办？**
A：`cd docker && docker compose down -v && docker compose up -d --build`，一分钟回到初始状态。

**Q：我能加依赖吗（比如 dayjs、xlsx）？**
A：能，但先想清楚是不是 10 行代码能解决。题库故意只给 Element Plus + ECharts，训练的是"用现有工具解决问题"。

---

## 8. 本次答题实现说明

- **V01 数字格式化**：`displayValue` 用 `Intl.NumberFormat('zh-CN')` 按 `precision` 输出千分位；`null` / `undefined` / `''` / `NaN` 回退为 `--`。
- **V07 手机号校验**：新增客户或改动手机号时必须符合 `/^1[3-9]\d{9}$/`；种子数据里的历史手机号是 10 位，编辑旧客户且未改动手机号时放行，避免「只改业务员」被历史数据卡住。生产环境应清洗历史数据。
- **V08 分页组件**：`total > 0` 时始终显示分页条，不在 `total <= limit` 时隐藏；这样「每页条数」选择器始终可达，不用先翻页再切换条数。
- **V11 401 跳转**：在 `request.js` 中用 `window.location.hash = '#/login'` 跳登录，避免 `request.js` 与 `router` 模块循环依赖；同时清除 token 并提示登录过期。其余错误统一 `ElMessage.error` 后继续 reject。
- **V17 字典映射**：按 `DICTS[name]` 用严格 `===` 查找（客户状态后端返回数字 `1/0`）；找不到时 `labelOf` 回退原值、`typeOf` 回退 `info`。
- **V19 防抖**：输入关键词后 300ms 防抖再查询；点击查询/重置/清空仍立即发送请求。
- **V22 导出 CSV**：导出**当前页**数据（与页面表格一致，不额外请求接口），8 列、行数等于当前页行数；文件名 `应收账龄_YYYY-MM-DD.csv`，带 UTF-8 BOM 和 `\r\n` 行分隔。导出全部需要额外请求且后端 `pageSize` 上限为 200，练习场景不采用。
- **V24 页面缓存**：`Customer` / `SalesOrder` / `WorkOrder` 三个列表页开启 `keep-alive`，保留页码与查询条件；销售订单列表只在从订单详情返回时刷新，其他菜单切换不重复请求；新增/编辑/删除/报工等数据变更由页面自身刷新；详情页不缓存。
