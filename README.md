# 钉钉文档转Markdown工具

将钉钉在线文档转换为本地Markdown文件的工具，支持命令行和服务两种运行模式。

## 功能特性

- 支持钉钉开放平台API获取文档内容
- 转换为标准Markdown格式
- 支持标题、段落、列表、表格、代码块、图片等常见元素
- 图片处理支持三种模式：下载本地、保留URL、Base64嵌入
- 提供命令行和Web服务两种运行模式

## 快速开始

### 环境要求

- Java 17+
- Maven 3.6+

### 配置钉钉应用

1. 登录 [钉钉开放平台](https://open-dev.dingtalk.com)
2. 创建企业内部应用，获取 AppKey 和 AppSecret
3. 申请文档相关权限

### 编译

```bash
mvn clean package -DskipTests
```

### 命令行模式

```bash
# 设置环境变量
export DINGTALK_APP_KEY=your-app-key
export DINGTALK_APP_SECRET=your-app-secret

# 运行转换
java -jar target/dingding2md-1.0.0-SNAPSHOT.jar --url "https://xxx.dingtalk.com/xxx" -o ./output
```

### 服务模式

```bash
# 启动服务
java -jar target/dingding2md-1.0.0-SNAPSHOT.jar --spring.profiles.active=server

# 访问 Web 界面
open http://localhost:8080
```

## API接口

### 转换文档

```bash
POST /api/convert
Content-Type: application/json

{
  "docUrl": "https://xxx.dingtalk.com/xxx",
  "docId": "可选，优先使用docUrl"
}
```

响应：
```json
{
  "success": true,
  "markdown": "# 标题\n内容...",
  "fileName": "document.md"
}
```

### 下载文件

```bash
POST /api/convert/download
Content-Type: application/json

{
  "docUrl": "https://xxx.dingtalk.com/xxx"
}
```

## 配置说明

```yaml
dingtalk:
  app-key: ${DINGTALK_APP_KEY:}
  app-secret: ${DINGTALK_APP_SECRET:}
  api:
    base-url: https://oapi.dingtalk.com
    timeout: 30000

app:
  mode: server  # server 或 cli
  output:
    path: ./output
  image-handling: DOWNLOAD  # DOWNLOAD | KEEP_URL | BASE64
```

### 图片处理模式

| 模式 | 说明 |
|------|------|
| DOWNLOAD | 下载图片到本地images目录 |
| KEEP_URL | 保留钉钉原图链接 |
| BASE64 | 转换为Base64内嵌 |

## 项目结构

```
src/main/java/com/dingding2md/
├── Dingding2mdApplication.java  # 主入口
├── client/                      # 钉钉API客户端
├── config/                      # 配置类
├── controller/                  # HTTP控制器
├── converter/                   # Markdown转换器
├── cli/                         # 命令行支持
├── model/                       # 数据模型
└── service/                     # 业务服务
```

## 许可证

MIT License