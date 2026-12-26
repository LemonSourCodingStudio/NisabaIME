# Nisaba 楔形文字输入法 1.1

Android 原生输入法原型，支持苏美尔语与阿卡德语的部分拉丁转写候选。

## V1.1 改进
- 增加 `en`、`ng`、`nge`、`nges` 等候选别名，以及 `sh`、`t` 等 ASCII 输入兼容项。
- 候选区改为可纵向滚动的多列候选面板。
- 修复 composing text 退格清除时残留首字母的问题。
- 增加 `ŋ` 等特殊字符的长按菜单入口。
- 根据 Android WindowInsets 为系统底部导航栏预留空间。
- Java/Kotlin 编译目标统一为 JVM 17。
- GitHub Actions 使用 android-actions/setup-android@v4。

## 构建
使用 Android Studio 打开项目，安装 Android SDK 35，然后运行 `gradle assembleDebug`，或通过 GitHub Actions 手动运行 `Build Nisaba APK` 工作流。

## 重要说明
内置词表是输入体验测试用的初始词表，不是经过完整校勘的苏美尔语/阿卡德语学术词典。楔形文字显示还取决于设备字体覆盖情况。`ng`、`nge` 等是便于 ASCII 键盘输入的别名，不代表所有学术转写体系都采用相同规则。
