# MiraBot LLOneBot SDK

MiraBot LLOneBot SDK 是一个基于 LLOneBot 的机器人开发框架，封装了 LLOneBot 的 API，让您能够轻松实现机器人开发。

## 功能特性

- **事件监听机制**：通过 [@MiraBotListener](file://D:\Workspace\personal\mirabot-llonebot-sdk\src\main\java\ink\on\central\bot\annotation\MiraBotListener.java#L16-L26) 注解轻松注册各类事件监听器
- **定时任务支持**：使用 [@MiraBotScheduler](file://D:\Workspace\personal\mirabot-llonebot-sdk\src\main\java\ink\on\central\bot\annotation\MiraBotScheduler.java#L16-L29) 注解实现定时任务调度
- **消息构建工具**：提供 [MiraBotMsgBuilder](file://D:\Workspace\personal\mirabot-llonebot-sdk\src\main\java\ink\on\central\bot\utils\MiraBotMsgBuilder.java#L16-L220) 工具类简化消息构建过程
- **API 封装**：完整封装 LLOneBot API，支持 OneBot-11 协议兼容
- **注解驱动**：通过注解配置简化开发流程
--------------------------------

## 快速开始

### 1. 添加依赖

在您的 [pom.xml](file://D:\Workspace\personal\ik-tools\pom.xml) 中添加依赖：

```xml
<dependency>
    <groupId>ink.on.central.bot</groupId>
    <artifactId>mirabot-llonebot-sdk</artifactId>
    <version>1.3.1</version>
</dependency>
```

本版本依赖 `mirabot-llonebot-sdk-define` 1.9.2。


### 2. 创建启动类

```java
public class MyBotApplication {
    public static void main(String[] args) {
        // 启动 MiraBot
        MiraBotStarter.run(MyBotApplication.class);
    }
}
```


### 3. 创建事件监听器

```java
@MiraBotListener
public class MyMessageListener extends MiraBotListenerTemplateMsgGroup {
    @Override
    public void process(LLOBEventMsgGroup event) throws Exception {
        // 处理群消息事件
        MiraBotSenderUtil.Msg.sendGroup(
            event.getGroupId(),
            MiraBotMsgBuilder.sText("收到消息: " + event.getMessage())
        );
    }
}
```

戳一戳请继承 `MiraBotListenerTemplateNoticePoke`，撤回戳一戳仍用 `MiraBotListenerTemplateNoticePokeRecall`（define 已按 sub_type 分流）。`getRawInfo()` 现为 `RawInfo[]`（灰条片段），不再是字符串。机器人自己发出的消息请分别继承 `MiraBotListenerTemplateMsgPrivateSent` / `MiraBotListenerTemplateMsgGroupSent`，不会进入普通群/私聊监听器。

### 4. 创建定时任务

```java
@MiraBotScheduler(cron = "0 0/10 * * * ?")
public class MyScheduler extends MiraBotSchedulerTemplate {
    @Override
    protected String setEventId() {
        return "MyScheduler";
    }

    @Override
    public void process() throws Exception {
        // 定时任务逻辑
        System.out.println("定时任务执行");
    }
}
```
--------------------------------


## 消息构建器
使用 [MiraBotMsgBuilder](file://D:\Workspace\personal\mirabot-llonebot-sdk\src\main\java\ink\on\central\bot\utils\MiraBotMsgBuilder.java#L16-L220) 轻松构建各种消息类型：
```java
List<LLOBMsgPart> message = new MiraBotMsgBuilder()
    .at("123456789")
    .merge(new LLOBMsgText("Hello World"))
    .build();
```


## 消息发送工具
通过 [MiraBotSenderUtil](file://D:\Workspace\personal\mirabot-llonebot-sdk\src\main\java\ink\on\central\bot\utils\MiraBotSenderUtil.java#L27-L1472) 发送消息：
```java
public class demo{
  public static void main(String[] args) {
    String reqId = MiraBotSenderUtil.Msg.sendGroup(groupId, message);
    String reqId1 = MiraBotSenderUtil.Msg.sendPrivate(userId, message);
  }
}
```

通过 [MiraBotSenderWithResUtil](file://D:\Workspace\personal\mirabot-llonebot-sdk\src\main\java\ink\on\central\bot\utils\MiraBotSenderUtil.java#L27-L1472) 发送消息：

```java
import ink.on.central.bot.utils.MiraBotSenderWithResUtil;

public class demo {
  public static void main(String[] args) {
    LLOBResMsgSendGroupMsg res = MiraBotSenderWithResUtil.Msg.sendGroup(groupId, message, 10);
    LLOBResMsgSendPrivateMsg res1 = MiraBotSenderWithResUtil.Msg.sendPrivate(userId, message, 10);
  }
}
```

WithRes 对数组型 data（好友列表、群列表、群成员列表、精华消息、相册列表、打卡列表、过滤好友请求、机器人号段等）返回 `List<元素类型>`，不是单个对象或原始 JSON 字符串。

`sendSetEmojiLike` 现在带 `set` 参数；取消回应传 `false`（`sendCancelEmojiLike` 仍可用）。闪传上传改为 `List<String> paths`；群消息接收方式字段是 `mask` 不是 `mark`。`sendGetPrivateFileUrl` 只需 `fileId`，不再传 `userId`。

--------------------------------

## 配置说明

### 配置文件

`settings.json` 查找顺序：

1. `-Dmira.settings` 指定的文件路径，或 classpath 资源（如 `/settings.json`）
2. classpath `/settings.json`
3. 工作目录下的 `settings.json`

`custom` 未配置时 `MiraBotConfigManager.getCustomConfig` 返回 `null`，不会空指针。

### WebSocket 连接

与 [LLOneBot 文档](https://llonebot.apifox.cn/doc-5416167) 一致：`mode` 缺省为 `forward`。设置了 `token` 时按 [Token 鉴权](https://llonebot.apifox.cn/doc-7948595) 使用 `Authorization: Bearer <token>`。

**正向**（插件主动连接 LLOneBot 正向地址）：

```json
{
  "url": "ws://10.10.10.10:4000",
  "token": "xxx"
}
```

LLOneBot 启用 Websocket 正向，并把 `url` 填成该正向地址。断线后会自动重连（约 1s 起指数退避，最长 30s）；进程退出时不会再连。

**反向**（插件作为服务端，LLOneBot 主动连入）：

```json
{
  "mode": "reverse",
  "url": "ws://0.0.0.0:8765",
  "token": "xxx"
}
```

LLOneBot 启用 Websocket 反向，并填入本机可达地址，例如 `ws://127.0.0.1:8765`。同一条连接收事件、发 `action` / `params` / `echo`。API 只发给**最近一条仍打开的连接**（适合单 bot 断线重连）；多 bot 同时连入时不要依赖广播。Token 可走握手头 `Authorization: Bearer <token>`，或 URL query `access_token`。

### 线程池配置
支持多种线程池类型：
- `DEFAULT`：默认线程池（共用线程池）
- `BLOCKING`：公用阻塞线程池（队列线程池）
- `BLOCKING_SPECIAL`：专用阻塞线程池（专有阻塞线程池）

### 包扫描配置
通过 [@MiraBotConfigExtraPackage](file://D:\Workspace\personal\mirabot-llonebot-sdk\src\main\java\ink\on\central\bot\annotation\config\MiraBotConfigExtraPackage.java) 注解指定额外的包扫描路径：
```java
@MiraBotConfigExtraPackage(
    listenerPackagePosition = {"com.example.listeners"},
    schedulerPackagePosition = {"com.example.schedulers"},
    hookPackagePosition = {"com.example.hooks"}
)
public class MyBotApplication {
    // ...
}
```

### 钩子
继承对应模板并加 [@MiraBotHook](file://D:\Workspace\personal\mirabot-llonebot-sdk\src\main\java\ink\on\central\bot\annotation\MiraBotHook.java)，启动时会扫描注册：

- `MiraBotListenerRegBeforeTemplate`：监听器注册前，返回 `false` 可跳过该监听器
- `MiraBotListenerRegAfterTemplate`：监听器注册成功后
- `MiraBotResponseHookTemplate`：API 返回 `status=ok`
- `MiraBotResponseErrorHookTemplate`：API 返回非 ok

```java
@MiraBotHook(order = 0)
public class MyResponseHook extends MiraBotResponseHookTemplate {
  @Override
  public void process(String echo, String rawJson, JsonNode dataJson) {
    // 处理 API 成功返回
  }
}
```
--------------------------------

## 项目结构

```
src/main/java/ink/on/central/bot/
├── annotation/          # 注解定义
├── entity/              # 实体类
├── exception/           # 异常处理
├── manager/             # 管理器类
├── template/            # 模板类
├── utils/               # 工具类
└── MiraBotStarter.java  # 启动器
```
--------------------------------

## 开发指南

1. 继承相应的模板类实现业务逻辑
2. 使用注解标记监听器和定时任务
3. 通过工具类构建和发送消息
4. 启动应用并开始使用

--------------------------------
## Stargazers over time

[![Stargazers over time](https://starchart.cc/bgluminous/mirabot-llonebot-sdk.svg?variant=adaptive)](https://starchart.cc/bgluminous/mirabot-llonebot-sdk)


--------------------------------

## 许可证

Apache License 2.0

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
