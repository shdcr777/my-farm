<div align="center">
  <img src="src/main/resources/static/images/crops/1/5.png" width="72" alt="">
  <h1>我的农场</h1>
  <p>管理 20 块农田，从第一袋种子开始，体验播种、除虫、收获与下一季再生。</p>
  <p><strong>Java 21</strong>　·　Spring Boot 3.4　·　JPA / Hibernate　·　PostgreSQL　·　jQuery EasyUI</p>
  <p><a href="#第一季怎么玩">第一季怎么玩</a>　/　<a href="#作物如何生长">作物如何生长</a>　/　<a href="#本地运行">本地运行</a>　/　<a href="#源码导览">源码导览</a></p>
</div>

![农场界面展示四种土地、作物、虫害和操作栏](docs/preview.png)

<p align="center"><sub>使用项目原有页面与图片，在本地注入示例玩家和作物数据生成。新数据库不会自带这座农场。</sub></p>

## 第一季怎么玩

1. **建立农场**　在「玩家管理」新增玩家，给玩家设置足够的初始金币，再在首页选择当前玩家。
2. **准备种子**　在「种子管理」配置价格、产量、适用土地和可收获季数，添加生长阶段，确保最后一阶段为成熟。
3. **买种播种**　在商店购买种子。进入农田，选择「播种」，点击与种子要求匹配的空地，从背包选种。
4. **照料作物**　作物进入新阶段时有概率出现虫害。发现虫子后选择「除虫」并点击对应地块，可获得 2 点经验和 1 枚金币。
5. **收获换季**　收获成熟作物，结算金币、经验和积分。再点击「除枯草」，多季作物会进入下一季，最后一季结束后地块恢复为空地。

## 作物如何生长

| 规则 | 实现 |
| --- | --- |
| 地块分配 | 每位玩家拥有黄土、黑土、红土和金土各 5 块。首次读取农田时，服务端补齐缺少的地块。 |
| 生长计时 | 农田页面每 15 秒请求一次地块数据，也可手动刷新。服务端读取地块时根据上次更新时间与阶段时长判断是否推进。 |
| 虫害与收益 | 基础金币收益为产量 × 单价。触发减产时扣除 1～2 份产量对应的金币，最低为 0。 |
| 多季作物 | 收获后先进入枯草状态。清理时根据当前季数决定重新生长或释放地块。 |

例如，一株作物产量为 6，单价为 5 枚金币，正常收获可得 **30 枚金币**。若本季触发减产，则会得到 20 或 25 枚金币。具体判定见 [GameServiceImp.java](src/main/java/cn/jxufe/imp/GameServiceImp.java)。

## 本地运行

> [!IMPORTANT]
> 请准备独立的空 PostgreSQL 数据库。启动时 Hibernate 会更新表结构，[data.sql](src/main/resources/data.sql) 会写入并调整基础字典数据。不要连接已有业务库。

安装 JDK 21 和 PostgreSQL，创建数据库 `myfarm`。项目自带 Maven Wrapper，首次启动需要联网下载依赖。

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/myfarm` | JDBC 连接地址 |
| `DB_USER` | `postgres` | 数据库用户名 |
| `DB_PASSWORD` | 无 | 在本地运行环境设置，不要写入仓库 |

在 IDE 的运行配置或终端中设置上述变量，然后在项目根目录执行对应命令。

**Windows PowerShell**

```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux**

```bash
./mvnw spring-boot:run
```

打开 [本地首页](http://localhost:8080/) 或 [接口文档](http://localhost:8080/test)。首次进入商店若没有商品，请先添加种子及生长阶段。初始化脚本只准备种子类型、土地要求和作物状态等字典数据。

## 源码导览

| 想了解的功能 | 从这里读起 |
| --- | --- |
| 玩家选择与会话 | [首页](src/main/resources/static/index.html) · [FarmServiceImp](src/main/java/cn/jxufe/imp/FarmServiceImp.java) |
| 购买种子、扣除金币与背包累加 | [商店](src/main/resources/static/shop.html) · [ShopServiceImp](src/main/java/cn/jxufe/imp/ShopServiceImp.java) |
| 配置种子与生长阶段 | [种子管理](src/main/resources/static/seed.html) · [SeedStageServiceImp](src/main/java/cn/jxufe/imp/SeedStageServiceImp.java) |
| 地块渲染、播种与收获 | [农田页面](src/main/resources/static/farm.html) · [GameController](src/main/java/cn/jxufe/controller/GameController.java) · [GameServiceImp](src/main/java/cn/jxufe/imp/GameServiceImp.java) |
| 数据存储与项目配置 | [实体](src/main/java/cn/jxufe/entity) · [数据访问层](src/main/java/cn/jxufe/dao) · [应用配置](src/main/resources/application.properties) |
