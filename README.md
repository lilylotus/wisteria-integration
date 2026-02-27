
## git 使用说明

[git 教程](https://zj-git-guide.readthedocs.io/zh-cn/latest/get-started/%E8%8E%B7%E5%8F%96git%E4%BB%93%E5%BA%93/)

- git 初始化命令

```bash
# 全局变量
git config --global user.name user-name
git config --global user.email email-address

# 移除单个变量
git config --global --unset 属性名
# 移除所有变量
git config --global --unset-all 属性名

# git 有 3 个级别的配置文件，其优先级为local > global > system
# 1. local：本地文件存放在仓库中(.git/config) 只针对当前仓库
# 2. global：全局文件存放为 ~/.gitconfig 或 ~/.config/git/config 作用于当前用户的所有仓库
# 3. system：系统文件存放为 /etc/gitconfig 作用于系统的每个用户

```

- `.git/config`

```
[user]
  name = wisteria
  email = wisteria@nihility.cn
```

- git 分支说明

```
master/main          # 主分支，永远代表生产环境代码
develop              # 开发主分支，所有功能合并到此分支
release/x.y.z        # 发布分支，用于准备版本发布
hotfix/x.y.z+1       # 紧急修复分支，直接从master派生
feature/*            # 功能分支，开发新功能
```

- 拉取 git 仓库

```bash
# 拉取并指定分支
git clone --branch [标签名/分支名] [git地址]
```

- 标签

```bash
# 注解标签
git tag -a v1.1 -m "添加一个注解标签"

# 使用任何参数，直接添加标签名的就是命名标签
git tag v1.1

# 查看提交记录
git log --pretty=oneline

# 列出 4.x 版本
git tag -l 4.*

# 给已提交的打标签
git tag v0.3 0660c1108f969a -a -m "给过去提交记录打标签"

# 删除本地标签
git tag -d v1.1
Deleted tag 'v1.1' (was a92571f)

# 删除远程标签，删除版本v1.1
git push origin :refs/tags/v1.1

# 利用标签内容创建分支，并切换到分支
git checkout -b [分支名] [标签名]

```

- 分支合并

```bash
# 合并指定分支到当前分支
git merge 分支名

# 在分支合并出现冲突时可以使用命令回复到之前为合并状态
git merge --abort

# 删除指定分支
git branch -d 分支名

```

- 分支跟踪

```bash

# 设置本地分支想要跟踪的远程分支
$ git checkout -b [branch] [remotename]/[branch]

# 如果远程分支和本地分支一致，那么使用简易方式
$ git checkout --track [remotename]/[branch]
$ git checkout --track origin/feature

# 修改要跟踪的远程分支，使用参数 -u 或 --set-upstream-to
$ git branch -u [branch] [remotename]/[branch]
# 同样的分支名
$ git branch -u [remotename]/[branch]

# 删除远程分支
$ git push 远程仓库 --delete 远程分支名

```

- 拉取指定远程分支到本地

```bash
# 新建仓库
$ mkdir gitrepo
$ cd giterpo
$ git init

# 拉取远程指定分支
$ git remote add origin https://github.com/xxx/xxxx.github.com.git
$ git fetch origin dev

# 新建本地分支并关联到指定远程分支
$ git checkout -b dev origin/dev

```

- Angular提交信息规范

提交格式，每次提交必须包含页眉内容

```
<type>(<scope>): <subject>
<BLANK LINE>
<body>
<BLANK LINE>
<footer>
```

页眉的格式指定为提交类型(type)、作用域(scope，可选)和主题(subject)

1. `build`：对构建系统或者外部依赖项进行了修改
2. `ci`：对CI配置文件或脚本进行了修改
3. `docs`：对文档进行了修改
4. `feat`：增加新的特征 （常用）
5. `fix`：修复 `bug`（常用）
6. `pref`：提高性能的代码更改
7. `refactor`：既不是修复 `bug` 也不是添加特征的代码重构
8. `style`：不影响代码含义的修改，比如空格、格式化、缺失的分号等
9. `test`：增加确实的测试或者矫正已存在的测试

## Spring Boot 监控

`Spring Boot` 通过 `Micrometer` 与 `Actuator` 的深度集成，为开发者提供了开箱即用的指标采集能力，并能无缝对接 Prometheus 等主流监控后端。

`spring-boot-starter-actuator` 提供了 `/actuator/metrics`、`/actuator/prometheus` 等端点，用于对外暴露指标数据。

默认启用的关键端点：

- `/actuator/health`：健康检查
- `/actuator/info`：应用信息
- `/actuator/metrics`：指标列表与查询
- `/actuator/prometheus`：Prometheus 格式指标（需引入 micrometer-registry-prometheus）

