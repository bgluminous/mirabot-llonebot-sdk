package ink.on.central.bot.utils;

import ink.on.central.bot.entity.request.msg.part.*;
import ink.on.central.bot.entity.request.msg.part.hal.LLOBMsgPart;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * Mira 消息构建器
 *
 * @author BGLuminous
 * @version 1.2.0-20251112
 * @since 1.1.0-20250918
 */
@Slf4j
public class MiraBotMsgBuilder {
  /** 消息片段列表 */
  private final List<LLOBMsgPart> messagePartList;

  /** 构造函数 */
  public MiraBotMsgBuilder() {
    this.messagePartList = new ArrayList<>();
  }

  /** 合并消息 */
  public MiraBotMsgBuilder merge(LLOBMsgPart messagePart) {
    this.messagePartList.add(messagePart);
    return this;
  }

  /** 合并消息 */
  public MiraBotMsgBuilder merge(List<LLOBMsgPart> messagePartList) {
    this.messagePartList.addAll(messagePartList);
    return this;
  }

  /** 构建 */
  public List<LLOBMsgPart> build() {
    try {
      log.debug("构建消息: {}", MiraBotJsonUtil.toJson(this.messagePartList));
    } catch (Exception ex) {
      log.debug("构建消息失败: {}", ex.getMessage());
    }
    return this.messagePartList;
  }

  /** @ */
  public MiraBotMsgBuilder at(String qq) {
    this.messagePartList.add(new LLOBMsgAt(qq));
    return this;
  }

  /** 直接构建@ */
  public static List<LLOBMsgPart> sAt(String qq) {
    return new MiraBotMsgBuilder().at(qq).build();
  }

  /** 骰子 */
  public MiraBotMsgBuilder dice(Integer result) {
    if (!this.messagePartList.isEmpty()) {
      log.warn("骰子消息不应该包含其他消息片段!");
    }
    this.messagePartList.add(new LLOBMsgDice(result));
    return this;
  }

  /** 直接构建骰子 */
  public static List<LLOBMsgPart> sDice(Integer result) {
    return new MiraBotMsgBuilder().dice(result).build();
  }

  /** 表情 */
  public MiraBotMsgBuilder face(Integer faceId) {
    this.messagePartList.add(new LLOBMsgFace(faceId));
    return this;
  }

  /** 直接构建表情 */
  public static List<LLOBMsgPart> sFace(Integer faceId) {
    return new MiraBotMsgBuilder().face(faceId).build();
  }

  /** 图片 */
  public MiraBotMsgBuilder image(String file, String summary) {
    this.messagePartList.add(new LLOBMsgImage(file, summary));
    return this;
  }

  /** 直接构建图片 */
  public static List<LLOBMsgPart> sImage(String file, String summary) {
    return new MiraBotMsgBuilder().image(file, summary).build();
  }

  /** Json卡片 */
  public MiraBotMsgBuilder jsonCard(String data) {
    if (!this.messagePartList.isEmpty()) {
      log.warn("Json卡片不应该包含其他消息片段!");
    }
    this.messagePartList.add(new LLOBMsgJsonCard(data));
    return this;
  }

  /** 直接构建Json卡片 */
  public static List<LLOBMsgPart> sJsonCard(String data) {
    return new MiraBotMsgBuilder().jsonCard(data).build();
  }

  /** 音乐 */
  public MiraBotMsgBuilder music(String type, Integer id) {
    if (!this.messagePartList.isEmpty()) {
      log.warn("音乐消息不应该包含其他消息片段!");
    }
    this.messagePartList.add(new LLOBMsgMusic(type, id));
    return this;
  }

  /** 直接构建音乐 */
  public static List<LLOBMsgPart> sMusic(String type, Integer id) {
    return new MiraBotMsgBuilder().music(type, id).build();
  }

  /** 自定义音乐 */
  public MiraBotMsgBuilder musicCustom(String url, String audio, String title, String image) {
    if (!this.messagePartList.isEmpty()) {
      log.warn("自定义音乐消息不应该包含其他消息片段!");
    }
    this.messagePartList.add(
      new LLOBMsgMusicCustom(
        new LLOBMsgMusicCustom.LLOBMsgMusicCustomData()
          .setUrl(url)
          .setAudio(audio)
          .setTitle(title)
          .setImage(image)
      ));
    return this;
  }

  /** 直接构建自定义音乐 */
  public static List<LLOBMsgPart> sMusicCustom(
    String url, String audio, String title, String image
  ) {
    return new MiraBotMsgBuilder().musicCustom(url, audio, title, image).build();
  }

  /** 节点 */
  public MiraBotMsgBuilder node(Integer uin, String name, List<LLOBMsgPart> content) {
    if (!this.messagePartList.isEmpty()) {
      log.warn("节点消息不应该包含其他消息片段!");
    }
    this.messagePartList.add(new LLOBMsgNode(uin, name, content));
    return this;
  }

  /** 直接构建节点 */
  public static List<LLOBMsgPart> sNode(Integer uin, String name, List<LLOBMsgPart> content) {
    return new MiraBotMsgBuilder().node(uin, name, content).build();
  }

  /** 语音 */
  public MiraBotMsgBuilder record(String file) {
    if (!this.messagePartList.isEmpty()) {
      log.warn("语音消息不应该包含其他消息片段!");
    }
    this.messagePartList.add(new LLOBMsgRecord(file));
    return this;
  }

  /** 直接构建语音 */
  public static List<LLOBMsgPart> sRecord(String file) {
    return new MiraBotMsgBuilder().record(file).build();
  }

  /** 回复 */
  public MiraBotMsgBuilder reply(Long messageId) {
    this.messagePartList.add(new LLOBMsgReply(messageId));
    return this;
  }

  /** 直接构建回复 */
  public static List<LLOBMsgPart> sReply(Long messageId) {
    return new MiraBotMsgBuilder().reply(messageId).build();
  }

  /** 猜拳 */
  public MiraBotMsgBuilder Rps() {
    if (!this.messagePartList.isEmpty()) {
      log.warn("猜拳消息不应该包含其他消息片段!");
    }
    this.messagePartList.add(new LLOBMsgRps());
    return this;
  }

  /** 直接构建猜拳 */
  public static List<LLOBMsgPart> sRps() {
    return new MiraBotMsgBuilder().Rps().build();
  }

  /** 文本 */
  public MiraBotMsgBuilder text(String text) {
    this.messagePartList.add(new LLOBMsgText(text));
    return this;
  }

  /** 直接构建文本 */
  public static List<LLOBMsgPart> sText(String text) {
    return new MiraBotMsgBuilder().text(text).build();
  }

  /** 视频 */
  public MiraBotMsgBuilder video(String file) {
    this.messagePartList.add(new LLOBMsgVideo(file));
    return this;
  }

  /** 直接构建视频 */
  public static List<LLOBMsgPart> sVideo(String file) {
    return new MiraBotMsgBuilder().video(file).build();
  }

}
