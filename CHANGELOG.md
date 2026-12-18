# Changelog

本项目的所有重要更新都将记录在此文件中。

## [1.1.0] - 2026-12-18

### 新增
- **锁定状态持久化**：新增 `SlotLockConfig`，自动将快捷栏与副手的锁定状态保存至 `config/slotlock.properties`。
  - 每次按键切换锁定时通过临时文件原子替换实时写入，防止异常退出导致配置文件损坏。
  - 每次重启游戏时在客户端 `FMLPreInitializationEvent` 自动读取并继承上次退出时的锁定记录。
- **单元测试**：新增 `SlotLockConfigTest`，覆盖配置文件缺失重置、四种开关组合读写持久化、以及异常配置值容错。

### 文档
- 更新 `README.md`，补充持久化机制说明与操作注意事项。

---

## [1.0.0] - 2026-12-18

### 新增
- 初始版本发布，面向 Minecraft 1.7.10 / **GTNH 2.9.3**（纯客户端 Mod）。
- 支持使用 `[` 与 `]` 分别锁定/解锁快捷栏（1–9 格）和副手（Backhand），并在聊天栏输出中/英文提示。
- Early Mixin 拦截原版容器点击、数字键交换、双击收集与丢弃（`Q` / `Ctrl+Q`）。
- Late Mixin 按需兼容 Backhand + GTNHLib（拦截主副手交换）与 InventoryBogoSorter（拦截排序、快捷移动/丢弃与快捷栏轮换）。
- 新增 `README.md` 操作文档与实现原理说明。
