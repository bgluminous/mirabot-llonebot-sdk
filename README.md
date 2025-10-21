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
    <version>1.0.0</version>
</dependency>
```


### 2. 创建启动类

```java
public class MyBotApplication {
    public static void main(String[] args) {
        // 启动 MiraBot
        MiraBotStarter.start(MyBotApplication.class);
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

--------------------------------

## 配置说明

### 线程池配置
支持多种线程池类型：
- `DEFAULT`：默认线程池（共用线程池）
- `BLOCKING`：公用阻塞线程池（队列线程池）
- `BLOCKING_SPECIAL`：专用阻塞线程池（专有阻塞线程池）

### 包扫描配置
通过 [@MiraBotConfigExtraPackage](file://D:\Workspace\personal\mirabot-llonebot-sdk\src\main\java\ink\on\central\bot\annotation\config\MiraBotConfigExtraPackage.java#L14-L23) 注解指定额外的包扫描路径：
```java
@MiraBotConfigExtraPackage(
    listenerPackagePosition = {"com.example.listeners"},
    schedulerPackagePosition = {"com.example.schedulers"}
)
public class MyBotApplication {
    // ...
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
