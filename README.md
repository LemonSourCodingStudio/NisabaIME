# Nisaba 楔形文字输入法（Android）

这是一个可在 Android Studio 中构建的原生输入法原型，提供苏美尔语与阿卡德语拉丁转写候选。

## 当前版本
- Android IME（InputMethodService）
- QWERTY 手机键盘布局
- 苏美尔语 / 阿卡德语 / 全部候选过滤
- 拉丁转写匹配楔形文字 Unicode
- 长按 s/t/h/g 可选择 š/ṣ、ṭ、ḫ、ĝ
- 长按候选查看语言和释义
- 本地词表，不联网

## 构建 APK
1. 安装 Android Studio（建议最新稳定版）及 Android SDK 35。
2. 用 Android Studio 打开本项目根目录 `NisabaIME`。
3. 等待 Gradle Sync 完成。
4. 选择 Build > Build Bundle(s) / APK(s) > Build APK(s)。
5. APK 通常生成于 `app/build/outputs/apk/debug/app-debug.apk`。

也可在项目根目录执行：
`gradle assembleDebug`

## 在手机启用
1. 安装 APK。
2. 打开 Nisaba。
3. 点击“启用 Nisaba 输入法”，在系统设置中启用。
4. 点击“切换到 Nisaba”，或在任意输入框中通过系统键盘切换按钮选择 Nisaba。

## 重要说明
这是 V1.0 可运行原型，不是完整学术词典。内置词表仅用于验证输入流程，不能替代 ORACC、ePSD2、OGSL 等经过校勘的词表。不同 Android 设备的字体覆盖不同；如果系统字体不包含楔形文字字形，可能显示方框，需要安装/内置支持 Cuneiform 的字体并按其许可证分发。
