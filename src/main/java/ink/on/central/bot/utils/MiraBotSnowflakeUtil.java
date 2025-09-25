package ink.on.central.bot.utils;

import ink.on.central.bot.exception.MiraBotRuntimeException;

/**
 * MiraBot 雪花算法工具类
 *
 * @author BGLuminous
 * @version 1.0.0-20250919
 * @since 1.0.0-20250919
 */
public class MiraBotSnowflakeUtil {
  private Long centerId;
  private Long workerId;
  private Long sequence;

  private Long lastTimestamp = -1L;

  private MiraBotSnowflakeUtil() {
    setCenterId(1L).setWorkerId(1L).setSequence(1L);
  }

  public MiraBotSnowflakeUtil(Long centerId, Long workerId, Long sequence) {
    setCenterId(centerId).setWorkerId(workerId).setSequence(sequence);
  }

  public MiraBotSnowflakeUtil setCenterId(Long centerId) {
    if (centerId > ~(-1L << 5L) || centerId < 0) {
      throw new MiraBotRuntimeException("CenterId 应该介于 0~31 当前为: %s".formatted(centerId));
    }
    this.centerId = centerId;
    return this;
  }

  public MiraBotSnowflakeUtil setWorkerId(Long workerId) {
    if (workerId > ~(-1L << 5L) || workerId < 0) {
      throw new MiraBotRuntimeException("WorkerId 应该介于 0~31, 当前为: %s".formatted(workerId));
    }
    this.workerId = workerId;
    return this;
  }

  public MiraBotSnowflakeUtil setSequence(Long sequence) {
    this.sequence = sequence;
    return this;
  }

  private long tilNextMillis(long lastTimestamp) {
    long timestamp = System.currentTimeMillis();
    while (timestamp <= lastTimestamp) {
      timestamp = System.currentTimeMillis();
    }
    return timestamp;
  }

  public synchronized long nextId() {
    long timestamp = System.currentTimeMillis();
    if (timestamp < lastTimestamp) {
      throw new MiraBotRuntimeException(
        "发生时间回溯! 偏移值: %s".formatted(lastTimestamp - timestamp)
      );
    }
    if (lastTimestamp == timestamp) {
      sequence = (sequence + 1) & ~(-1L << 12L);
      if (sequence == 0) {
        timestamp = tilNextMillis(lastTimestamp);
      }
    } else {
      sequence = 0L;
    }
    lastTimestamp = timestamp;
    return ((timestamp - 1288834974657L) << 22L) | (centerId << 17L) | (workerId << 12L) | sequence;
  }

  public String nextIdStr() {
    return String.valueOf(nextId());
  }

  public static class Singleton {

    public static MiraBotSnowflakeUtil getInstance() {
      return Holder.INSTANCE;
    }

    private static class Holder {
      private static final MiraBotSnowflakeUtil INSTANCE = new MiraBotSnowflakeUtil(0L, 0L, 0L);
    }

  }

}
