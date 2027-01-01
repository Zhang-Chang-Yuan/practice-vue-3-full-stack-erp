# V18 Pinia 用户状态

> 期：`01` ｜ 出题范围：`questions/L4-composition-state.md` ｜ [返回题目索引](../../index.md)

**文件**：`src/store/modules/user.js`（TODO V18-1 ~ V18-3）

**业务背景**
现在登录只是「调接口 → 弹一句成功」，token 没落盘，刷新就丢；顶栏永远显示「访客」；「退出登录」点了没用。
另外按钮权限需要按角色判断，先把 `hasPermi` 定下来。

**需求**
1. **V18-1 `login(form)`**：`await loginApi(form)` 成功后把 `token / nickname / role` 写入 `state` 和 localStorage（`setToken / setNickname / setRole`）。
2. **V18-2 `logout()`**：清空 `state`、`removeToken()`、清昵称与角色，然后 `router.push('/login')`。
3. **V18-3 `hasPermi(perm)`**：按角色返回布尔：
   | 角色 | 拥有权限 |
   |---|---|
   | `admin` | 全部 |
   | `sales` | `erp:customer:add` |
   | `finance` | `fi:invoice:export` |
   | `planner` | `mes:workOrder:report` |

**提示**
- `login` 的返回值是 `{ code, msg, data: { token, nickname, role } }`，赋值时注意层级。
- `code !== 200` 应该抛错（`throw new Error(res.msg)`），让登录页 catch 到并提示。
- `logout` 里拿 router 用 `import router from '@/router'`（store 里动态 import 也行，避免循环依赖）。
- `hasPermi` 目前返回 `true` 是为了让页面先跑起来；V23 的指令会调它。

**验收清单**
- [ ] 用 `wangfang / 123456` 登录 → 顶栏显示「王芳（销售）」
- [ ] F5 刷新后顶栏还是「王芳（销售）」，不用重新登录
- [ ] Application → Local Storage 里能看到 `erp-practice-token / -nickname / -role`
- [ ] 点「退出登录」→ 回到登录页，localStorage 清空
- [ ] 控制台 `useUserStore().hasPermi('erp:customer:add')` 在 sales 下为 true、finance 下为 false

**自查锚点**：4 个演示账号 admin/admin123、wangfang/123456、lichen/123456、zhaolei/123456；登录返回的 token 是 32 位 UUID。
