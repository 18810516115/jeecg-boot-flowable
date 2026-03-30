---
name: "git-commit"
description: "分析git变更内容并生成对应的commit信息。当用户需要提交代码变更时调用。"
---

# Git Commit Skill

## 功能描述

该技能帮助用户分析git仓库中的变更内容，并根据变更自动生成符合规范的commit信息。

## 工作流程

1. 检查当前git仓库状态
2. 分析变更的文件和内容
3. 根据变更类型和内容生成commit信息
4. 执行git commit命令

## 执行步骤

### 1. 检查git状态

首先，技能会执行 `git status` 命令来查看当前仓库的变更状态。

### 2. 分析变更内容

- 识别修改、新增和删除的文件
- 分析文件变更的具体内容
- 确定变更的类型（如功能添加、bug修复、文档更新等）

### 3. 生成commit信息

根据分析结果，生成符合以下格式的commit信息：

```
<type>(<scope>): <subject>

<body>

<footer>
```

其中：
- `type`：变更类型（feat、fix、docs、style、refactor、test、chore）
- `scope`：变更范围（可选）
- `subject`：变更的简短描述
- `body`：变更的详细描述（可选）
- `footer`：相关issue或breaking changes（可选）

### 4. 执行commit

使用生成的commit信息执行 `git commit` 命令。

## 示例

### 输入

当用户需要提交代码变更时，调用此技能。

### 输出

```
正在分析git变更内容...

变更分析结果：
- 修改：src/main/java/com/example/Controller.java
- 新增：src/main/java/com/example/Service.java

生成的commit信息：
feat(controller): 添加新的服务接口

- 新增Service类实现
- 修改Controller添加新的API端点
- 完善相关文档

执行git commit...

Commit成功：feat(controller): 添加新的服务接口
```

## 注意事项

- 确保当前目录是git仓库
- 确保所有变更都已暂存（或使用 -a 选项）
- 如有特殊需求，用户可以手动修改生成的commit信息