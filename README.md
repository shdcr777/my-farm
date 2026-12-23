# 我的农场

基于 Java 21、Spring Boot 3.4 和 PostgreSQL 的农场游戏课程项目，包含农场、商店、种子、道具与玩家管理页面。

## 本地启动

1. 安装 JDK 21，准备一个独立的空 PostgreSQL 数据库，默认库名为 `myfarm`。
2. 在运行环境中设置 `DB_PASSWORD`，按需配置 `DB_URL` 和 `DB_USER`。默认连接本机 5432 端口，默认用户名为 `postgres`。
3. 在项目根目录运行 `.\mvnw.cmd spring-boot:run`（Windows）或 `./mvnw spring-boot:run`（macOS / Linux）。
4. 打开 [本地首页](http://localhost:8080/)。

项目启动时会更新表结构，并执行 `src/main/resources/data.sql` 初始化和调整字典数据。请使用专用开发库，避免修改已有业务数据。仓库不含本地数据库、账号密码或编译产物。
