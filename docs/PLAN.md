# 钉钉文档转Markdown工具开发计划

## 项目概述

开发一个将钉钉在线文档转换为本地Markdown文件的工具，使用Java + Spring Boot开发，支持命令行和服务两种运行模式。

## 技术选型

| 组件 | 技术方案 |
|------|----------|
| Java版本 | Java 17+ (LTS) |
| 构建工具 | Maven |
| 框架 | Spring Boot 3.x |
| Web框架 | Spring MVC (REST API) |
| 模板引擎 | Thymeleaf (Web界面) |
| HTTP客户端 | RestTemplate / WebClient |
| JSON处理 | Jackson |
| CLI解析 | Picocli |
| 配置管理 | Spring Boot Configuration |

## 项目结构

```
my-java-dingding2md/
├── pom.xml
├── README.md
├── src/
│   ├── main/
│   │   ├── java/com/dingding2md/
│   │   │   ├── Dingding2mdApplication.java    # 主入口
│   │   │   ├── config/                        # 配置类
│   │   │   │   ├── DingTalkConfig.java        # 钉钉API配置
│   │   │   │   └── AppConfig.java             # 应用配置
│   │   │   ├── client/                         # API客户端
│   │   │   │   └── DingTalkClient.java        # 钉钉API调用
│   │   │   ├── converter/                      # 转换器
│   │   │   │   ├── DocumentConverter.java     # 文档转换接口
│   │   │   │   └── MarkdownConverter.java     # Markdown转换实现
│   │   │   ├── service/                        # 业务服务
│   │   │   │   └── DocumentService.java       # 文档处理服务
│   │   │   ├── controller/                    # HTTP接口
│   │   │   │   ├── ApiController.java         # REST API
│   │   │   │   └── WebController.java          # Web页面
│   │   │   ├── cli/                           # 命令行
│   │   │   │   └── CliRunner.java             # CLI入口
│   │   │   └── model/                         # 数据模型
│   │   │       ├── DingTalkToken.java
│   │   │       ├── DingTalkDocument.java
│   │   │       └── ConvertResult.java
│   │   └── resources/
│   │       ├── application.yml                # 主配置
│   │       ├── application-cli.yml            # CLI模式配置
│   │       ├── application-server.yml         # 服务模式配置
│   │       └── templates/                     # Web模板
│   │           ├── index.html
│   │           └── result.html
│   └── test/                                  # 测试代码
└── docs/                                      # 文档
    └── API.md
```

## 钉钉开放平台应用配置指南

### 创建应用步骤
1. 登录 [钉钉开放平台](https://open-dev.dingtalk.com)
2. 进入「应用开发」→「企业内部开发」
3. 点击「创建应用」，选择「H5微应用」
4. 填写应用信息，获取 **AppKey** 和 **AppSecret**
5. 配置权限：需要申请「文档」相关权限
   - `dingtalk:doc:read` - 读取文档内容
   - `dingtalk:doc:list` - 获取文档列表
6. 配置IP白名单（服务运行的服务器IP）

### 权限说明
- 部分权限需要管理员审批
- 建议在企业内网环境测试

## 功能模块

### 1. 钉钉API客户端模块
- OAuth2认证获取access_token
- 获取文档列表
- 获取文档详情内容

### 2. 文档转换模块
- 解析钉钉文档JSON结构
- 转换为Markdown格式
- 支持常见元素：标题、段落、列表、表格、代码块、图片、链接等

### 3. 命令行模式
- 支持参数：文档URL/ID、输出路径、配置文件
- 使用Picocli实现命令解析
- 示例：`java -jar dingding2md.jar --url <doc_url> --output ./output`

### 4. 服务模式
- REST API：POST /api/convert
- Web界面：上传文档URL，下载转换结果
- 支持批量转换

## 开发阶段

### 阶段1：项目初始化 (预计工作量：小)
1. 创建Maven项目结构
2. 配置pom.xml依赖
3. 编写基础配置文件
4. 创建主启动类

### 阶段2：钉钉API集成 (预计工作量：中)
1. 实现OAuth2认证
2. 实现文档内容获取API
3. 处理API响应和错误
4. 编写单元测试

### 阶段3：Markdown转换器 (预计工作量：中)
1. 分析钉钉文档JSON结构
2. 实现各元素转换逻辑
3. 处理特殊格式（表格、代码块）
4. **图片处理（可配置）**：
   - `DOWNLOAD`：下载图片到本地images目录，使用相对路径引用
   - `KEEP_URL`：保留钉钉原图链接，不下载
   - `BASE64`：转换为Base64内嵌（小图片适用）
5. 配置项：`app.image-handling=DOWNLOAD|KEEP_URL|BASE64`

### 阶段4：命令行模式 (预计工作量：小)
1. 使用Picocli实现CLI
2. 参数解析和验证
3. 输出格式化
4. 错误处理

### 阶段5：服务模式 (预计工作量：中)
1. 实现REST API接口
2. 实现Web界面
3. 添加文件下载功能
4. 错误处理和日志

### 阶段6：测试与文档 (预计工作量：小)
1. 单元测试
2. 集成测试
3. README文档
4. API文档

## API设计

### REST API

```
POST /api/convert
请求体：
{
  "docUrl": "https://xxx.dingtalk.com/xxx",
  "docId": "可选，优先使用docUrl",
  "options": {
    "downloadImages": true,
    "outputFormat": "markdown"
  }
}

响应：
{
  "success": true,
  "data": {
    "markdown": "# 标题\n内容...",
    "fileName": "document.md"
  }
}
```

### CLI命令

```bash
# 基本用法
java -jar dingding2md.jar --url <doc_url> -o ./output

# 指定配置文件
java -jar dingding2md.jar --url <doc_url> -c config.yml

# 服务模式
java -jar dingding2md.jar --server --port 8080
```

## 配置设计

```yaml
# application.yml
dingtalk:
  app-key: your-app-key
  app-secret: your-app-secret
  api:
    base-url: https://oapi.dingtalk.com
    timeout: 30000

app:
  mode: server  # server 或 cli
  output:
    path: ./output
  image-handling: DOWNLOAD  # DOWNLOAD | KEEP_URL | BASE64
  server:
    port: 8080
```

## 验证方式

1. **单元测试**：使用JUnit 5 + Mockito测试各模块
2. **集成测试**：测试API调用和转换流程
3. **手动验证**：
   - CLI模式：运行jar包转换测试文档
   - 服务模式：启动服务，通过Web界面和API测试

## 注意事项

1. 钉钉API需要在开放平台创建应用并获取授权
2. 文档访问需要相应的权限配置
3. 建议使用配置文件管理敏感信息（appKey/appSecret）
4. 考虑API调用频率限制