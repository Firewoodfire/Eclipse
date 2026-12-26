# Eclipse（日食）

Eclipse 是面向特定设备与内核配置的临时 KernelSU 启动和诊断工具。应用通过 Shizuku 部署并运行内置的 timer13 payload；它不是通用 root 工具，设备或内核 profile 匹配也不代表提权已经成功。

## 功能

- 一键流程：检查环境、释放 timer13、尝试执行 KernelSU late-load 注入
- 设备与内核信息展示，自动识别已安装的 Root 管理器
- 高级诊断：ids / leak 检查，以及独立的默认链 root shell 路径
- 运行日志、历史结果与日志导出
- 外观设置：明暗模式、强调色、半透明效果和自定义背景
- 从 GitHub Release 检查版本，并查看发布说明或获取 APK

## 适配说明

timer13 内含多个内核 profile，具体结果取决于设备型号、系统版本和内核 build。v1.3.8 为 OPPO Find X9s Pro（PME110）增加了针对 ColorOS 17.0.2.300、内核标识 gb1d12d482d76 的测试性参数调整。该配置尚未完成真机提权验证，不应据此视为已确认支持。

## 构建

需要 JDK 21、Android SDK 37，并已安装本地依赖（`coui` 相关库）。

```bash
./gradlew :app:assembleRelease
```

签名文件 `keystore/eclipse.jks` 不入库，本地存在时自动用于签名，缺失时输出未签名包。

## 声明

本项目仅供学习与技术研究，请勿用于非法用途。
