# AIGC Metadata Tool

一个用于给图片添加AIGC隐式元数据的Java命令行工具，符合 **GB 45438—2025** 标准要求。

## 功能特性

- ✅ 符合 GB 45438—2025 国家标准
- ✅ 支持 JPEG、PNG 等常见图片格式
- ✅ 自动生成符合规范的 ProduceID 和 PropagateID
- ✅ 通过配置文件管理 ContentProducer 和 ContentPropagator
- ✅ 原地修改图片，无需备份
- ✅ 自动覆盖已存在的 AIGC 元数据
- ✅ 命令行工具，使用简单

## 元数据标准

工具会在图片的 XMP 元数据中写入以下信息（命名空间：`Xmp.TC260.AIGC`）：

```json
{
  "Label": "1",
  "ContentProducer": "156520100000016BDWXYY0400000000",
  "ProduceID": "aigc_gen_20250129_a1b2c3d4",
  "ReservedCode1": "",
  "ContentPropagator": "156110100000057WMWB0300000000",
  "PropagateID": "aigc_prop_20250129_e5f6g7h8",
  "ReservedCode2": ""
}
```

### 字段说明

| 字段 | 说明 | 示例 |
|------|------|------|
| Label | AIGC标识，固定值 | "1" |
| ContentProducer | 内容生产者ID（可配置） | 156520100000016BDWXYY0400000000 |
| ProduceID | 生产ID（自动生成） | aigc_gen_20250129_a1b2c3d4 |
| ReservedCode1 | 预留字段 | "" |
| ContentPropagator | 内容传播者ID（可配置） | 156110100000057WMWB0300000000 |
| PropagateID | 传播ID（自动生成） | aigc_prop_20250129_e5f6g7h8 |
| ReservedCode2 | 预留字段 | "" |

### ID生成规则

ProduceID 和 PropagateID 采用以下格式：

```
[功能缩写]_[日期]_[随机序列号]
```

- **功能缩写**：可通过配置文件设置，默认为 `aigc_gen` 和 `aigc_prop`
- **日期**：格式为 `yyyyMMdd`，如 `20250129`
- **随机序列号**：8位UUID随机字符，如 `a1b2c3d4`

## 构建项目

### 前置要求

- JDK 8 或更高版本
- Maven 3.6 或更高版本

### 构建步骤

```bash
# 进入项目目录
cd aigc-metadata-tool

# 使用 Maven 构建
mvn clean package

# 构建成功后，可执行 JAR 文件位于：
# target/aigc-metadata-tool.jar
```

## 配置文件

在使用工具前，需要配置 `application.properties` 文件。该文件可以放置在：

1. **与 JAR 文件相同的目录**（推荐）
2. 当前工作目录
3. 如果找不到配置文件，将使用默认值

### 配置文件示例

```properties
# AIGC Metadata Tool Configuration
# GB 45438-2025 Compliance

# Content Producer ID (required by standard)
aigc.content.producer=156520100000016BDWXYY0400000000

# Content Propagator ID (required by standard)
aigc.content.propagator=156110100000057WMWB0300000000

# ProduceID prefix
aigc.produce.id.prefix=aigc_gen

# PropagateID prefix
aigc.propagate.id.prefix=aigc_prop
```

### 配置项说明

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| aigc.content.producer | 内容生产者ID（支持中文） | 156520100000016BDWXYY0400000000 |
| aigc.content.propagator | 内容传播者ID（支持中文） | 156110100000057WMWB0300000000 |
| aigc.produce.id.prefix | ProduceID 前缀 | aigc_gen |
| aigc.propagate.id.prefix | PropagateID 前缀 | aigc_prop |

**注意**：配置文件使用 UTF-8 编码，完全支持中文字符。

**中文示例：**
```properties
aigc.content.producer=北京某某科技有限公司
aigc.content.propagator=上海某某传媒有限公司
```

## 使用方法

### 基本用法

```bash
java -jar aigc-metadata-tool.jar <图片路径>
```

### 使用示例

```bash
# 处理单张图片
java -jar aigc-metadata-tool.jar /path/to/image.jpg

# 处理 PNG 图片
java -jar aigc-metadata-tool.jar /path/to/image.png

# 在 Windows 系统上
java -jar aigc-metadata-tool.jar C:\Users\username\Pictures\image.jpg
```

### 批量处理示例

#### Linux/macOS

```bash
# 处理目录下所有 JPEG 图片
for file in /path/to/images/*.jpg; do
    java -jar aigc-metadata-tool.jar "$file"
done

# 处理多种格式
for file in /path/to/images/*.{jpg,jpeg,png}; do
    java -jar aigc-metadata-tool.jar "$file"
done
```

#### Windows (PowerShell)

```powershell
# 处理目录下所有图片
Get-ChildItem "C:\path\to\images" -Filter *.jpg | ForEach-Object {
    java -jar aigc-metadata-tool.jar $_.FullName
}
```

## 输出示例

```
╔════════════════════════════════════════════════════════════╗
║         AIGC Metadata Tool v1.0.0                          ║
║         GB 45438-2025 Compliance Tool                      ║
╚════════════════════════════════════════════════════════════╝

[main] INFO com.aigc.metadata.service.ConfigLoader - Loaded configuration from: /Users/username/application.properties
[main] INFO com.aigc.metadata.service.ConfigLoader - Current Configuration:
[main] INFO com.aigc.metadata.service.ConfigLoader -   ContentProducer: 156520100000016BDWXYY0400000000
[main] INFO com.aigc.metadata.service.ConfigLoader -   ContentPropagator: 156110100000057WMWB0300000000
[main] INFO com.aigc.metadata.service.ConfigLoader -   ProduceID Prefix: aigc_gen
[main] INFO com.aigc.metadata.service.ConfigLoader -   PropagateID Prefix: aigc_prop
[main] INFO com.aigc.metadata.AIGCMetadataTool - Processing image: /Users/username/test.jpg
[main] INFO com.aigc.metadata.AIGCMetadataTool - Generated AIGC Metadata:
{
  "Label": "1",
  "ContentProducer": "156520100000016BDWXYY0400000000",
  "ProduceID": "aigc_gen_20250129_a1b2c3d4",
  "ReservedCode1": "",
  "ContentPropagator": "156110100000057WMWB0300000000",
  "PropagateID": "aigc_prop_20250129_e5f6g7h8",
  "ReservedCode2": ""
}
[main] INFO com.aigc.metadata.service.XMPService - Successfully wrote AIGC metadata to JPEG: /Users/username/test.jpg
[main] INFO com.aigc.metadata.AIGCMetadataTool - ✓ Successfully added AIGC metadata to image
```

## 验证元数据

使用 ExifTool 验证写入的元数据：

```bash
# 安装 ExifTool（如果未安装）
# macOS: brew install exiftool
# Ubuntu: sudo apt-get install libimage-exiftool-perl

# 查看图片的所有元数据
exiftool image.jpg

# 只查看 XMP 元数据
exiftool -xmp:all image.jpg

# 查看 AIGC 元数据
exiftool -XMP-TC260:AIGC image.jpg
```

## 支持的格式

| 格式 | 扩展名 | 支持状态 |
|------|--------|----------|
| JPEG | .jpg, .jpeg | ✅ 完全支持 |
| PNG | .png | ✅ 完全支持 |
| 其他格式 | - | ⚠️  跳过处理 |

## 注意事项

1. **原地修改**：工具会直接修改原始图片文件，不会创建备份。建议在处理重要图片前先备份。

2. **元数据覆盖**：如果图片已包含 AIGC 元数据，工具会覆盖原有数据。

3. **格式限制**：对于不支持 XMP 的古老格式，工具会跳过处理并输出警告信息。

4. **文件权限**：确保对图片文件有读写权限。

5. **配置优先级**：
   - 当前目录的 `application.properties`（最高优先级）
   - JAR 包内的配置文件
   - 默认值

## 技术实现

- **编程语言**：Java 8+
- **XMP 处理**：Adobe XMP Core Library
- **图片处理**：Java ImageIO + metadata-extractor
- **JSON 序列化**：Gson
- **日志框架**：SLF4J + Simple Logger
- **构建工具**：Maven

## 项目结构

```
aigc-metadata-tool/
├── pom.xml                                    # Maven 配置
├── application.properties                     # 配置文件模板
├── README.md                                  # 使用文档
└── src/
    └── main/
        ├── java/
        │   └── com/aigc/metadata/
        │       ├── AIGCMetadataTool.java     # 命令行入口
        │       ├── model/
        │       │   └── AIGCMetadata.java     # 元数据模型
        │       └── service/
        │           ├── ConfigLoader.java      # 配置加载
        │           ├── IDGenerator.java       # ID 生成器
        │           └── XMPService.java        # XMP 处理服务
        └── resources/
            └── application.properties         # 默认配置
```

## 许可证

本工具基于 GB 45438—2025 标准开发，用于生成符合国家标准的 AIGC 元数据标识。

## 版本历史

- **v1.0.0** (2025-01-29)
  - 初始版本发布
  - 支持 JPEG 和 PNG 格式
  - 符合 GB 45438—2025 标准
  - 自动生成 ProduceID 和 PropagateID
  - 配置文件支持

## 问题反馈

如有问题或建议，请通过以下方式反馈：

- 提交 Issue
- 发送邮件至项目维护者

## 常见问题

### 1. 如何修改 ContentProducer 和 ContentPropagator？

编辑 `application.properties` 文件，修改对应的配置项即可。

### 2. 生成的 ID 每次都不一样吗？

是的。ProduceID 和 PropagateID 包含日期和随机序列号，确保每次生成的 ID 都是唯一的。

### 3. 工具会修改图片质量吗？

工具使用 Java ImageIO 进行图片读写，会保持原始图片质量。但建议在批量处理前先测试几张图片。

### 4. 支持 RAW 格式吗？

目前不支持。工具主要针对 JPEG 和 PNG 等常见格式。

### 5. 如何验证元数据是否写入成功？

可以使用 ExifTool 或其他元数据查看工具验证（参见"验证元数据"章节）。
