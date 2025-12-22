package ink.on.central.bot.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import ink.on.central.bot.entity.request.msg.part.hal.LLOBMsgPart;
import ink.on.central.bot.entity.response.LLOBResWrapper;
import ink.on.central.bot.entity.response.file.*;
import ink.on.central.bot.entity.response.friend.*;
import ink.on.central.bot.entity.response.group.*;
import ink.on.central.bot.entity.response.msg.*;
import ink.on.central.bot.entity.response.other.*;
import ink.on.central.bot.entity.response.system.LLOBResSystemGetCookies;
import ink.on.central.bot.entity.response.system.LLOBResSystemGetLoginInfo;
import ink.on.central.bot.entity.response.system.LLOBResSystemGetVersionInfo;
import ink.on.central.bot.exception.MiraBotException;
import ink.on.central.bot.manager.MiraBotResponseManager;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * MiraBot发送API请求工具类（直接返回）
 *
 * @author BGLuminous
 * @version 1.2.0-20251117
 * @since 1.0.0-20250919
 */
public class MiraBotSenderWithResUtil {

  private MiraBotSenderWithResUtil() {
  }

  /**
   * 获取返回数据
   *
   * @param reqId      请求ID
   * @param timeoutSec 超时时间
   *
   * @return 返回数据
   *
   * @throws MiraBotException 请求失败
   */
  @NotNull
  private static LLOBResWrapper getResWrapper(String reqId, Integer timeoutSec)
    throws MiraBotException {
    LLOBResWrapper wrapper = MiraBotResponseManager.asyncGetRaw(reqId, timeoutSec);
    if (wrapper == null) {
      throw new MiraBotException("未找到请求[%s]的返回数据!".formatted(reqId));
    }
    return wrapper;
  }

  /**
   * 发送自定义包
   *
   * @param action     目标API
   * @param data       请求参数
   * @param timeoutSec 超时时间
   *
   * @return JSON字符串
   *
   * @throws JsonProcessingException 序列化异常
   */
  public static String sendRaw(String action, Object data, Integer timeoutSec)
    throws JsonProcessingException, MiraBotException {
    return getResWrapper(MiraBotSenderUtil.sendRaw(action, data), timeoutSec).getRaw();
  }

  /** 文件 */
  public static class File {

    private File() {
    }

    /** 上传群文件 */
    public static LLOBResGroupUploadFile sendUploadFile(
      Long groupId, String name, String folder, String file, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.File.sendUploadFile(groupId, name, folder, file), timeoutSec
        );
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResGroupUploadFile.class);
    }

    /** 群文件转永久 */
    @Deprecated(since = "开发中")
    public static String sendUploadFileSetForever(Long groupId, String fileId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendUploadFileSetForever(groupId, fileId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 删除群文件 */
    public static String sendDeleteFile(Long groupId, String fileId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendDeleteFile(groupId, fileId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 移动群文件 */
    public static String sendMoveFile(
      Long groupId, String fileId, String parentDirectory, String targetDirectory, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(
        MiraBotSenderUtil.File.sendMoveFile(groupId, fileId, parentDirectory, targetDirectory),
        timeoutSec
      );
      return wrapper.getDataJson().asText();
    }

    /** 创建群文件文件夹 */
    @NotNull
    public static String sendCreateFileFolder(Long groupId, String name, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendCreateFileFolder(groupId, name), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 删除群文件文件夹 */
    public static String sendDeleteFileFolder(Long groupId, String folderId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendDeleteFileFolder(groupId, folderId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 获取群文件系统信息 */
    public static String sendFileGroupGetSystemInfo(
      Long groupId, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.File.sendFileGroupGetSystemInfo(groupId), timeoutSec
        );
      return wrapper.getDataJson().asText();
    }

    /** 获取群根目录文件列表 */
    public static LLOBResGroupGetRootFiles sendGetRootFiles(Long groupId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendGetRootFiles(groupId), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResGroupGetRootFiles.class);
    }

    /** 获取群子目录文件列表 */
    public static LLOBResGroupGetFilesByFolder sendGetFilesByFolder(
      Long groupId, String folderId, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendGetFilesByFolder(groupId, folderId), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResGroupGetFilesByFolder.class);
    }

    /** 重命名群文件文件夹名 */
    public static String sendRenameFilesFolder(
      Long groupId, String folderId, String newFolderName, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.File.sendRenameFilesFolder(groupId, folderId, newFolderName),
          timeoutSec
        );
      return wrapper.getDataJson().asText();
    }

    /** 获取群文件资源链接 */
    public static LLOBResGroupGetFileUrl sendGetFileUrl(
      Long groupId, String fileId, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendGetFileUrl(groupId, fileId), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResGroupGetFileUrl.class);
    }

    /** 获取私聊文件资源链接 */
    public static LLOBResUserGetPrivateFileUrl sendGetPrivateFileUrl(
      Long userId, String fileId, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendGetPrivateFileUrl(userId, fileId), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResUserGetPrivateFileUrl.class);
    }


    /** 上传私聊文件 */
    public static String sendUploadPrivateFile(
      Long userId, String file, String name, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendUploadPrivateFile(userId, file, name), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 上传闪传文件 */
    public static LLOBResOtherUploadFlashFile sendUploadFlashFile(
      String title, String file, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendUploadFlashFile(title, file), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResOtherUploadFlashFile.class);
    }

    /** 下载闪传文件 */
    public static String sendDownloadFlashFile(
      String shareLink, String fileSetId, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(
        MiraBotSenderUtil.File.sendDownloadFlashFile(shareLink, fileSetId), timeoutSec
      );
      return wrapper.getDataJson().asText();
    }

    /** 获取闪传文件信息 */
    public static LLOBResOtherGetFlashFileInfo sendGetFlashFileInfo(
      String shareLink, String fileSetId, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(
        MiraBotSenderUtil.File.sendGetFlashFileInfo(shareLink, fileSetId), timeoutSec
      );
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResOtherGetFlashFileInfo.class);
    }

    /** 下载文件到bot所在 */
    public static String sendDownloadFile(
      String url, String base64, String name, List<String> headers, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(
        MiraBotSenderUtil.File.sendDownloadFile(url, base64, name, headers), timeoutSec
      );
      return wrapper.getDataJson().asText();
    }

  }

  /** 用户 */
  public static class Friend {

    private Friend() {
    }

    /** 删除好友 */
    public static String sendDeleteFriend(Long userId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendDeleteFriend(userId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 好友戳一戳（双击头像） */
    public static String sendFriendPoke(Long userId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendFriendPoke(userId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 获取好友列表 */
    public static LLOBResUserGetFriendList sendGetFriendList(boolean noCache, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendGetFriendList(noCache), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResUserGetFriendList.class);
    }

    /** 获取好友列表（带分组） */
    public static LLOBResUserGetFriendsWithCategory sendGetFriendsWithCategory(Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendGetFriendsWithCategory(), timeoutSec);
      return
        MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResUserGetFriendsWithCategory.class);
    }

    /** 获取我赞过谁列表 */
    public static LLOBResUserGetProfileLike sendGetProfileLike(
      Integer start, Integer count, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendGetProfileLike(start, count), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResUserGetProfileLike.class);
    }

    /** 获取谁赞过我列表 */
    public static LLOBResUserGetProfileLikeMe sendGetProfileLikeMe(
      Integer start, Integer count, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendGetProfileLikeMe(start, count), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResUserGetProfileLikeMe.class);
    }

    /** 获取QQ头像 */
    public static LLOBResUserGetQQAvatar sendGetQQAvatar(Long userId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendGetQQAvatar(userId), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResUserGetQQAvatar.class);
    }

    /** 获取官方机器人QQ号范围 */
    public static LLOBResUserGetRobotUinRange sendGetRobotUinRange(Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendGetRobotUinRange(), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResUserGetRobotUinRange.class);
    }

    /** 获取好友或群友信息 */
    public static LLOBResUserGetStrangerInfo sendGetStrangerInfo(Long userId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendGetStrangerInfo(userId), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResUserGetStrangerInfo.class);
    }

    /** 发送好友赞载体 */
    public static String sendLike(Long userId, Integer times, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendLike(userId, times), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 处理加好友请求 */
    public static String sendSetFriendAddRequest(
      String flag, Boolean approve, String remark, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(
        MiraBotSenderUtil.Friend.sendSetFriendAddRequest(flag, approve, remark), timeoutSec
      );
      return wrapper.getDataJson().asText();
    }

    /** 移动好友分组 */
    public static String sendSetFriendCategory(Long userId, Long categoryId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendSetFriendCategory(userId, categoryId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 修改好友备注 */
    public static String sendSetFriendRemark(Long userId, String remark, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendSetFriendRemark(userId, remark), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 设置QQ头像 */
    public static String sendSetQQAvatar(String file, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendSetQQAvatar(file), timeoutSec);
      return wrapper.getDataJson().asText();
    }

  }

  /** 群相关 */
  public static class Group {

    private Group() {
    }


    /** 删除群精华消息 */
    public static String sendDeleteEssenceMsg(Integer messageId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendDeleteEssenceMsg(messageId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 获取群@全体成员剩余次数 */
    public static LLOBResGroupGetAtAllRemain sendGetAtAllRemain(Long groupId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetAtAllRemain(groupId), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResGroupGetAtAllRemain.class);
    }

    /** 获取群精华消息 */
    public static String sendGetEssenceMsgList(Long groupId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetEssenceMsgList(groupId), timeoutSec);
      return wrapper.getDataJson().asText();
    }


    /** 获取被禁言群员列表 */
    public static String sendGetShutList(Long groupId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetShutList(groupId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 获取群荣誉信息 */
    public static LLOBResGroupGetHonorInfo sendGetHonorInfo(Long groupId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetHonorInfo(groupId), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResGroupGetHonorInfo.class);
    }

    /** 获取已过滤的加群通知 */
    public static String sendGetIgnoreAddRequest(Long groupId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetIgnoreAddRequest(groupId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 获取群信息 */
    public static LLOBResGroupGetInfo sendGetInfo(Long groupId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetInfo(groupId), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResGroupGetInfo.class);
    }

    /** 获取群列表 */
    public static String sendGetList(Boolean noCache, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetList(noCache), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 获取群成员信息 */
    public static LLOBResGroupGetMemberInfo sendGetMemberInfo(
      Long groupId, Long userId, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetMemberInfo(groupId, userId), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResGroupGetMemberInfo.class);
    }

    /** 获取群成员列表 */
    public static String sendGetMemberList(Long groupId, Boolean noCache, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetMemberList(groupId, noCache), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 获取群公告 */
    public static LLOBResGroupGetNotice sendGetNotice(Long groupId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetNotice(groupId), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResGroupGetNotice.class);
    }

    /** 获取群系统消息 */
    public static LLOBResGroupGetSystemMsg sendGetSystemMsg(Long groupId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetSystemMsg(groupId), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResGroupGetSystemMsg.class);
    }

    /** 发送群公告 */
    public static String sendNotice(Long groupId, String content, String image, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendNotice(groupId, content, image), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 群员戳一戳（双击头像） */
    public static String sendPoke(Long groupId, Long userId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendPoke(groupId, userId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 处理加群请求／邀请 */
    public static String sendSetAddRequest(
      String flag, Boolean approve, String reason, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetAddRequest(flag, approve, reason), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 群组设置管理员 */
    public static String sendSetAdmin(Long groupId, Long userId, Boolean enable, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetAdmin(groupId, userId, enable), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 设群组单人禁言 */
    public static String sendSetBan(Long groupId, Long userId, Integer duration, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetBan(groupId, userId, duration), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 设置群名片（群备注） */
    public static String sendSetCard(Long groupId, Long userId, String card, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetCard(groupId, userId, card), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 设置群精华消息 */
    public static String sendSetEssenceMsg(Integer messageId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetEssenceMsg(messageId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 群组踢人 */
    public static String sendSetKick(
      Long groupId, Long userId, Boolean rejectAddRequest, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.Group.sendSetKick(groupId, userId, rejectAddRequest), timeoutSec
        );
      return wrapper.getDataJson().asText();
    }

    /** 退出群组 */
    public static String sendSetLeave(Long groupId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetLeave(groupId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 设置群消息接受方式 */
    public static String sendSetMsgMask(Long groupId, Integer mark, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetMsgMask(groupId, mark), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 设置群名 */
    public static String sendSetName(Long groupId, String groupName, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetName(groupId, groupName), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 设置群备注 */
    public static String sendSetRemark(Long groupId, String remark, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetRemark(groupId, remark), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 设置群组专属头衔 */
    public static String sendSetSpecialTitle(
      Long groupId, Long userId, String specialTitle, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.Group.sendSetSpecialTitle(groupId, userId, specialTitle), timeoutSec
        );
      return wrapper.getDataJson().asText();
    }

    /** 群组全员禁言 */
    public static String sendSetWholeBan(Long groupId, Boolean enable, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetWholeBan(groupId, enable), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 群打卡 */
    public static String sendSign(Long groupId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.Group.sendSign(groupId), timeoutSec);
      return wrapper.getDataJson().asText();
    }


  }

  /** 消息相关 */
  public static class Msg {

    private Msg() {
    }

    /** 发送私聊消息 */
    public static LLOBResMsgSendPrivateMsg sendPrivate(
      Long qqId, List<LLOBMsgPart> message, Integer timeoutSec
    )
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendPrivate(qqId, message), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResMsgSendPrivateMsg.class);
    }

    /** 发送群消息 */
    public static LLOBResMsgSendGroupMsg sendGroup(
      Long groupId, List<LLOBMsgPart> message, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendGroup(groupId, message), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResMsgSendGroupMsg.class);
    }

    /** 删除消息 */
    public static String sendDelete(Integer messageId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendDelete(messageId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 转发单条好友消息 */
    public static String sendForwardFriendSingle(Long userId, String messageId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendForwardFriendSingle(userId, messageId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 转发单条群消息 */
    public static String sendForwardGroupSingle(Long groupId, String messageId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendForwardGroupSingle(groupId, messageId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 获取消息 */
    public static LLOBResMsgGetMsg sendGet(String messageId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.Msg.sendGet(messageId), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResMsgGetMsg.class);
    }

    /** 获取消息文件详情 */
    public static LLOBResMsgGetFile sendGetFile(String file, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.Msg.sendGetFile(file), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResMsgGetFile.class);
    }

    /** 获取转发消息 */
    public static LLOBResMsgGetForwardMsg sendGetForward(String messageId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendGetForward(messageId), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResMsgGetForwardMsg.class);
    }

    /** 获取好友消息历史记录 */
    public static LLOBResMsgGetFriendMsgHistory sendGetFriendHistory(
      Long userId, Long messageSeq, Integer count, Boolean reverseOrder, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.Msg.sendGetFriendHistory(userId, messageSeq, count, reverseOrder),
          timeoutSec
        );
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResMsgGetFriendMsgHistory.class);
    }

    /** 获取群消息历史记录 */
    public static LLOBResMsgGetGroupMsgHistory sendGetGroupHistory(
      Long groupId, Long messageSeq, Integer count, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.Msg.sendGetGroupHistory(groupId, messageSeq, count),
          timeoutSec
        );
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResMsgGetGroupMsgHistory.class);
    }

    /** 获取图片 */
    public static LLOBResMsgGetImage sendGetImage(String file, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.Msg.sendGetImage(file), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResMsgGetImage.class);
    }

    /** 获取语音 */
    public static LLOBResMsgGetRecord sendGetRecord(String file, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.Msg.sendGetRecord(file), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResMsgGetRecord.class);
    }

    /** 发送群AI语音 */
    public static LLOBResMsgSendGroupAiRecord sendGroupAiRecord(
      Long groupId, String text, String character, Integer chatType, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.Msg.sendGroupAiRecord(groupId, text, character, chatType), timeoutSec
        );
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResMsgSendGroupAiRecord.class);
    }

    /** 标记消息为已读 */
    public static String sendMarkAsRead(Integer messageId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendMarkAsRead(messageId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 表情回应消息 */
    public static String sendSetEmojiLike(Integer messageId, String emojiId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendSetEmojiLike(messageId, emojiId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 取消表情回应消息 */
    public static String sendCancelEmojiLike(Integer messageId, String emojiId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendCancelEmojiLike(messageId, emojiId), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 上传私聊文件 */
    public static LLOBResMsgVoiceMsgToText sendVoiceToText(Integer messageId, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendVoiceToText(messageId), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResMsgVoiceMsgToText.class);
    }
  }

  /** 其他 */
  public static class Other {

    private Other() {
    }

    /** 获取收藏表情 */
    public static String sendFetchCustomFace(Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Other.sendFetchCustomFace(), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 获取群AI角色列表 */
    public static LLOBResOtherGetAiCharacters sendGetAiCharacters(
      Long groupId, Integer chatType, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Other.sendGetAiCharacters(groupId, chatType), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResOtherGetAiCharacters.class);
    }

    /** 获取推荐表情 */
    public static LLOBResOtherGetRecommendFace sendGetRecommendFace(String word, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Other.sendGetRecommendFace(word), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResOtherGetRecommendFace.class);
    }

    /** 获取图片Rkey */
    public static LLOBResOtherGetRkey sendGetRkey(Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.Other.sendGetRkey(), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResOtherGetRkey.class);
    }

    /** OCR图片 */
    public static LLOBResOtherOcrImage sendOcrImage(String image, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Other.sendOcrImage(image), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResOtherOcrImage.class);
    }

    /** 发送 Protobuf 数据包 */
    @Deprecated(since = "开发中")
    public static LLOBResOtherSendProtobuf sendSendProtobuf(
      String cmd, String hex, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Other.sendSendProtobuf(cmd, hex), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResOtherSendProtobuf.class);
    }

  }

  /** 系统 */
  public static class System {

    private System() {
    }

    /** 清理缓存 */
    @Deprecated(since = "LLOneBot 5.0+")
    public static String sendCleanCache(Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.System.sendCleanCache(), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 获取 Cookies */
    public static LLOBResSystemGetCookies sendGetCookies(String domain, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.System.sendGetCookies(domain), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResSystemGetCookies.class);
    }

    /** 获取登录信息 */
    public static LLOBResSystemGetLoginInfo sendGetLoginInfo(Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.System.sendGetLoginInfo(), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResSystemGetLoginInfo.class);
    }

    /** 获取运行状态 */
    public static String sendGetStatus(Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.System.sendGetStatus(), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 获取版本信息 */
    public static LLOBResSystemGetVersionInfo sendGetVersionInfo(Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.System.sendGetVersionInfo(), timeoutSec);
      return MiraBotJsonUtil.treeToValue(wrapper.getDataJson(), LLOBResSystemGetVersionInfo.class);
    }

    /** 设置在线状态 */
    public static String sendSetOnlineStatus(
      Integer status, Integer extStatus, Integer batteryStatus, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.System.sendSetOnlineStatus(status, extStatus, batteryStatus),
          timeoutSec
        );
      return wrapper.getDataJson().asText();
    }

    /** 重启 OneBot */
    @Deprecated(since = "LLOneBot 5.0+")
    public static String sendSetRestart(Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.System.sendSetRestart(), timeoutSec);
      return wrapper.getDataJson().asText();
    }

  }

  /** 未分类 */
  public static class Unclassified {

    private Unclassified() {
    }

    /** 检查是否可以发送图片 */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendCanSendImage(Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Unclassified.sendCanSendImage(), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 检查是否可以发送语音 */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendCanSendVoice(Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Unclassified.sendCanSendVoice(), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 获取QQ相关接口凭证 */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendGetCredential(Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Unclassified.sendGetCredential(), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 获取 CSRF Token */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendGetCSRFToken(Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Unclassified.sendGetCSRFToken(), timeoutSec);
      return wrapper.getDataJson().asText();
    }

    /** 群组匿名 */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendSetGroupAnonymous(Long groupId, Boolean enable, Integer timeoutSec)
      throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.Unclassified.sendSetGroupAnonymous(groupId, enable), timeoutSec
        );
      return wrapper.getDataJson().asText();
    }

    /** 群组匿名用户禁言 */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendSetGroupAnonymousBan(
      Long groupId, String flag, Integer duration, Integer timeoutSec
    ) throws JsonProcessingException, MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.Unclassified.sendSetGroupAnonymousBan(groupId, flag, duration),
          timeoutSec
        );
      return wrapper.getDataJson().asText();
    }

  }

}
