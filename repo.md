# b549_pre

## Repo简介

这是一个基于Java的命令行Wordle游戏实现，支持普通模式和困难模式。

**项目名称**：Wordle Game - Wordle文字游戏

**主要功能**：
- 实现经典的Wordle游戏逻辑
- 支持普通模式和困难模式
- 从文件中读取有效单词列表
- 生成随机隐藏单词
- 处理用户输入和验证
- 显示游戏网格和键盘状态
- 颜色编码反馈（绿色=正确位置，黄色=错误位置，黑色=不存在）

**技术栈**：
- Java
- JUnit（用于单元测试）

**项目结构**：
- `src/main/java/Wordle.java` - 基础Wordle游戏类，包含游戏逻辑
- `src/main/java/HardWordle.java` - 扩展Wordle类，实现困难模式规则
- `src/test/java/WordleTest.java` - 单元测试类（待实现）
- `common.txt` - 包含所有可能的隐藏单词
- `valid_words.txt` - 包含所有有效的用户猜测单词
- `README.md` - 项目说明文档
- `Dockerfile` 和构建脚本 - Docker容器化支持

**核心功能**：
- `readWords(String filename)` - 从文件读取5字母单词列表
- `generateHiddenWord(ArrayList<String> wordList)` - 生成随机隐藏单词
- `userGuess()` - 处理用户输入和验证
- `updateKeyboard()` - 更新键盘显示状态
- `generateGrid()` - 生成游戏网格，比较用户猜测和隐藏单词
- `updateFoundLetters()` - 更新已找到的字母列表
- `hardModeRules()` - 验证困难模式规则（HardWordle类）

**困难模式规则**：
- 如果猜测中的字母在目标单词中，后续所有猜测必须包含该字母
- 如果猜测中的字母在目标单词中且位置正确，后续所有猜测必须在相同位置使用该字母

**当前状态**：
- 游戏功能完整实现
- 单元测试类存在但为空，需要添加测试方法

## 题目Prompt

add unit test methods to the WordleTest class to test the functionality of the Wordle and HardWordle classes.

## PR链接

https://github.com/1935Zz/b549_pre/pull/1
