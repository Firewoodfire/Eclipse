# Eclipse（日食）

一加 13 专用 KernelSU 临时 root 工具，基于 CVE-2026-98260 与 late-load 注入，界面使用 COUI（ColorOS 17 风格）组件库。

## 功能

- 首页一键启动：检查环境 → 释放 timer → 启动 KernelSU（带步骤进度条与确认弹窗）
- 设备信息卡与 Root 管理器自动识别
- 高级诊断：ids / leak 探测、默认链提权
- 运行日志页（独立悬浮球入口）与历史记录
- 关于页、设置页（搜索、深色模式、外观选项、强调色等）

## 构建

需要 JDK 21、Android SDK 37，并已安装本地依赖（`coui` 相关库）。

```bash
./gradlew :app:assembleRelease
```

签名文件 `keystore/eclipse.jks` 不入库，本地存在时自动用于签名，缺失时输出未签名包。

## 声明

本项目仅供学习与技术研究，请勿用于非法用途。
