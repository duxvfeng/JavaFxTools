# JavaFX Tools - 桌面工具集

基于 JavaFX 的桌面工具集，采用插件化架构设计。

## 功能特性

- **插件化架构**：所有功能均以插件形式实现
- **冷热加载**：支持插件的热加载（无需重启应用）和冷加载
- **默认工具**：
  - JSON 格式化工具：支持格式化、压缩、语法校验
  - SQL 格式化工具：支持格式化、关键字大写、压缩
- **可视化管理**：提供插件管理界面，支持查看、启用/禁用、卸载插件

## 系统要求

- JDK 17+
- Maven 3.8+

## 项目结构

```
JavaFxTools/
├── pom.xml                            # 父模块 POM
├── plugin-api/                        # 插件 API 模块
│   └── src/main/java/com/javafxtools/plugin/
│       ├── api/                       # 插件接口定义
│       ├── context/                   # 插件上下文
│       ├── exception/                 # 插件异常
│       └── model/                     # 数据模型
├── main-app/                          # 主应用模块
│   └── src/main/
│       ├── java/com/javafxtools/main/
│       │   ├── MainApp.java          # 应用入口
│       │   ├── controller/           # 控制器
│       │   ├── plugin/               # 插件管理核心
│       │   └── view/                 # 自定义视图组件
│       └── resources/
│           ├── view/                  # FXML 视图
│           └── css/                   # 样式文件
└── default-plugins/                   # 默认插件
    ├── json-formatter/               # JSON 格式化插件
    └── sql-formatter/                # SQL 格式化插件
```

## 快速开始

### 方式一：使用批处理脚本（推荐 Windows 用户）

1. **构建项目**
   ```
   双击 build.bat
   ```

2. **运行应用**
   ```
   双击 run.bat
   ```

3. **打包成 Windows 可执行文件**
   ```
   双击 package.bat
   ```

### 方式二：使用 Maven 命令

1. **构建项目**
   ```bash
   mvn clean package -DskipTests
   ```

2. **运行应用**
   ```bash
   mvn javafx:run -pl main-app
   ```

3. **复制默认插件**
   ```
   将 default-plugins/json-formatter/target/json-formatter-1.0.0.jar 复制到 default-plugins/ 目录
   将 default-plugins/sql-formatter/target/sql-formatter-1.0.0.jar 复制到 default-plugins/ 目录
   ```

## 插件开发指南

### 1. 引入插件 API 依赖

```xml
<dependency>
    <groupId>com.javafxtools</groupId>
    <artifactId>plugin-api</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. 实现 ToolPlugin 接口

```java
public class MyPlugin implements ToolPlugin {
    private PluginContext context;
    
    @Override
    public String getPluginId() {
        return "my-plugin";
    }
    
    @Override
    public String getPluginName() {
        return "我的插件";
    }
    
    @Override
    public String getVersion() {
        return "1.0.0";
    }
    
    @Override
    public void initialize(PluginContext context) {
        this.context = context;
    }
    
    @Override
    public Node createUI() {
        return new Label("我的插件界面");
    }
    
    @Override
    public void onActivate() {}
    
    @Override
    public void onDeactivate() {}
    
    @Override
    public void destroy() {}
    
    @Override
    public boolean isHotLoadable() {
        return true;
    }
}
```

### 3. 配置 MANIFEST.MF

在插件 JAR 的 META-INF/MANIFEST.MF 中添加以下属性：

```
Manifest-Version: 1.0
Plugin-Id: my-plugin
Plugin-Name: 我的插件
Plugin-Version: 1.0.0
Plugin-Description: 插件描述
Plugin-Main-Class: com.example.MyPlugin
Plugin-Hot-Loadable: true
Plugin-Category: Category
Plugin-Author: Author Name
```

### 4. 配置 module-info.java

```java
module com.example.myplugin {
    requires transitive javafx.controls;
    requires transitive javafx.fxml;
    requires com.javafxtools.plugin;
    
    opens com.example to javafx.fxml;
    exports com.example;
    
    provides com.javafxtools.plugin.api.ToolPlugin 
        with com.example.MyPlugin;
}
```

## 插件安装方式

### 冷安装

1. 将插件 JAR 文件复制到应用目录下的 `plugins/` 文件夹
2. 重启应用程序
3. 适用于不支持热加载的插件

### 热安装

1. 点击顶部菜单栏的「插件管理」按钮
2. 选择「热安装」选项卡
3. 拖放或选择插件 JAR 文件
4. 等待安装完成，无需重启应用
5. 适用于支持热加载的插件（Plugin-Hot-Loadable: true）

## 使用说明

### JSON 格式化工具

- **格式化**：将压缩的 JSON 字符串格式化为易读格式
- **压缩**：将格式化的 JSON 字符串压缩为单行
- **校验**：检查 JSON 字符串的语法正确性
- **缩进**：支持 2、4、8 空格缩进

### SQL 格式化工具

- **格式化**：将 SQL 语句格式化为易读格式
- **压缩**：将多行 SQL 压缩为单行
- **关键字大写**：自动将 SQL 关键字转换为大写
- **缩进**：支持自定义缩进大小

## 许可证

本项目仅供学习和交流使用。
