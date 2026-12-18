# SlotLock (GTNH 2.9.3)

面向 Minecraft 1.7.10 / **GT: New Horizons 2.9.3** 的极简纯客户端物品栏锁定 Mod，用于一键锁定快捷栏与副手槽位，防止误丢弃、误点击、误交换或被整理模组打乱布局。

> **说明**：本项目的设计、代码实现、Mixin 适配、单元测试、构建与文档**全权由 Antigravity 和 Gemini 完成**。

---

## 功能特性

- **独立锁定**：支持分别锁定/解锁**快捷栏（1–9 格）**与**副手槽位（Backhand）**。
- **全场景防误操作**：
  - 拦截主画面丢弃物品（`Q` / `Ctrl+Q`）。
  - 拦截背包与容器 GUI 中的点击、Shift 移动、拖拽、数字键（`1–9`）交换，以及双击同类物品收集。
  - 拦截 **Backhand** 主副手交换快捷键（快捷栏或副手任意一方锁定时生效）。
  - 拦截 **InventoryBogoSorter** 的排序、快捷移动/丢弃以及快捷栏轮换（Hotbar Swap）。
- **状态持久化**：锁定状态自动保存至 `config/slotlock.properties`，重启游戏后自动继承上次的锁定状态。
- **纯客户端运行**：无需服务端安装（`acceptableRemoteVersions = "*"`），联机服务器开箱即用。
- **软依赖兼容**：自动检测 `backhand`、`gtnhlib`、`bogosorter` 是否存在，未安装时不影响正常启动与使用。

---

## 操作文档

### 1. 适配版本与安装

- **适配版本**：**仅测试适配 GTNH 2.9.3**（Minecraft 1.7.10，Forge `10.13.4.1614`，需包含 UniMixins；其他版本或整合包暂未测试，不保证兼容）。
- **安装方式**：将构建产出的 `slotlock-<version>.jar`（例如 `slotlock-1.1.0.jar`，位于 `build/libs/` 或 GitHub Releases）放入客户端的 `mods/` 目录即可，服务端无需安装。

### 2. 默认按键与使用方式

可在游戏内 `选项 -> 控制 -> 物品栏锁定 (Slot Lock)` 中自定义快捷键：

| 功能 | 默认按键 | 说明 |
| --- | --- | --- |
| 锁定 / 解锁快捷栏 | `[`（左方括号） | 锁定后保护快捷栏第 1–9 格（索引 `0–8`） |
| 锁定 / 解锁副手 | `]`（右方括号） | 锁定后保护 Backhand 副手槽位 |

使用注意事项：
1. 快捷键仅在**游戏主界面（未打开背包/容器 GUI）**时触发，切换状态后会在聊天栏提示当前状态（内置简体中文与英文语言文件）。
2. 锁定状态会自动保存在游戏目录的 `config/slotlock.properties` 中，每次切换时实时写入，重启游戏后自动恢复上次的锁定记录。
3. 快捷栏与副手只要有任意一方处于锁定状态，Backhand 的主副手交换键都会被拦截，防止锁定物品被换出。

### 3. 从源码构建与测试

```bash
# 运行单元测试
./gradlew test

# 构建 Mod JAR（产物位于 build/libs/slotlock-<version>.jar）
./gradlew build
```

---

## 实现原理

SlotLock 采用 **纯客户端状态管理 + Early/Late 分层 Mixin 拦截** 的架构，依赖 GTNHMixins 在客户端侧精准拦截所有会修改锁定槽位的入口：

```text
com.slotlock
├── SlotLockMod.java                  # Forge Mod 入口，仅在客户端初始化
├── SlotLockState.java                # 核心锁定状态与槽位/操作拦截规则
├── SlotLockConfig.java               # 锁定状态持久化（读写 config/slotlock.properties）
├── SlotLockLateMixins.java           # Late Mixin 注册器（按已加载 Mod 动态启用）
├── client/SlotLockClient.java        # 快捷键注册、输入监听与聊天栏状态提示
├── compat/BackhandBridge.java        # Backhand 软依赖桥接（延迟类加载）
├── coremod/SlotLockLoadingPlugin.java# FML Coremod 与 Early Mixin 注册器
└── mixins/
    ├── early/                        # 原版 Minecraft 客户端拦截
    │   ├── GuiContainerAccessor.java
    │   ├── MixinEntityClientPlayerMP.java
    │   └── MixinPlayerControllerMP.java
    └── late/                         # 第三方 Mod 兼容拦截
        ├── MixinSyncedKeybind.java
        ├── MixinBogoSorterClient.java
        ├── MixinBogoSorterShortcut.java
        └── MixinBogoSorterNetwork.java
```

### 1. 状态与统一拦截判定（`SlotLockState` + `SlotLockConfig`）

- `SlotLockState` 维护 `hotbarLocked` 与 `offhandLocked` 两个独立开关。
- `SlotLockConfig` 在客户端启动（`FMLPreInitializationEvent`）时读取 `config/slotlock.properties` 恢复上次状态，并在每次按键切换锁定时通过临时文件原子替换写回磁盘，避免异常退出导致配置损坏。
- `isSlotLocked(player, slot)`：判定某个容器 `Slot` 是否属于玩家快捷栏（`slot.inventory == player.inventory` 且 `slotIndex ∈ [0, 8]`）或 Backhand 副手槽位。
- `isWindowClickBlocked(player, container, slotId, mouseButton, mode)`：集中处理容器交互边界：
  - **数字键交换（`mode == 2`）**：快捷栏锁定时拦截 `1–9` 键将物品与快捷栏互换。
  - **直接槽位操作**：拦截对锁定槽位的点击、Shift 转移、拖拽、丢弃等。
  - **双击收集（`mode == 6`）**：当光标持有未满堆叠物品且锁定槽位中存在可堆叠的同类物品时拦截，避免物品被双击吸走。

### 2. Early Mixin：拦截原版交互

由 `SlotLockLoadingPlugin`（实现 `IFMLLoadingPlugin` 与 `IEarlyMixinLoader`）在客户端启动早期注入：

- **`MixinPlayerControllerMP`**：注入 `PlayerControllerMP#windowClick` 头部（`@At("HEAD")`），若 `SlotLockState.isWindowClickBlocked(...)` 为真，直接取消并返回 `null`，从客户端源头阻止发送容器点击包。
- **`MixinEntityClientPlayerMP`**：注入 `EntityClientPlayerMP#dropOneItem` 头部，当当前手持槽位或副手处于锁定状态时取消丢弃操作。
- **`GuiContainerAccessor`**：通过 `@Accessor("theSlot")` 暴露当前鼠标悬停的 `Slot`，供 BogoSorter 快捷键拦截使用。

### 3. Late Mixin：按需兼容 GTNH 模组

由 `SlotLockLateMixins`（`@LateMixin` + `ILateMixinLoader`）在检测到对应 Mod 存在时动态加载：

- **Backhand + GTNHLib 兼容**：
  - `MixinSyncedKeybind`：使用 `@Redirect` 拦截 `SyncedKeybind#onClientTick` 中对 `KeyBinding#getIsKeyPressed()` 的调用；当按键描述为 `backhand.swap_offhand` 且快捷栏或副手被锁定时强制返回 `false`。
  - `BackhandBridge`：通过静态内部类 `Impl` 延迟引用 `BackhandUtils` 与 `BackhandSlot`，确保未安装 Backhand 时不会触发 `NoClassDefFoundError`。
- **InventoryBogoSorter 兼容**：
  - `MixinBogoSorterClient`：拦截 `ClientEventHandler#doSort`，若目标槽位已锁定或目标分组为快捷栏（`group.isHotbar()`），则取消排序。
  - `MixinBogoSorterShortcut`：拦截 `ShortcutHandler` 的 `moveSingleItem`、`moveAllItems` 与 `dropItems`，通过 `GuiContainerAccessor` 检查鼠标悬停槽位，若已锁定则取消操作。
  - `MixinBogoSorterNetwork`：拦截 `NetworkHandler#sendToServer`，快捷栏锁定时直接取消 `CHotbarSwap` 网络包发送。

### 4. 自动化测试

- `src/test/java/com/slotlock/SlotLockStateTest.java`：使用 JUnit 4 覆盖独立开关切换、快捷栏 `0–8` 与副手索引边界、主副手交换拦截以及丢弃拦截逻辑。
- `src/test/java/com/slotlock/SlotLockConfigTest.java`：覆盖缺失文件重置、持久化读写与异常配置容错逻辑。

---

## 更新日志

详见 [CHANGELOG.md](CHANGELOG.md)。

---

## 致谢与声明

- **作者 / 维护**：YuraTokiHa
- **开发与文档**：本项目全权由 **Antigravity** 和 **Gemini** 完成。
- **构建模板**：基于 GTNewHorizons `ExampleMod1.7.10` 构建体系。
- **许可证**：MIT License（详见 [LICENSE](LICENSE)）。
