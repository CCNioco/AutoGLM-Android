# AutoGLM Android

基于智谱 AI GLM 模型的 Android 手机自动化助手，通过屏幕截图理解与无障碍服务实现智能任务执行。

## 项目简介

AutoGLM Android 是一个运行在 Android 手机上的智能自动化应用，能够理解用户的自然语言指令，自动完成各种手机操作任务。

**参考项目：** [智谱 AutoGLM-Phone](https://github.com/zhipuai/AutoGLM)

## 功能特性

- 🤖 **自然语言控制** - 用日常语言描述任务，AI 自动理解并执行
- 📱 **屏幕理解** - 通过视觉语言模型理解当前屏幕内容
- 👆 **智能操作** - 自动执行点击、滑动、输入等操作
- 💾 **历史记忆** - 保存对话历史，模型具备上下文理解能力
- 🔄 **后台运行** - 前台服务保证任务稳定执行

## 支持的操作

| 操作 | 说明 |
|------|------|
| `Tap` | 点击屏幕指定位置 |
| `Swipe` | 滑动手势 |
| `Type` | 在输入框中输入文本 |
| `Long Press` | 长按操作 |
| `Double Tap` | 双击操作 |
| `Back` | 返回上一页 |
| `Home` | 返回桌面 |
| `Wait` | 等待页面加载 |
| `Launch` | 打开应用 |

## 使用实例


### 示例 1：懂车帝选车
```
用户：打开懂车帝搜索20万左右销量最好的SUV
```
<div style="display: flex; gap: 8px;">
  <img src="./Screenshots/1.1.png" style="width: 32%;" alt="1.1">
  <img src="./Screenshots/1.2.png" style="width: 32%;" alt="1.2">
  <img src="./Screenshots/1.3.png" style="width: 32%;" alt="1.3">
</div>

### 示例 2：搜热榜
```
用户：打开今日头条搜索今日热榜
```
<div style="display: flex; gap: 8px;">
  <img src="./Screenshots/2.1.png" style="width: 32%;" alt="2.1">
  <img src="./Screenshots/2.2.png" style="width: 32%;" alt="2.2">
  <img src="./Screenshots/2.3.png" style="width: 32%;" alt="2.3">
</div>

## 安装使用

### 环境要求

- Android 7.0 及以上
- 需要开启无障碍服务权限
- 需要授权屏幕截图权限
- 需要 GLM API Key

### 安装步骤

1. 克隆项目
```bash
git clone https://github.com/CCNioco/AutoGLM-Android.git
```

2. 在 Android Studio 中打开项目

3. 配置 API Key
   - 运行应用后点击设置按钮
   - 输入你的 GLM API Key（可在 [智谱开放平台](https://open.bigmodel.cn/) 获取）

4. 开启必要权限
   - 无障碍服务
   - 悬浮窗权限
   - 忽略电池优化
   - 屏幕截图权限

### 构建 APK

```bash
./gradlew assembleRelease
```

## 技术架构

```
┌─────────────────────────────────────────────────┐
│                   MainActivity                    │
│              (用户界面 & 任务调度)                  │
└─────────────────────────────────────────────────┘
                        │
        ┌───────────────┼───────────────┐
        ▼               ▼               ▼
┌───────────────┐ ┌───────────────┐ ┌───────────────┐
│ ScreenCapture │ │   GLMClient   │ │   SQLite      │
│  (屏幕截图)    │ │  (API 调用)   │ │  (历史记录)   │
└───────────────┘ └───────────────┘ └───────────────┘
        │               │
        │               ▼
        │    ┌───────────────────┐
        │    │  GLM Vision API   │
        │    │  (视觉语言模型)    │
        │    └───────────────────┘
        │               │
        ▼               ▼
┌─────────────────────────────────────────────────┐
│           AutoAccessibilityService               │
│         (无障碍服务 - 执行操作)                    │
└─────────────────────────────────────────────────┘
```

### 核心组件

- **ScreenCapture** - 通过 MediaProjection API 实现屏幕截图
- **GLMClient** - 调用智谱 GLM 视觉语言模型 API
- **AutoAccessibilityService** - 通过无障碍服务执行点击、滑动等操作
- **HistoryDatabase** - SQLite 存储对话历史，支持上下文记忆

### 工作流程

1. 用户输入任务指令
2. 截取当前屏幕
3. 将截图 + 任务 + 历史记录发送给 GLM 模型
4. 模型返回操作指令
5. 通过无障碍服务执行操作
6. 循环执行直到任务完成

## 项目结构

```
app/src/main/java/com/example/autoglm/
├── MainActivity.java          # 主界面
├── GLMClient.java             # GLM API 客户端
├── ScreenCapture.java         # 屏幕截图
├── AutoAccessibilityService.java  # 无障碍服务
├── CaptureForegroundService.java  # 前台服务
├── ChatMessage.java           # 消息数据类
├── ChatAdapter.java           # 聊天列表适配器
├── HistoryDatabase.java       # 历史记录数据库
└── Constants.java             # 常量定义
```

## API 说明

本项目使用智谱 AI 的 GLM 视觉语言模型：

- **模型名称：** `autoglm-phone`
- **API 文档：** [智谱开放平台](https://open.bigmodel.cn/dev/api)

## 致谢

- 本项目参考了 [智谱 AutoGLM-Phone](https://github.com/zhipuai/AutoGLM) 的设计思路和 Prompt 模板
- 感谢智谱 AI 提供的 GLM 视觉语言模型 API

## License

MIT License

Copyright (c) 2024

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
