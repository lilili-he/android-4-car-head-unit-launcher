# Android 4.0+ 车机桌面 LiteCar

一个为老款安卓车机设计的轻量开源桌面，支持 **Android 4.0（API 14）及以上**。界面采用横屏、大按钮、大字体，适合 800×480、1024×600、1280×720 等常见车机分辨率。

![LiteCar 界面预览](docs/preview.png)

## 功能

- 可设为系统默认桌面（HOME Launcher）
- 大号时钟和日期
- GPS 车速显示（km/h，无 GPS 或未授权时显示 `--`）
- 导航、音乐、电话快捷入口
- 全部应用大图标列表
- 日间 / 夜间主题
- 应用内亮度调节
- 不需要 Google Play 服务
- 不需要联网，不收集用户数据
- 无第三方运行库，适合低内存老车机

## 兼容性

| 项目 | 要求 |
|---|---|
| 最低系统 | Android 4.0 / API 14 |
| 推荐系统 | Android 4.4 及以上 |
| 屏幕 | 横屏触摸屏 |
| 网络 | 不需要 |
| Root | 不需要 |

注意：不同车机厂商对默认桌面、GPS、电话和导航 Intent 的支持不同。安装前请保留原桌面，不要直接卸载系统桌面。

## 安装

1. 下载 Release 中的 APK，或按下方方法自行构建。
2. 复制到 U 盘，在车机文件管理器中打开安装。
3. 首次按 Home 键时选择 **LiteCar 车机桌面**，并设为始终使用。
4. 如需 GPS 车速，允许定位权限并确认车机 GPS 天线正常。

## 构建

项目刻意保持零第三方依赖。可用 Android Studio 导入，或在安装 JDK 与 Android SDK Build Tools 后运行：

```bash
./scripts/build-apk.sh
```

脚本会生成调试签名 APK 到 `dist/LiteCar-debug.apk`。正式分发前应改用自己的发布签名。

## 设计参考

开发前调研了 GitHub 上的开源车机桌面，包括：

- [Dashline](https://github.com/metehankaygsz/dashline)：GPL-3.0，最低 Android 4.4，功能完整。
- [Kesh Car Launcher](https://github.com/Kesh-2k/kesh-car-launcher)：MIT，最低 Android 7.0。
- [OpenLauncher](https://github.com/dw2lam/openlauncher)：面向后装车机，但仓库未声明许可证，因此未复制其代码。

LiteCar 为独立实现的轻量版本，目标是把最低系统降到 Android 4.0，并减少老设备负担。

## 安全提醒

驾驶时不要操作屏幕。车速仅供参考，不能替代车辆仪表。安装第三方 APK 前请核对来源和签名。

## License

MIT
