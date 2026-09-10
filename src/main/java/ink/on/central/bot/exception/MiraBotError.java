package ink.on.central.bot.exception;

/**
 * MiraBot错误
 *
 * @author BGLuminous
 * @version 1.0.0-20250519
 * @since 1.0.0-20250519
 */
public class MiraBotError extends RuntimeException {

  /**
   * Constructs a new error with the specified detail message.  The
   * cause is not initialized, and may subsequently be initialized by
   * a call to {@link #initCause}.
   *
   * @param message the detail message. The detail message is saved for
   *                later retrieval by the {@link #getMessage()} method.
   */
  public MiraBotError(String message) {
    super(message);
  }

}
