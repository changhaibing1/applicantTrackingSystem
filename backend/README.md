
# 供应商招聘数据跟踪系统 - 后端服务

## 项目简介

本系统为甲方搭建统一供应商招聘数据线上管理平台，实现多家外包供应商招聘全流程数据线上填报、自动统计招聘转化率、多维度数据查询、可视化图表分析、Excel 批量导入导出、数据预警、操作日志追溯、历史数据归档隔离。

## 技术栈

- **框架**: SpringBoot 2.7.x
- **ORM**: MyBatis-Plus 3.5.x
- **权限**: SpringSecurity + JWT
- **Excel**: EasyExcel
- **工具**: Hutool
- **数据库**: MySQL 8.0

## 项目结构

```
backend/
├── src/main/java/com/recruit/manage/
│   ├── controller/      # REST API 控制层
│   ├── service/         # 业务逻辑层
│   ├── service/impl/    # 业务逻辑实现
│   ├── mapper/          # 数据访问层
│   ├── entity/          # 数据库实体
│   ├── config/          # 配置类
│   ├── common/          # 公共组件（Result、异常处理）
│   ├── utils/           # 工具类
│   ├── annotation/      # 自定义注解
│   ├── aspect/          # AOP 切面
│   └── RecruitManageApplication.java
├── src/main/resources/
│   ├── application.yml          # 主配置文件
│   ├── application-dev.yml      # 开发环境配置
│   ├── application-uat.yml      # 验收环境配置
│   └── application-prod.yml     # 生产环境配置
└── pom.xml
```

## 核心功能模块

1. **登录认证模块** - 账号密码/短信验证码登录、密码重置
2. **用户权限管理模块** - 角色权限、行级数据隔离
3. **供应商管理模块** - 供应商注册审核、信息维护
4. **岗位基础信息管理模块** - 岗位维护、批量导入
5. **合同管理模块** - 合同信息管理
6. **招聘填报模块** - 草稿保存、正式提交、数据校验
7. **数据导入导出模块** - Excel 批量导入导出
8. **统计分析模块** - 多维度汇总、转化率计算、图表数据
9. **预警消息模块** - 阈值配置、消息推送
10. **操作日志模块** - 全操作行为记录
11. **数据归档模块** - 历史数据归档隔离

## 快速开始

### 环境要求

- JDK 1.8+
- MySQL 8.0+
- Maven 3.6+

### 数据库配置

1. 创建数据库：
```sql
CREATE DATABASE recruit_dev CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE recruit_uat CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE recruit_prod CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行数据库初始化脚本：`doc/sql/init.sql`

### 启动项目

```bash
cd backend
mvn spring-boot:run
```

或打包后运行：

```bash
mvn clean package
java -jar target/manage-1.0.0.jar
```

### 访问地址

- API 地址: http://localhost:8080
- 健康检查: http://localhost:8080/api/health

## 配置说明

### 环境切换

在 `application.yml` 中修改 `spring.profiles.active`：
- `dev` - 开发环境
- `uat` - 验收环境
- `prod` - 生产环境

### JWT 配置

在各环境配置文件中添加：
```yaml
jwt:
  secret: your-secret-key
  expire: 86400
```

## 开发规范

- 遵循 RESTful API 设计规范
- 统一返回格式：`{code, msg, data, total}`
- 使用 Lombok 简化代码
- 业务异常统一使用 `BusinessException`
- 所有接口必须经过安全认证
- 供应商数据自动行级隔离

## 许可证

MIT License
