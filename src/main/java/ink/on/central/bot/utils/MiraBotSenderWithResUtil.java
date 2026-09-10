package ink.on.central.bot.utils;

import ink.on.central.bot.entity.request.msg.part.hal.LLOBMsgPart;
import ink.on.central.bot.entity.response.LLOBResWrapper;
import ink.on.central.bot.entity.response.file.*;
import ink.on.central.bot.entity.response.friend.*;
import ink.on.central.bot.entity.response.group.*;
import ink.on.central.bot.entity.response.msg.*;
import ink.on.central.bot.entity.response.other.*;
import ink.on.central.bot.entity.response.system.LLOBResSystemGetCookies;
import ink.on.central.bot.entity.response.system.LLOBResSystemGetLoginInfo;
import ink.on.central.bot.entity.response.system.LLOBResSystemGetStatus;
import ink.on.central.bot.entity.response.system.LLOBResSystemGetVersionInfo;
import ink.on.central.bot.entity.response.system.LLOBResSystemScanQrcode;
import ink.on.central.bot.exception.MiraBotException;
import ink.on.central.bot.manager.MiraBotResponseManager;
import org.jetbrains.annotations.NotNull;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;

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
    long timeout = timeoutSec == null ? 10L : timeoutSec;
    LLOBResWrapper wrapper = MiraBotResponseManager.asyncGetRaw(reqId, timeout);
    if (wrapper == null) {
      throw new MiraBotException("未找到请求[%s]的返回数据!".formatted(reqId));
    }
    String raw = wrapper.getRaw();
    if (raw == null || raw.isBlank()) {
      return wrapper;
    }
    JsonNode root = MiraBotJsonUtil.readTree(raw);
    JsonNode statusNode = root.get("status");
    if (statusNode != null && !"ok".equals(statusNode.asString())) {
      JsonNode messageNode = root.get("message");
      String message = messageNode == null || messageNode.isNull()
        ? "API返回错误"
        : messageNode.asString();
      throw new MiraBotException(message);
    }
    return wrapper;
  }

  @NotNull
  private static String dataAsString(LLOBResWrapper wrapper) {
    JsonNode data = wrapper.getDataJson();
    if (data == null || data.isNull() || data.isMissingNode()) {
      return "";
    }
    return data.asString();
  }

  @NotNull
  private static <T> T dataAsObject(LLOBResWrapper wrapper, Class<T> clazz)
    throws MiraBotException {
    return MiraBotJsonUtil.treeToValue(requireData(wrapper), clazz);
  }

  @NotNull
  private static <T> T dataAsObject(LLOBResWrapper wrapper, TypeReference<T> type)
    throws MiraBotException {
    return MiraBotJsonUtil.treeToValue(requireData(wrapper), type);
  }

  @NotNull
  private static JsonNode requireData(LLOBResWrapper wrapper) throws MiraBotException {
    JsonNode data = wrapper.getDataJson();
    if (data == null || data.isNull() || data.isMissingNode()) {
      throw new MiraBotException("API返回 data 为空");
    }
    return data;
  }

  /**
   * 发送自定义包
   *
   * @param action     目标API
   * @param data       请求参数
   * @param timeoutSec 超时时间
   *
   * @return JSON字符串
   */
  public static String sendRaw(String action, Object data, Integer timeoutSec)
    throws MiraBotException {
    return getResWrapper(MiraBotSenderUtil.sendRaw(action, data), timeoutSec).getRaw();
  }

  /** 文件 */
  public static class File {

    private File() {
    }

    /** 上传群文件 */
    public static LLOBResGroupUploadFile sendUploadFile(
      Long groupId, String name, String folder, String file, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.File.sendUploadFile(groupId, name, folder, file), timeoutSec
        );
      return dataAsObject(wrapper, LLOBResGroupUploadFile.class);
    }

    /** 群文件转永久 */
    @Deprecated(since = "开发中")
    public static String sendUploadFileSetForever(Long groupId, String fileId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendUploadFileSetForever(groupId, fileId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 删除群文件 */
    public static String sendDeleteFile(Long groupId, String fileId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendDeleteFile(groupId, fileId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 移动群文件 */
    public static String sendMoveFile(
      Long groupId, String fileId, String parentDirectory, String targetDirectory, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(
        MiraBotSenderUtil.File.sendMoveFile(groupId, fileId, parentDirectory, targetDirectory),
        timeoutSec
      );
      return dataAsString(wrapper);
    }

    /** 创建群文件文件夹 */
    @NotNull
    public static LLOBResFileCreateGroupFolder sendCreateFileFolder(
      Long groupId, String name, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendCreateFileFolder(groupId, name), timeoutSec);
      return dataAsObject(wrapper, LLOBResFileCreateGroupFolder.class);
    }

    /** 删除群文件文件夹 */
    public static String sendDeleteFileFolder(Long groupId, String folderId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendDeleteFileFolder(groupId, folderId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 获取群文件系统信息 */
    public static LLOBResFileGroupGetSystemInfo sendFileGroupGetSystemInfo(
      Long groupId, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.File.sendFileGroupGetSystemInfo(groupId), timeoutSec
        );
      return dataAsObject(wrapper, LLOBResFileGroupGetSystemInfo.class);
    }

    /** 获取群根目录文件列表 */
    public static LLOBResGroupGetRootFiles sendGetRootFiles(Long groupId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendGetRootFiles(groupId), timeoutSec);
      return dataAsObject(wrapper, LLOBResGroupGetRootFiles.class);
    }

    /** 获取群子目录文件列表 */
    public static LLOBResGroupGetFilesByFolder sendGetFilesByFolder(
      Long groupId, String folderId, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendGetFilesByFolder(groupId, folderId), timeoutSec);
      return dataAsObject(wrapper, LLOBResGroupGetFilesByFolder.class);
    }

    /** 重命名群文件文件夹名 */
    public static String sendRenameFilesFolder(
      Long groupId, String folderId, String newFolderName, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.File.sendRenameFilesFolder(groupId, folderId, newFolderName),
          timeoutSec
        );
      return dataAsString(wrapper);
    }

    /** 重命名群文件名 */
    public static String sendRenameFile(
      Long groupId, String fileId, String currentParentDirectory, String newName, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(
        MiraBotSenderUtil.File.sendRenameFile(groupId, fileId, currentParentDirectory, newName),
        timeoutSec
      );
      return dataAsString(wrapper);
    }

    /** 获取群文件资源链接 */
    public static LLOBResGroupGetFileUrl sendGetFileUrl(
      Long groupId, String fileId, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendGetFileUrl(groupId, fileId), timeoutSec);
      return dataAsObject(wrapper, LLOBResGroupGetFileUrl.class);
    }

    /** 获取私聊文件资源链接 */
    public static LLOBResUserGetPrivateFileUrl sendGetPrivateFileUrl(
      String fileId, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendGetPrivateFileUrl(fileId), timeoutSec);
      return dataAsObject(wrapper, LLOBResUserGetPrivateFileUrl.class);
    }


    /** 上传私聊文件 */
    public static LLOBResFileUploadPrivate sendUploadPrivateFile(
      Long userId, String file, String name, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendUploadPrivateFile(userId, file, name), timeoutSec);
      return dataAsObject(wrapper, LLOBResFileUploadPrivate.class);
    }

    /** 上传闪传文件 */
    public static LLOBResOtherUploadFlashFile sendUploadFlashFile(
      String title, List<String> paths, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendUploadFlashFile(title, paths), timeoutSec);
      return dataAsObject(wrapper, LLOBResOtherUploadFlashFile.class);
    }

    /** 下载闪传文件 */
    public static String sendDownloadFlashFile(
      String shareLink, String fileSetId, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(
        MiraBotSenderUtil.File.sendDownloadFlashFile(shareLink, fileSetId), timeoutSec
      );
      return dataAsString(wrapper);
    }

    /** 获取闪传文件信息 */
    public static LLOBResOtherGetFlashFileInfo sendGetFlashFileInfo(
      String shareLink, String fileSetId, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(
        MiraBotSenderUtil.File.sendGetFlashFileInfo(shareLink, fileSetId), timeoutSec
      );
      return dataAsObject(wrapper, LLOBResOtherGetFlashFileInfo.class);
    }

    /** 重新分享闪传文件 */
    public static LLOBResFileReshareFlash sendReshareFlashFile(String fileSetId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.File.sendReshareFlashFile(fileSetId), timeoutSec);
      return dataAsObject(wrapper, LLOBResFileReshareFlash.class);
    }

    /** 下载文件到bot所在 */
    public static String sendDownloadFile(
      String url, String base64, String name, List<String> headers, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(
        MiraBotSenderUtil.File.sendDownloadFile(url, base64, name, headers), timeoutSec
      );
      return dataAsString(wrapper);
    }

  }

  /** 用户 */
  public static class Friend {

    private Friend() {
    }

    /** 删除好友 */
    public static String sendDeleteFriend(Long userId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendDeleteFriend(userId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 好友戳一戳（双击头像） */
    public static String sendFriendPoke(Long userId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendFriendPoke(userId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 获取好友列表 */
    public static List<LLOBResUserGetFriendList> sendGetFriendList(
      boolean noCache, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendGetFriendList(noCache), timeoutSec);
      return dataAsObject(
        wrapper, new TypeReference<List<LLOBResUserGetFriendList>>() {}
      );
    }

    /** 获取好友列表（带分组） */
    public static List<LLOBResUserGetFriendsWithCategory> sendGetFriendsWithCategory(
      Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendGetFriendsWithCategory(), timeoutSec);
      return dataAsObject(
        wrapper, new TypeReference<List<LLOBResUserGetFriendsWithCategory>>() {}
      );
    }

    /** 获取我赞过谁列表 */
    public static LLOBResUserGetProfileLike sendGetProfileLike(
      Integer start, Integer count, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendGetProfileLike(start, count), timeoutSec);
      return dataAsObject(wrapper, LLOBResUserGetProfileLike.class);
    }

    /** 获取谁赞过我列表 */
    public static LLOBResUserGetProfileLikeMe sendGetProfileLikeMe(
      Integer start, Integer count, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendGetProfileLikeMe(start, count), timeoutSec);
      return dataAsObject(wrapper, LLOBResUserGetProfileLikeMe.class);
    }

    /** 获取名片赞数量 */
    public static LLOBResUserGetProfileLikeCount sendGetProfileLikeCount(
      Long userId, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendGetProfileLikeCount(userId), timeoutSec);
      return dataAsObject(wrapper, LLOBResUserGetProfileLikeCount.class);
    }

    /** 获取QQ头像 */
    public static LLOBResUserGetQQAvatar sendGetQQAvatar(Long userId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendGetQQAvatar(userId), timeoutSec);
      return dataAsObject(wrapper, LLOBResUserGetQQAvatar.class);
    }

    /** 获取官方机器人QQ号范围 */
    public static List<LLOBResUserGetRobotUinRange> sendGetRobotUinRange(Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendGetRobotUinRange(), timeoutSec);
      return dataAsObject(
        wrapper, new TypeReference<List<LLOBResUserGetRobotUinRange>>() {}
      );
    }

    /** 获取好友或群友信息 */
    public static LLOBResUserGetStrangerInfo sendGetStrangerInfo(Long userId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendGetStrangerInfo(userId), timeoutSec);
      return dataAsObject(wrapper, LLOBResUserGetStrangerInfo.class);
    }

    /** 发送好友赞载体 */
    public static String sendLike(Long userId, Integer times, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendLike(userId, times), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 处理加好友请求 */
    public static String sendSetFriendAddRequest(
      String flag, Boolean approve, String remark, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(
        MiraBotSenderUtil.Friend.sendSetFriendAddRequest(flag, approve, remark), timeoutSec
      );
      return dataAsString(wrapper);
    }

    /** 移动好友分组 */
    public static String sendSetFriendCategory(Long userId, Long categoryId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendSetFriendCategory(userId, categoryId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 修改好友备注 */
    public static String sendSetFriendRemark(Long userId, String remark, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendSetFriendRemark(userId, remark), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 设置QQ头像 */
    public static String sendSetQQAvatar(String file, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendSetQQAvatar(file), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 获取被过滤好友请求 */
    public static List<LLOBResUserGetDoubtFriendsAddRequest> sendGetDoubtFriendsAddRequest(
      Integer count, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendGetDoubtFriendsAddRequest(count), timeoutSec);
      return dataAsObject(
        wrapper, new TypeReference<List<LLOBResUserGetDoubtFriendsAddRequest>>() {}
      );
    }

    /** 处理被过滤好友请求 */
    public static String sendSetDoubtFriendsAddRequest(String flag, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendSetDoubtFriendsAddRequest(flag), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 设置登录号资料 */
    public static String sendSetQQProfile(String nickname, String personalNote, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendSetQQProfile(nickname, personalNote), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 设置输入状态 */
    public static String sendSetInputStatus(Long userId, Integer eventType, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Friend.sendSetInputStatus(userId, eventType), timeoutSec);
      return dataAsString(wrapper);
    }

  }

  /** 群相关 */
  public static class Group {

    private Group() {
    }


    /** 删除群精华消息 */
    public static String sendDeleteEssenceMsg(Integer messageId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendDeleteEssenceMsg(messageId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 获取群@全体成员剩余次数 */
    public static LLOBResGroupGetAtAllRemain sendGetAtAllRemain(Long groupId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetAtAllRemain(groupId), timeoutSec);
      return dataAsObject(wrapper, LLOBResGroupGetAtAllRemain.class);
    }

    /** 获取群精华消息 */
    public static List<LLOBResGroupGetEssenceMsgList> sendGetEssenceMsgList(
      Long groupId, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetEssenceMsgList(groupId), timeoutSec);
      return dataAsObject(
        wrapper, new TypeReference<List<LLOBResGroupGetEssenceMsgList>>() {}
      );
    }


    /** 获取被禁言群员列表 */
    public static String sendGetShutList(Long groupId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetShutList(groupId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 获取群荣誉信息 */
    public static LLOBResGroupGetHonorInfo sendGetHonorInfo(Long groupId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetHonorInfo(groupId), timeoutSec);
      return dataAsObject(wrapper, LLOBResGroupGetHonorInfo.class);
    }

    /** 获取已过滤的加群通知 */
    public static String sendGetIgnoreAddRequest(Long groupId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetIgnoreAddRequest(groupId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 获取群信息 */
    public static LLOBResGroupGetInfo sendGetInfo(Long groupId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetInfo(groupId), timeoutSec);
      return dataAsObject(wrapper, LLOBResGroupGetInfo.class);
    }

    /** 获取群列表 */
    public static List<LLOBResGroupGetInfo> sendGetList(Boolean noCache, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetList(noCache), timeoutSec);
      return dataAsObject(
        wrapper, new TypeReference<List<LLOBResGroupGetInfo>>() {}
      );
    }

    /** 获取群成员信息 */
    public static LLOBResGroupGetMemberInfo sendGetMemberInfo(
      Long groupId, Long userId, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetMemberInfo(groupId, userId), timeoutSec);
      return dataAsObject(wrapper, LLOBResGroupGetMemberInfo.class);
    }

    /** 获取群成员列表 */
    public static List<LLOBResGroupGetMemberInfo> sendGetMemberList(
      Long groupId, Boolean noCache, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetMemberList(groupId, noCache), timeoutSec);
      return dataAsObject(
        wrapper, new TypeReference<List<LLOBResGroupGetMemberInfo>>() {}
      );
    }

    /** 获取群公告 */
    public static LLOBResGroupGetNotice sendGetNotice(Long groupId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetNotice(groupId), timeoutSec);
      return dataAsObject(wrapper, LLOBResGroupGetNotice.class);
    }

    /** 获取群系统消息 */
    public static LLOBResGroupGetSystemMsg sendGetSystemMsg(Long groupId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetSystemMsg(groupId), timeoutSec);
      return dataAsObject(wrapper, LLOBResGroupGetSystemMsg.class);
    }

    /** 发送群公告 */
    public static String sendNotice(Long groupId, String content, String image, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendNotice(groupId, content, image), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 群员戳一戳（双击头像） */
    public static String sendPoke(Long groupId, Long userId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendPoke(groupId, userId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 处理加群请求／邀请 */
    public static String sendSetAddRequest(
      String flag, Boolean approve, String reason, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetAddRequest(flag, approve, reason), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 群组设置管理员 */
    public static String sendSetAdmin(Long groupId, Long userId, Boolean enable, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetAdmin(groupId, userId, enable), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 设群组单人禁言 */
    public static String sendSetBan(Long groupId, Long userId, Integer duration, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetBan(groupId, userId, duration), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 设置群名片（群备注） */
    public static String sendSetCard(Long groupId, Long userId, String card, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetCard(groupId, userId, card), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 设置群精华消息 */
    public static String sendSetEssenceMsg(Integer messageId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetEssenceMsg(messageId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 群组踢人 */
    public static String sendSetKick(
      Long groupId, Long userId, Boolean rejectAddRequest, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.Group.sendSetKick(groupId, userId, rejectAddRequest), timeoutSec
        );
      return dataAsString(wrapper);
    }

    /** 退出群组 */
    public static String sendSetLeave(Long groupId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetLeave(groupId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 设置群消息接受方式 */
    public static String sendSetMsgMask(Long groupId, Integer mask, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetMsgMask(groupId, mask), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 设置群名 */
    public static String sendSetName(Long groupId, String groupName, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetName(groupId, groupName), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 设置群备注 */
    public static String sendSetRemark(Long groupId, String remark, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetRemark(groupId, remark), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 设置群组专属头衔 */
    public static String sendSetSpecialTitle(
      Long groupId, Long userId, String specialTitle, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.Group.sendSetSpecialTitle(groupId, userId, specialTitle), timeoutSec
        );
      return dataAsString(wrapper);
    }

    /** 群组全员禁言 */
    public static String sendSetWholeBan(Long groupId, Boolean enable, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetWholeBan(groupId, enable), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 群打卡 */
    public static String sendSign(Long groupId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.Group.sendSign(groupId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 批量踢出群成员 */
    public static String sendBatchDeleteMember(Long groupId, Long[] userIds, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendBatchDeleteMember(groupId, userIds), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 上传群相册 */
    public static LLOBResGroupUploadAlbum sendUploadAlbum(
      Long groupId, String albumId, String[] files, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendUploadAlbum(groupId, albumId, files), timeoutSec);
      return dataAsObject(wrapper, LLOBResGroupUploadAlbum.class);
    }

    /** 获取群相册列表 */
    public static List<LLOBResGroupAlbum> sendGetAlbumList(Long groupId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetAlbumList(groupId), timeoutSec);
      return dataAsObject(
        wrapper, new TypeReference<List<LLOBResGroupAlbum>>() {}
      );
    }

    /** 创建群相册 */
    public static LLOBResGroupAlbum sendCreateAlbum(
      Long groupId, String name, String desc, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendCreateAlbum(groupId, name, desc), timeoutSec);
      return dataAsObject(wrapper, LLOBResGroupAlbum.class);
    }

    /** 删除群相册 */
    public static String sendDeleteAlbum(Long groupId, String albumId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendDeleteAlbum(groupId, albumId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 获取群相册媒体列表 */
    public static LLOBResGroupGetAlbumMediaList sendGetAlbumMediaList(
      Long groupId, String albumId, String attachInfo, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(
        MiraBotSenderUtil.Group.sendGetAlbumMediaList(groupId, albumId, attachInfo), timeoutSec
      );
      return dataAsObject(wrapper, LLOBResGroupGetAlbumMediaList.class);
    }

    /** 删除群公告 */
    public static String sendDeleteNotice(Long groupId, String noticeId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendDeleteNotice(groupId, noticeId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 设置群头像 */
    public static String sendSetPortrait(Long groupId, String file, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendSetPortrait(groupId, file), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 获取群组今日打卡列表 */
    public static List<LLOBResGroupGetSignedList> sendGetSignedList(
      Long groupId, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Group.sendGetSignedList(groupId), timeoutSec);
      return dataAsObject(
        wrapper, new TypeReference<List<LLOBResGroupGetSignedList>>() {}
      );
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
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendPrivate(qqId, message), timeoutSec);
      return dataAsObject(wrapper, LLOBResMsgSendPrivateMsg.class);
    }

    /** 发送群消息 */
    public static LLOBResMsgSendGroupMsg sendGroup(
      Long groupId, List<LLOBMsgPart> message, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendGroup(groupId, message), timeoutSec);
      return dataAsObject(wrapper, LLOBResMsgSendGroupMsg.class);
    }

    /**
     * 发送消息（OneBot-11 send_msg）
     *
     * @deprecated 推荐使用 {@link #sendPrivate} / {@link #sendGroup}
     */
    @Deprecated(since = "OneBot-11协议兼容，推荐使用 sendPrivate / sendGroup")
    public static LLOBResMsgSendMsg send(
      String messageType, Long userId, Long groupId, List<LLOBMsgPart> message, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(
        MiraBotSenderUtil.Msg.send(messageType, userId, groupId, message), timeoutSec
      );
      return dataAsObject(wrapper, LLOBResMsgSendMsg.class);
    }

    /** 删除消息 */
    public static String sendDelete(Integer messageId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendDelete(messageId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 转发单条好友消息 */
    public static String sendForwardFriendSingle(Long userId, String messageId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendForwardFriendSingle(userId, messageId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 转发单条群消息 */
    public static String sendForwardGroupSingle(Long groupId, String messageId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendForwardGroupSingle(groupId, messageId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 获取消息 */
    public static LLOBResMsgGetMsg sendGet(Long messageId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.Msg.sendGet(messageId), timeoutSec);
      return dataAsObject(wrapper, LLOBResMsgGetMsg.class);
    }

    /** 获取消息文件详情 */
    public static LLOBResMsgGetFile sendGetFile(String file, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.Msg.sendGetFile(file), timeoutSec);
      return dataAsObject(wrapper, LLOBResMsgGetFile.class);
    }

    /** 获取转发消息 */
    public static LLOBResMsgGetForwardMsg sendGetForward(String messageId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendGetForward(messageId), timeoutSec);
      return dataAsObject(wrapper, LLOBResMsgGetForwardMsg.class);
    }

    /** 获取好友消息历史记录 */
    public static LLOBResMsgGetFriendMsgHistory sendGetFriendHistory(
      Long userId, Long messageSeq, Integer count, Boolean reverseOrder, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.Msg.sendGetFriendHistory(userId, messageSeq, count, reverseOrder),
          timeoutSec
        );
      return dataAsObject(wrapper, LLOBResMsgGetFriendMsgHistory.class);
    }

    /** 获取群消息历史记录 */
    public static LLOBResMsgGetGroupMsgHistory sendGetGroupHistory(
      Long groupId, Long messageSeq, Integer count, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.Msg.sendGetGroupHistory(groupId, messageSeq, count),
          timeoutSec
        );
      return dataAsObject(wrapper, LLOBResMsgGetGroupMsgHistory.class);
    }

    /** 获取图片 */
    public static LLOBResMsgGetImage sendGetImage(String file, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.Msg.sendGetImage(file), timeoutSec);
      return dataAsObject(wrapper, LLOBResMsgGetImage.class);
    }

    /** 获取语音 */
    public static LLOBResMsgGetRecord sendGetRecord(String file, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.Msg.sendGetRecord(file), timeoutSec);
      return dataAsObject(wrapper, LLOBResMsgGetRecord.class);
    }

    /** 发送群AI语音 */
    public static LLOBResMsgSendGroupAiRecord sendGroupAiRecord(
      Long groupId, String text, String character, Integer chatType, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.Msg.sendGroupAiRecord(groupId, text, character, chatType), timeoutSec
        );
      return dataAsObject(wrapper, LLOBResMsgSendGroupAiRecord.class);
    }

    /** 标记消息为已读 */
    public static String sendMarkAsRead(Integer messageId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendMarkAsRead(messageId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 表情回应消息 */
    public static String sendSetEmojiLike(
      Integer messageId, String emojiId, Boolean set, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendSetEmojiLike(messageId, emojiId, set), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 取消表情回应消息 */
    public static String sendCancelEmojiLike(Integer messageId, String emojiId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendCancelEmojiLike(messageId, emojiId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 获取表情回应详情 */
    public static LLOBResMsgFetchEmojiLike sendFetchEmojiLike(
      Long messageId, Integer emojiId, Integer count, String cookie, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(
        MiraBotSenderUtil.Msg.sendFetchEmojiLike(messageId, emojiId, count, cookie), timeoutSec
      );
      return dataAsObject(wrapper, LLOBResMsgFetchEmojiLike.class);
    }

    /** 上传私聊文件 */
    public static LLOBResMsgVoiceMsgToText sendVoiceToText(Integer messageId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendVoiceToText(messageId), timeoutSec);
      return dataAsObject(wrapper, LLOBResMsgVoiceMsgToText.class);
    }

    /** 发送戳一戳（双击头像） */
    public static String sendPoke(Long groupId, Long userId, Long targetId, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendPoke(groupId, userId, targetId), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 获取群 AI 语音可用声色列表 */
    public static LLOBResOtherGetAiCharacters sendGetAiCharacters(
      Long groupId, Integer chatType, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Msg.sendGetAiCharacters(groupId, chatType), timeoutSec);
      return dataAsObject(wrapper, LLOBResOtherGetAiCharacters.class);
    }
  }

  /** 其他 */
  public static class Other {

    private Other() {
    }

    /** 获取收藏表情 */
    public static String sendFetchCustomFace(Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Other.sendFetchCustomFace(), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 获取群AI角色列表 */
    @Deprecated(since = "请使用 Msg.sendGetAiCharacters")
    public static LLOBResOtherGetAiCharacters sendGetAiCharacters(
      Long groupId, Integer chatType, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Other.sendGetAiCharacters(groupId, chatType), timeoutSec);
      return dataAsObject(wrapper, LLOBResOtherGetAiCharacters.class);
    }

    /** 获取推荐表情 */
    public static LLOBResOtherGetRecommendFace sendGetRecommendFace(String word, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Other.sendGetRecommendFace(word), timeoutSec);
      return dataAsObject(wrapper, LLOBResOtherGetRecommendFace.class);
    }

    /** 获取图片Rkey */
    public static LLOBResOtherGetRkey sendGetRkey(Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.Other.sendGetRkey(), timeoutSec);
      return dataAsObject(wrapper, LLOBResOtherGetRkey.class);
    }

    /** OCR图片 */
    public static LLOBResOtherOcrImage sendOcrImage(String image, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Other.sendOcrImage(image), timeoutSec);
      return dataAsObject(wrapper, LLOBResOtherOcrImage.class);
    }

    /** 发送 Protobuf 数据包 */
    @Deprecated(since = "开发中")
    public static LLOBResOtherSendProtobuf sendSendProtobuf(
      String cmd, String hex, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Other.sendSendProtobuf(cmd, hex), timeoutSec);
      return dataAsObject(wrapper, LLOBResOtherSendProtobuf.class);
    }

  }

  /** 系统 */
  public static class System {

    private System() {
    }

    /** 清理缓存 */
    @Deprecated(since = "LLOneBot 5.0+")
    public static String sendCleanCache(Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.System.sendCleanCache(), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 获取 Cookies */
    public static LLOBResSystemGetCookies sendGetCookies(String domain, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.System.sendGetCookies(domain), timeoutSec);
      return dataAsObject(wrapper, LLOBResSystemGetCookies.class);
    }

    /** 获取登录信息 */
    public static LLOBResSystemGetLoginInfo sendGetLoginInfo(Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.System.sendGetLoginInfo(), timeoutSec);
      return dataAsObject(wrapper, LLOBResSystemGetLoginInfo.class);
    }

    /** 获取运行状态 */
    public static LLOBResSystemGetStatus sendGetStatus(Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.System.sendGetStatus(), timeoutSec);
      return dataAsObject(wrapper, LLOBResSystemGetStatus.class);
    }

    /** 获取版本信息 */
    public static LLOBResSystemGetVersionInfo sendGetVersionInfo(Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.System.sendGetVersionInfo(), timeoutSec);
      return dataAsObject(wrapper, LLOBResSystemGetVersionInfo.class);
    }

    /** 设置在线状态 */
    public static String sendSetOnlineStatus(
      Integer status, Integer extStatus, Integer batteryStatus, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.System.sendSetOnlineStatus(status, extStatus, batteryStatus),
          timeoutSec
        );
      return dataAsString(wrapper);
    }

    /** 重启 OneBot */
    @Deprecated(since = "LLOneBot 5.0+")
    public static String sendSetRestart(Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper = getResWrapper(MiraBotSenderUtil.System.sendSetRestart(), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 扫描二维码 */
    public static LLOBResSystemScanQrcode sendScanQrcode(String file, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.System.sendScanQrcode(file), timeoutSec);
      return dataAsObject(wrapper, LLOBResSystemScanQrcode.class);
    }

  }

  /** 未分类 */
  public static class Unclassified {

    private Unclassified() {
    }

    /** 检查是否可以发送图片 */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendCanSendImage(Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Unclassified.sendCanSendImage(), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 检查是否可以发送语音 */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendCanSendVoice(Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Unclassified.sendCanSendVoice(), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 获取QQ相关接口凭证 */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendGetCredential(Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Unclassified.sendGetCredential(), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 获取 CSRF Token */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendGetCSRFToken(Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(MiraBotSenderUtil.Unclassified.sendGetCSRFToken(), timeoutSec);
      return dataAsString(wrapper);
    }

    /** 群组匿名 */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendSetGroupAnonymous(Long groupId, Boolean enable, Integer timeoutSec)
      throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.Unclassified.sendSetGroupAnonymous(groupId, enable), timeoutSec
        );
      return dataAsString(wrapper);
    }

    /** 群组匿名用户禁言 */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendSetGroupAnonymousBan(
      Long groupId, String flag, Integer duration, Integer timeoutSec
    ) throws MiraBotException {
      LLOBResWrapper wrapper =
        getResWrapper(
          MiraBotSenderUtil.Unclassified.sendSetGroupAnonymousBan(groupId, flag, duration),
          timeoutSec
        );
      return dataAsString(wrapper);
    }

  }

}
