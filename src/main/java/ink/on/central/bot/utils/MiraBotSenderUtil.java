package ink.on.central.bot.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import ink.on.central.bot.LLOBAPIType;
import ink.on.central.bot.entity.request.LLOBSendWrap;
import ink.on.central.bot.entity.request.file.*;
import ink.on.central.bot.entity.request.group.*;
import ink.on.central.bot.entity.request.msg.*;
import ink.on.central.bot.entity.request.msg.part.hal.LLOBMsgPart;
import ink.on.central.bot.entity.request.other.*;
import ink.on.central.bot.entity.request.system.*;
import ink.on.central.bot.entity.request.unclassified.*;
import ink.on.central.bot.entity.request.friend.*;
import ink.on.central.bot.exception.MiraBotRuntimeException;
import ink.on.central.bot.manager.MiraBotGlobalValManager;
import ink.on.central.bot.manager.MiraBotSocketManager;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * MiraBot发送API请求工具类
 *
 * @author BGLuminous
 * @version 1.2.0-20251117
 * @since 1.0.0-20250919
 */
@Slf4j
public class MiraBotSenderUtil {

  /**
   * 发送API请求
   *
   * @param wrap API请求实体包装
   *
   * @throws JsonProcessingException 序列化异常
   */
  protected static void send(LLOBSendWrap wrap) throws JsonProcessingException {
    String dataJsonStr = MiraBotJsonUtil.toJson(wrap);
    log.debug("发送数据! {}", dataJsonStr);
    MiraBotSocketManager.BotSocketClient client = MiraBotGlobalValManager.get("SocketClient");
    if (client == null) {
      throw new MiraBotRuntimeException("Bot实例不存在!");
    }
    client.send(dataJsonStr);
  }

  /**
   * 发送自定义包
   *
   * @param action 目标API
   * @param data   请求参数
   *
   * @throws JsonProcessingException 序列化异常
   */
  public static String sendRaw(String action, Object data)
    throws JsonProcessingException {
    String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
    send(LLOBSendWrap.from(action, data, id));
    return id;
  }

  /** 文件相关 */
  public static class File {

    private File() {
    }

    /** 上传群文件 */
    public static String sendUploadFile(Long groupId, String name, String folder, String file)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendFileGroupUpload sendGroupUploadFile =
        new LLOBSendFileGroupUpload()
          .setGroupId(groupId)
          .setFile(file)
          .setName(name)
          .setFolderId(folder);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.File.UPLOAD_GROUP_FILE.getApiUrl(), sendGroupUploadFile, id
        )
      );
      return id;
    }

    /** 群文件转永久 */
    @Deprecated(since = "开发中")
    public static String sendUploadFileSetForever(Long groupId, String fileId)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendFileGroupSetForever sendFileGroupSetForever =
        new LLOBSendFileGroupSetForever()
          .setGroupId(groupId)
          .setFileId(fileId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.File.SET_GROUP_FILE_FOREVER.getApiUrl(), sendFileGroupSetForever, id
        )
      );
      return id;
    }

    /** 删除群文件 */
    public static String sendDeleteFile(Long groupId, String fileId)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendFileGroupDelete sendMsgDeleteFile =
        new LLOBSendFileGroupDelete()
          .setGroupId(groupId)
          .setFileId(fileId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.File.DELETE_GROUP_FILE.getApiUrl(), sendMsgDeleteFile, id
        )
      );
      return id;
    }

    /** 移动群文件 */
    public static String sendMoveFile(
      Long groupId, String fileId, String parentDirectory, String targetDirectory
    ) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendFileGroupMove sendGroupMoveFile =
        new LLOBSendFileGroupMove()
          .setGroupId(groupId)
          .setFileId(fileId)
          .setParentDirectory(parentDirectory)
          .setTargetDirectory(targetDirectory);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.File.MOVE_GROUP_FILE.getApiUrl(), sendGroupMoveFile, id
        )
      );
      return id;
    }

    /** 创建群文件文件夹 */
    public static String sendCreateFileFolder(Long groupId, String name)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupCreateFileFolder sendGroupCreateFileFolder =
        new LLOBSendGroupCreateFileFolder()
          .setGroupId(groupId)
          .setName(name);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.File.CREATE_GROUP_FILE_FOLDER.getApiUrl(), sendGroupCreateFileFolder, id
        )
      );
      return id;
    }

    /** 删除群文件文件夹 */
    public static String sendDeleteFileFolder(Long groupId, String folderId)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupDeleteFileFolder sendMsgDeleteFileFolder =
        new LLOBSendGroupDeleteFileFolder()
          .setGroupId(groupId)
          .setFolderId(folderId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.File.DELETE_GROUP_FOLDER.getApiUrl(), sendMsgDeleteFileFolder, id
        )
      );
      return id;
    }

    /** 获取群文件系统信息 */
    public static String sendFileGroupGetSystemInfo(Long groupId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendFileGroupGetSystemInfo sendFileGroupGetSystemInfo =
        new LLOBSendFileGroupGetSystemInfo().setGroupId(groupId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.File.GET_GROUP_FILE_SYSTEM_INFO.getApiUrl(), sendFileGroupGetSystemInfo, id
        )
      );
      return id;
    }

    /** 获取群根目录文件列表 */
    public static String sendGetRootFiles(Long groupId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendFileGroupGetRoot sendGroupGetRootFiles =
        new LLOBSendFileGroupGetRoot().setGroupId(groupId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.File.GET_GROUP_ROOT_FILES.getApiUrl(), sendGroupGetRootFiles, id
        )
      );
      return id;
    }

    /** 获取群子目录文件列表 */
    public static String sendGetFilesByFolder(Long groupId, String folderId)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendFileGetGroupByFolder sendGroupGetFilesByFolder =
        new LLOBSendFileGetGroupByFolder()
          .setGroupId(groupId)
          .setFolderId(folderId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.File.GET_GROUP_FILES_BY_FOLDER.getApiUrl(), sendGroupGetFilesByFolder, id
        )
      );
      return id;
    }

    /** 重命名群文件文件夹名 */
    public static String sendRenameFilesFolder(
      Long groupId, String folderId, String newFolderName
    ) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendFileGroupRenameFolder sendGroupRenameFilesFolder =
        new LLOBSendFileGroupRenameFolder()
          .setGroupId(groupId)
          .setFolderId(folderId)
          .setNewFolderName(newFolderName);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.File.RENAME_GROUP_FILE_FOLDER.getApiUrl(), sendGroupRenameFilesFolder, id
        )
      );
      return id;
    }

    /** 获取群文件资源链接 */
    public static String sendGetFileUrl(Long groupId, String fileId)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendFileGroupGetUrl sendGroupGetFileUrl =
        new LLOBSendFileGroupGetUrl()
          .setGroupId(groupId)
          .setFileId(fileId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.File.GET_GROUP_FILE_URL.getApiUrl(), sendGroupGetFileUrl, id
        )
      );
      return id;
    }


    /** 获取私聊文件资源链接 */
    public static String sendGetPrivateFileUrl(Long userId, String fileId)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendUserGetPrivateFileUrl sendUserGetPrivateFileUrl =
        new LLOBSendUserGetPrivateFileUrl()
          .setUserId(userId)
          .setFileId(fileId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.File.GET_PRIVATE_FILE_URL.getApiUrl(), sendUserGetPrivateFileUrl, id
        )
      );
      return id;
    }

    /** 上传私聊文件 */
    public static String sendUploadPrivateFile(Long userId, String file, String name)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendFileUploadPrivate sendUserUploadPrivateFile =
        new LLOBSendFileUploadPrivate()
          .setUserId(userId)
          .setFile(file)
          .setName(name);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.File.UPLOAD_PRIVATE_FILE.getApiUrl(), sendUserUploadPrivateFile, id
        )
      );
      return id;
    }

    /** 上传闪传文件 */
    public static String sendUploadFlashFile(String title, String file)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendFileUploadFlash sendOtherUploadFlashFile =
        new LLOBSendFileUploadFlash()
          .setTitle(title)
          .setFile(file);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.File.UPLOAD_FLASH_FILE.getApiUrl(), sendOtherUploadFlashFile, id
        )
      );
      return id;
    }

    /** 下载闪传文件 */
    public static String sendDownloadFlashFile(String shareLink, String fileSetId)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendFileDownloadFlash sendDownloadFlashFile =
        new LLOBSendFileDownloadFlash()
          .setShareLink(shareLink)
          .setFileSetId(fileSetId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.File.DOWNLOAD_FLASH_FILE.getApiUrl(), sendDownloadFlashFile, id
        )
      );
      return id;
    }

    /** 获取闪传文件信息 */
    public static String sendGetFlashFileInfo(String shareLink, String fileSetId)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendFileGetFlashInfo sendGetFlashFileInfo =
        new LLOBSendFileGetFlashInfo()
          .setShareLink(shareLink)
          .setFileSetId(fileSetId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.File.GET_FLASH_FILE_INFO.getApiUrl(), sendGetFlashFileInfo, id
        )
      );
      return id;
    }

    /** 下载文件到bot所在 */
    public static String sendDownloadFile(
      String url, String base64, String name, List<String> headers
    ) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendFileDownload sendDownloadFile =
        new LLOBSendFileDownload()
          .setUrl(url)
          .setBase64(base64)
          .setName(name)
          .setHeaders(headers);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.File.DOWNLOAD_FILE.getApiUrl(), sendDownloadFile, id
        )
      );
      return id;
    }

  }

  /** 好友 */
  public static class Friend {

    private Friend() {
    }

    /** 删除好友 */
    public static String sendDeleteFriend(Long userId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendUserDeleteFriend sendUserDeleteFriend =
        new LLOBSendUserDeleteFriend().setUserId(userId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Friend.DELETE_FRIEND.getApiUrl(), sendUserDeleteFriend, id
        )
      );
      return id;
    }

    /** 好友戳一戳（双击头像） */
    public static String sendFriendPoke(Long userId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendUserFriendPoke sendUserFriendPoke =
        new LLOBSendUserFriendPoke().setUserId(userId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Friend.FRIEND_POKE.getApiUrl(), sendUserFriendPoke, id
        )
      );
      return id;
    }

    /** 获取好友列表 */
    public static String sendGetFriendList(boolean noCache) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendUserGetFriendList sendUserGetFriendList =
        new LLOBSendUserGetFriendList().setNoCache(noCache);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Friend.GET_FRIEND_LIST.getApiUrl(), sendUserGetFriendList, id
        )
      );
      return id;
    }

    /** 获取好友列表（带分组） */
    public static String sendGetFriendsWithCategory() throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Friend.GET_FRIENDS_WITH_CATEGORY.getApiUrl(),
          new LLOBSendUserGetFriendsWithCategory(),
          id
        )
      );
      return id;
    }

    /** 获取我赞过谁列表 */
    public static String sendGetProfileLike(Integer start, Integer count)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendUserGetProfileLike sendUserGetProfileLike =
        new LLOBSendUserGetProfileLike()
          .setStart(start)
          .setCount(count);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Friend.GET_PROFILE_LIKE.getApiUrl(), sendUserGetProfileLike, id
        )
      );
      return id;
    }

    /** 获取谁赞过我列表 */
    public static String sendGetProfileLikeMe(Integer start, Integer count)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendUserGetProfileLikeMe sendUserGetProfileLikeMe =
        new LLOBSendUserGetProfileLikeMe()
          .setStart(start)
          .setCount(count);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Friend.GET_PROFILE_LIKE_ME.getApiUrl(), sendUserGetProfileLikeMe, id
        )
      );
      return id;
    }

    /** 获取QQ头像 */
    public static String sendGetQQAvatar(Long userId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendUserGetQQAvatar sendUserGetQQAvatar =
        new LLOBSendUserGetQQAvatar().setUserId(userId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Friend.GET_QQ_AVATAR.getApiUrl(), sendUserGetQQAvatar, id
        )
      );
      return id;
    }

    /** 获取官方机器人QQ号范围 */
    public static String sendGetRobotUinRange() throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Friend.GET_ROBOT_UIN_RANGE.getApiUrl(), new LLOBSendUserGetRobotUinRange(), id
        )
      );
      return id;
    }

    /** 获取好友或群友信息 */
    public static String sendGetStrangerInfo(Long userId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendUserGetStrangerInfo sendUserGetStrangerInfo =
        new LLOBSendUserGetStrangerInfo().setUserId(userId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Friend.GET_STRANGER_INFO.getApiUrl(), sendUserGetStrangerInfo, id
        )
      );
      return id;
    }

    /** 发送好友赞载体 */
    public static String sendLike(Long userId, Integer times) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendUserLike sendUserLike =
        new LLOBSendUserLike()
          .setUserId(userId)
          .setTimes(times);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Friend.SEND_LIKE.getApiUrl(), sendUserLike, id
        )
      );
      return id;
    }

    /** 处理加好友请求 */
    public static String sendSetFriendAddRequest(String flag, Boolean approve, String remark)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendUserSetFriendAddRequest sendUserSetFriendAddRequest =
        new LLOBSendUserSetFriendAddRequest()
          .setFlag(flag)
          .setApprove(approve)
          .setRemark(remark);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Friend.SET_FRIEND_ADD_REQUEST.getApiUrl(), sendUserSetFriendAddRequest, id
        )
      );
      return id;
    }

    /** 移动好友分组 */
    public static String sendSetFriendCategory(Long userId, Long categoryId)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendUserSetFriendCategory sendUserSetFriendCategory =
        new LLOBSendUserSetFriendCategory()
          .setUserId(userId)
          .setCategoryId(categoryId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Friend.SET_FRIEND_CATEGORY.getApiUrl(), sendUserSetFriendCategory, id
        )
      );
      return id;
    }

    /** 修改好友备注 */
    public static String sendSetFriendRemark(Long userId, String remark)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendUserSetFriendRemark sendUserSetFriendRemark =
        new LLOBSendUserSetFriendRemark()
          .setUserId(userId)
          .setRemark(remark);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Friend.SET_FRIEND_REMARK.getApiUrl(), sendUserSetFriendRemark, id
        )
      );
      return id;
    }

    /** 设置QQ头像 */
    public static String sendSetQQAvatar(String file) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendUserSetQQAvatar sendUserSetQQAvatar =
        new LLOBSendUserSetQQAvatar()
          .setFile(file);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Friend.SET_QQ_AVATAR.getApiUrl(), sendUserSetQQAvatar, id
        )
      );
      return id;
    }


  }

  /** 群相关 */
  public static class Group {

    private Group() {
    }

    /** 删除群精华消息 */
    public static String sendDeleteEssenceMsg(Integer messageId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupDeleteEssenceMsg sendGroupDeleteEssenceMsg =
        new LLOBSendGroupDeleteEssenceMsg()
          .setMessageId(messageId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.DELETE_ESSENCE_MSG.getApiUrl(), sendGroupDeleteEssenceMsg, id
        )
      );
      return id;
    }


    /** 获取群@全体成员剩余次数 */
    public static String sendGetAtAllRemain(Long groupId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupGetAtAllRemain sendGroupGetAtAllRemain =
        new LLOBSendGroupGetAtAllRemain()
          .setGroupId(groupId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.GET_GROUP_AT_ALL_REMAIN.getApiUrl(), sendGroupGetAtAllRemain, id
        )
      );
      return id;
    }

    /** 获取群精华消息 */
    public static String sendGetEssenceMsgList(Long groupId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupGetEssenceMsgList sendGroupGetEssenceMsgList =
        new LLOBSendGroupGetEssenceMsgList()
          .setGroupId(groupId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.GET_ESSENCE_MSG_LIST.getApiUrl(), sendGroupGetEssenceMsgList, id
        )
      );
      return id;
    }


    /** 获取被禁言群员列表 */
    public static String sendGetShutList(Long groupId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupGetGroupShutList sendGroupGetGroupShutList =
        new LLOBSendGroupGetGroupShutList().setGroupId(groupId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.GET_GROUP_SHUT_LIST.getApiUrl(), sendGroupGetGroupShutList, id
        )
      );
      return id;
    }

    /** 获取群荣誉信息 */
    public static String sendGetHonorInfo(Long groupId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupGetHonorInfo sendGroupGetHonorInfo =
        new LLOBSendGroupGetHonorInfo().setGroupId(groupId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.GET_GROUP_HONOR_INFO.getApiUrl(), sendGroupGetHonorInfo, id
        )
      );
      return id;
    }

    /** 获取已过滤的加群通知 */
    public static String sendGetIgnoreAddRequest(Long groupId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupGetIgnoreAddRequest sendGroupGetIgnoreAddRequest =
        new LLOBSendGroupGetIgnoreAddRequest().setGroupId(groupId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.GET_GROUP_IGNORE_ADD_REQUEST.getApiUrl(), sendGroupGetIgnoreAddRequest, id
        )
      );
      return id;
    }

    /** 获取群信息 */
    public static String sendGetInfo(Long groupId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupGetInfo sendGroupGetGroupInfo =
        new LLOBSendGroupGetInfo().setGroupId(groupId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.GET_GROUP_INFO.getApiUrl(), sendGroupGetGroupInfo, id
        )
      );
      return id;
    }

    /** 获取群列表 */
    public static String sendGetList(Boolean noCache) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupGetList sendGroupGetList =
        new LLOBSendGroupGetList().setNoCache(noCache);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.GET_GROUP_LIST.getApiUrl(), sendGroupGetList, id
        )
      );
      return id;
    }

    /** 获取群成员信息 */
    public static String sendGetMemberInfo(Long groupId, Long userId)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupGetMemberInfo sendGroupGetMemberInfo =
        new LLOBSendGroupGetMemberInfo()
          .setGroupId(groupId)
          .setUserId(userId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.GET_GROUP_MEMBER_INFO.getApiUrl(), sendGroupGetMemberInfo, id
        )
      );
      return id;
    }

    /** 获取群成员列表 */
    public static String sendGetMemberList(Long groupId, Boolean noCache)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupGetMemberList sendGroupGetMemberList =
        new LLOBSendGroupGetMemberList()
          .setGroupId(groupId)
          .setNoCache(noCache);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.GET_GROUP_MEMBER_LIST.getApiUrl(), sendGroupGetMemberList, id
        )
      );
      return id;
    }

    /** 获取群公告 */
    public static String sendGetNotice(Long groupId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupGetNotice sendGroupGetNotice =
        new LLOBSendGroupGetNotice().setGroupId(groupId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.GET_GROUP_NOTICE.getApiUrl(), sendGroupGetNotice, id
        )
      );
      return id;
    }


    /** 获取群系统消息 */
    public static String sendGetSystemMsg(Long groupId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupGetSystemMsg sendGroupGetSystemMsg =
        new LLOBSendGroupGetSystemMsg().setGroupId(groupId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.GET_GROUP_SYSTEM_MSG.getApiUrl(), sendGroupGetSystemMsg, id
        )
      );
      return id;
    }

    /** 发送群公告 */
    public static String sendNotice(Long groupId, String content, String image)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupNotice sendGroupNotice =
        new LLOBSendGroupNotice()
          .setGroupId(groupId)
          .setContent(content)
          .setImage(image);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.SEND_GROUP_NOTICE.getApiUrl(), sendGroupNotice, id
        )
      );
      return id;
    }

    /** 群员戳一戳（双击头像） */
    public static String sendPoke(Long groupId, Long userId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupPoke sendGroupPoke =
        new LLOBSendGroupPoke()
          .setGroupId(groupId)
          .setUserId(userId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.GROUP_POKE.getApiUrl(), sendGroupPoke, id
        )
      );
      return id;
    }


    /** 处理加群请求／邀请 */
    public static String sendSetAddRequest(String flag, Boolean approve, String reason)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupSetAddRequest sendGroupSetAddRequest =
        new LLOBSendGroupSetAddRequest()
          .setFlag(flag)
          .setApprove(approve)
          .setReason(reason);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.SET_GROUP_ADD_REQUEST.getApiUrl(), sendGroupSetAddRequest, id
        )
      );
      return id;
    }

    /** 群组设置管理员 */
    public static String sendSetAdmin(Long groupId, Long userId, Boolean enable)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupSetAdmin sendGroupSetAdmin =
        new LLOBSendGroupSetAdmin()
          .setGroupId(groupId)
          .setUserId(userId)
          .setEnable(enable);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.SET_GROUP_ADMIN.getApiUrl(), sendGroupSetAdmin, id
        )
      );
      return id;
    }

    /** 设群组单人禁言 */
    public static String sendSetBan(Long groupId, Long userId, Integer duration)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupSetBan sendGroupSetBan =
        new LLOBSendGroupSetBan()
          .setGroupId(groupId)
          .setUserId(userId)
          .setDuration(duration);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.SET_GROUP_BAN.getApiUrl(), sendGroupSetBan, id
        )
      );
      return id;
    }

    /** 设置群名片（群备注） */
    public static String sendSetCard(Long groupId, Long userId, String card)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupSetCard sendGroupSetCard =
        new LLOBSendGroupSetCard()
          .setGroupId(groupId)
          .setUserId(userId)
          .setCard(card);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.SET_GROUP_CARD.getApiUrl(), sendGroupSetCard, id
        )
      );
      return id;
    }

    /** 设置群精华消息 */
    public static String sendSetEssenceMsg(Integer messageId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupSetEssenceMsg sendGroupSetEssenceMsg =
        new LLOBSendGroupSetEssenceMsg()
          .setMessageId(messageId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.SET_ESSENCE_MSG.getApiUrl(), sendGroupSetEssenceMsg, id
        )
      );
      return id;
    }

    /** 群组踢人 */
    public static String sendSetKick(Long groupId, Long userId, Boolean rejectAddRequest)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupSetKick sendGroupSetKick =
        new LLOBSendGroupSetKick()
          .setGroupId(groupId)
          .setUserId(userId)
          .setRejectAddRequest(rejectAddRequest);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.SET_GROUP_KICK.getApiUrl(), sendGroupSetKick, id
        )
      );
      return id;
    }

    /** 退出群组 */
    public static String sendSetLeave(Long groupId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupSetLeave sendGroupSetLeave =
        new LLOBSendGroupSetLeave().setGroupId(groupId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.SET_GROUP_LEAVE.getApiUrl(), sendGroupSetLeave, id
        )
      );
      return id;
    }

    /** 设置群消息接受方式 */
    public static String sendSetMsgMask(Long groupId, Integer mark)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupSetMsgMask sendGroupSetMsgMask =
        new LLOBSendGroupSetMsgMask()
          .setGroupId(groupId)
          .setMark(mark);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.SET_GROUP_MSG_MASK.getApiUrl(), sendGroupSetMsgMask, id
        )
      );
      return id;
    }

    /** 设置群名 */
    public static String sendSetName(Long groupId, String groupName)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupSetName sendGroupSetName =
        new LLOBSendGroupSetName()
          .setGroupId(groupId)
          .setGroupName(groupName);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.SET_GROUP_NAME.getApiUrl(), sendGroupSetName, id
        )
      );
      return id;
    }

    /** 设置群备注 */
    public static String sendSetRemark(Long groupId, String remark)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupSetRemark sendGroupSetRemark =
        new LLOBSendGroupSetRemark()
          .setGroupId(groupId)
          .setRemark(remark);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.SET_GROUP_REMARK.getApiUrl(), sendGroupSetRemark, id
        )
      );
      return id;
    }

    /** 设置群组专属头衔 */
    public static String sendSetSpecialTitle(Long groupId, Long userId, String specialTitle)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupSetSpecialTitle sendGroupSetTitle =
        new LLOBSendGroupSetSpecialTitle()
          .setGroupId(groupId)
          .setUserId(userId)
          .setSpecialTitle(specialTitle);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.SET_GROUP_SPECIAL_TITLE.getApiUrl(), sendGroupSetTitle, id
        )
      );
      return id;
    }

    /** 群组全员禁言 */
    public static String sendSetWholeBan(Long groupId, Boolean enable)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupSetWholeBan sendGroupSetWholeBan =
        new LLOBSendGroupSetWholeBan()
          .setGroupId(groupId)
          .setEnable(enable);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.SET_GROUP_WHOLE_BAN.getApiUrl(), sendGroupSetWholeBan, id
        )
      );
      return id;
    }

    /** 群打卡 */
    public static String sendSign(Long groupId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendGroupSign sendGroupSign =
        new LLOBSendGroupSign().setGroupId(groupId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Group.SEND_GROUP_SIGN.getApiUrl(), sendGroupSign, id
        )
      );
      return id;
    }

  }

  /** 消息相关 */
  public static class Msg {

    private Msg() {
    }

    /** 发送私聊消息 */
    public static String sendPrivate(Long qqId, List<LLOBMsgPart> message)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendMsgPrivate sendMsgPrivate =
        new LLOBSendMsgPrivate()
          .setUserId(qqId)
          .setMessage(message);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Msg.SEND_PRIVATE_MSG.getApiUrl(), sendMsgPrivate, id
        )
      );
      return id;
    }

    /** 发送群消息 */
    public static String sendGroup(Long groupId, List<LLOBMsgPart> message)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendMsgGroup sendMsgGroup =
        new LLOBSendMsgGroup()
          .setGroupId(groupId)
          .setMessage(message);
      send(LLOBSendWrap.from(LLOBAPIType.Msg.SEND_GROUP_MSG.getApiUrl(), sendMsgGroup, id));
      return id;
    }

    /** 删除消息 */
    public static String sendDelete(Integer messageId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendMsgDelete sendMsgDelete =
        new LLOBSendMsgDelete()
          .setMessageId(messageId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Msg.DELETE_MSG.getApiUrl(), sendMsgDelete, id
        )
      );
      return id;
    }

    /** 转发单条好友消息 */
    public static String sendForwardFriendSingle(Long userId, String messageId)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendMsgForwardFriendSingle sendMsgForwardFriendSingle =
        new LLOBSendMsgForwardFriendSingle()
          .setUserId(userId)
          .setMessageId(messageId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Msg.FORWARD_FRIEND_SINGLE_MSG.getApiUrl(), sendMsgForwardFriendSingle, id
        )
      );
      return id;
    }

    /** 转发单条群消息 */
    public static String sendForwardGroupSingle(Long groupId, String messageId)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendMsgForwardGroupSingle sendMsgForwardGroupSingle =
        new LLOBSendMsgForwardGroupSingle()
          .setGroupId(groupId)
          .setMessageId(messageId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Msg.FORWARD_GROUP_SINGLE_MSG.getApiUrl(), sendMsgForwardGroupSingle, id
        )
      );
      return id;
    }

    /** 获取消息 */
    public static String sendGet(String messageId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendMsgGet sendMsgGet = new LLOBSendMsgGet().setMessageId(messageId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Msg.GET_MSG.getApiUrl(), sendMsgGet, id
        )
      );
      return id;
    }

    /** 获取消息文件详情 */
    public static String sendGetFile(String file) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendMsgGetFile sendMsgGetFile = new LLOBSendMsgGetFile().setFile(file);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Msg.GET_FILE.getApiUrl(), sendMsgGetFile, id
        )
      );
      return id;
    }

    /** 获取转发消息 */
    public static String sendGetForward(String messageId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendMsgGetForwardMsg sendMsgGetForward =
        new LLOBSendMsgGetForwardMsg()
          .setMessageId(messageId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Msg.GET_FORWARD_MSG.getApiUrl(), sendMsgGetForward, id
        )
      );
      return id;
    }

    /** 获取好友消息历史记录 */
    public static String sendGetFriendHistory(
      Long userId, Long messageSeq, Integer count, Boolean reverseOrder
    ) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendMsgGetFriendHistory sendMsgGetFriendHistory =
        new LLOBSendMsgGetFriendHistory()
          .setUserId(userId)
          .setMessageSeq(messageSeq)
          .setCount(count)
          .setReverseOrder(reverseOrder);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Msg.GET_FRIEND_MSG_HISTORY.getApiUrl(), sendMsgGetFriendHistory, id
        )
      );
      return id;
    }

    /** 获取群消息历史记录 */
    public static String sendGetGroupHistory(Long groupId, Long messageSeq, Integer count)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendMsgGetGroupHistory sendMsgGetGroupHistory =
        new LLOBSendMsgGetGroupHistory()
          .setGroupId(groupId)
          .setMessageSeq(messageSeq)
          .setCount(count);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Msg.GET_GROUP_MSG_HISTORY.getApiUrl(), sendMsgGetGroupHistory, id
        )
      );
      return id;
    }

    /** 获取图片 */
    public static String sendGetImage(String file) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendMsgGetImage sendMsgGetImage = new LLOBSendMsgGetImage().setFile(file);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Msg.GET_IMAGE.getApiUrl(), sendMsgGetImage, id
        )
      );
      return id;
    }

    /** 获取语音 */
    public static String sendGetRecord(String file) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendMsgGetRecord sendMsgGetRecord = new LLOBSendMsgGetRecord().setFile(file);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Msg.GET_RECORD.getApiUrl(), sendMsgGetRecord, id
        )
      );
      return id;
    }

    /** 发送群AI语音 */
    public static String sendGroupAiRecord(
      Long groupId, String text, String character, Integer chatType
    ) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendMsgGroupAiRecord sendMsgGroupAiRecord =
        new LLOBSendMsgGroupAiRecord()
          .setGroupId(groupId)
          .setText(text)
          .setCharacter(character)
          .setChatType(chatType);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Msg.SEND_GROUP_AI_RECORD.getApiUrl(), sendMsgGroupAiRecord, id
        )
      );
      return id;
    }

    /** 标记消息为已读 */
    public static String sendMarkAsRead(Integer messageId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendMsgMarkAsRead sendMsgMarkAsRead = new LLOBSendMsgMarkAsRead().setMessageId(messageId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Msg.MARK_MSG_AS_READ.getApiUrl(), sendMsgMarkAsRead, id
        )
      );
      return id;
    }

    /** 表情回应消息 */
    public static String sendSetEmojiLike(Integer messageId, String emojiId)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendMsgSetEmojiLike sendMsgSetEmojiLike =
        new LLOBSendMsgSetEmojiLike()
          .setMessageId(messageId)
          .setEmojiId(emojiId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Msg.SET_MSG_EMOJI_LIKE.getApiUrl(), sendMsgSetEmojiLike, id
        )
      );
      return id;
    }

    /** 取消表情回应消息 */
    public static String sendCancelEmojiLike(Integer messageId, String emojiId)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendMsgUnsetEmojiLike sendMsgCancelEmojiLike =
        new LLOBSendMsgUnsetEmojiLike()
          .setMessageId(messageId)
          .setEmojiId(emojiId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Msg.UNSET_MSG_EMOJI_LIKE.getApiUrl(), sendMsgCancelEmojiLike, id
        )
      );
      return id;
    }

    /** 上传私聊文件 */
    public static String sendVoiceToText(Integer messageId) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendMsgVoiceToText sendMsgVoiceToText =
        new LLOBSendMsgVoiceToText()
          .setMessageId(messageId);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Msg.VOICE_MSG_TO_TEXT.getApiUrl(), sendMsgVoiceToText, id
        )
      );
      return id;
    }
  }

  /** 其他 */
  public static class Other {

    private Other() {
    }

    /** 获取收藏表情 */
    public static String sendFetchCustomFace() throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Other.FETCH_CUSTOM_FACE.getApiUrl(), new LLOBSendOtherFetchCustomFace(), id
        )
      );
      return id;
    }

    /** 获取群AI角色列表 */
    public static String sendGetAiCharacters(Long groupId, Integer chatType)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendOtherGetAiCharacters sendGetAiCharacters =
        new LLOBSendOtherGetAiCharacters()
          .setGroupId(groupId)
          .setChatType(chatType);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Other.GET_AI_CHARACTERS.getApiUrl(), sendGetAiCharacters, id
        )
      );
      return id;
    }


    /** 获取推荐表情 */
    public static String sendGetRecommendFace(String word) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendOtherGetRecommendFace sendGetRecommendFace =
        new LLOBSendOtherGetRecommendFace().setWord(word);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Other.GET_RECOMMEND_FACE.getApiUrl(), sendGetRecommendFace, id
        )
      );
      return id;
    }

    /** 获取图片Rkey */
    public static String sendGetRkey() throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Other.GET_RKEY.getApiUrl(), new LLOBSendOtherGetRkey(), id
        )
      );
      return id;
    }

    /** OCR图片 */
    public static String sendOcrImage(String image) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendOtherOcrImage sendOtherOcrImage = new LLOBSendOtherOcrImage().setImage(image);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Other.OCR_IMAGE.getApiUrl(), sendOtherOcrImage, id
        )
      );
      return id;
    }

    /** 发送Protobuf数据包 */
    @Deprecated(since = "开发中")
    public static String sendSendProtobuf(String cmd, String hex) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendOtherSendProtobuf sendOtherSendProtobuf =
        new LLOBSendOtherSendProtobuf()
          .setCmd(cmd)
          .setHex(hex);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Other.SEND_PROTOBUF.getApiUrl(), sendOtherSendProtobuf, id
        )
      );
      return id;
    }

  }

  /** 系统 */
  public static class System {

    private System() {
    }

    /** 清理缓存 */
    @Deprecated(since = "LLOneBot 5.0+")
    public static String sendCleanCache() throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      send(
        LLOBSendWrap.from(
          LLOBAPIType.System.CLEAN_CACHE.getApiUrl(), new LLOBSendSystemCleanCache(), id
        )
      );
      return id;
    }

    /** 获取 Cookies */
    public static String sendGetCookies(String domain) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendSystemGetCookies sendSystemGetCookies =
        new LLOBSendSystemGetCookies()
          .setDomain(domain);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.System.GET_COOKIES.getApiUrl(), sendSystemGetCookies, id
        )
      );
      return id;
    }

    /** 获取登录信息 */
    public static String sendGetLoginInfo() throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      send(
        LLOBSendWrap.from(
          LLOBAPIType.System.GET_LOGIN_INFO.getApiUrl(), new LLOBSendSystemGetLoginInfo(), id
        )
      );
      return id;
    }

    /** 获取运行状态 */
    public static String sendGetStatus() throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      send(
        LLOBSendWrap.from(
          LLOBAPIType.System.GET_STATUS.getApiUrl(), new LLOBSendSystemGetStatus(), id
        )
      );
      return id;
    }

    /** 获取版本信息 */
    public static String sendGetVersionInfo() throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      send(
        LLOBSendWrap.from(
          LLOBAPIType.System.GET_VERSION_INFO.getApiUrl(), new LLOBSendSystemGetVersionInfo(), id
        )
      );
      return id;
    }

    /** 设置在线状态 */
    public static String sendSetOnlineStatus(
      Integer status, Integer extStatus, Integer batteryStatus
    ) throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendSystemSetOnlineStatus sendSystemSetOnlineStatus =
        new LLOBSendSystemSetOnlineStatus()
          .setStatus(status)
          .setExtStatus(extStatus)
          .setBatteryStatus(batteryStatus);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.System.SET_ONLINE_STATUS.getApiUrl(), sendSystemSetOnlineStatus, id
        )
      );
      return id;
    }

    /** 重启 OneBot */
    @Deprecated(since = "LLOneBot 5.0+")
    public static String sendSetRestart() throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      send(
        LLOBSendWrap.from(
          LLOBAPIType.System.SET_RESTART.getApiUrl(), new LLOBSendSystemSetRestart(), id
        )
      );
      return id;
    }

  }

  /** 未分类 */
  public static class Unclassified {

    private Unclassified() {
    }

    /** 检查是否可以发送图片 */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendCanSendImage() throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Unclassified.CAN_SEND_IMAGE.getApiUrl(), new LLOBSendUnclassifiedCanSendImage(), id
        )
      );
      return id;
    }

    /** 检查是否可以发送语音 */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendCanSendVoice() throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Unclassified.CAN_SEND_VOICE.getApiUrl(), new LLOBSendUnclassifiedCanSendVoice(), id
        )
      );
      return id;
    }

    /** 获取QQ相关接口凭证 */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendGetCredential() throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Unclassified.GET_CREDENTIAL.getApiUrl(), new LLOBSendUnclassifiedGetCredential(), id
        )
      );
      return id;
    }

    /** 获取 CSRF Token */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendGetCSRFToken() throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Unclassified.GET_CSRF_TOKEN.getApiUrl(), new LLOBSendUnclassifiedGetCsrfToken(), id
        )
      );
      return id;
    }

    /** 群组匿名 */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendSetGroupAnonymous(Long groupId, Boolean enable)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendUnclassifiedSetGroupAnonymous sendUnclassifiedSetGroupAnonymous =
        new LLOBSendUnclassifiedSetGroupAnonymous()
          .setGroupId(groupId)
          .setEnable(enable);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Unclassified.SET_GROUP_ANONYMOUS.getApiUrl(), sendUnclassifiedSetGroupAnonymous, id
        )
      );
      return id;
    }

    /** 群组匿名用户禁言 */
    @Deprecated(since = "OneBot-11协议兼容，不确定是否可用")
    public static String sendSetGroupAnonymousBan(Long groupId, String flag, Integer duration)
      throws JsonProcessingException {
      String id = MiraBotSnowflakeUtil.Singleton.getInstance().nextIdStr();
      LLOBSendUnclassifiedSetGroupAnonymousBan sendUnclassifiedSetGroupAnonymousBan =
        new LLOBSendUnclassifiedSetGroupAnonymousBan()
          .setGroupId(groupId)
          .setFlag(flag)
          .setDuration(duration);
      send(
        LLOBSendWrap.from(
          LLOBAPIType.Unclassified.SET_GROUP_ANONYMOUS_BAN.getApiUrl(), sendUnclassifiedSetGroupAnonymousBan, id
        )
      );
      return id;
    }

  }

}
