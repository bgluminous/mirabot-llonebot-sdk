package ink.on.central.bot.exception;

/**
 * MiraBot异常
 *
 * @author BGLuminous
 * @since 1.0.0-20250519
 * @version 1.0.0-20250519
 */
public class MiraBotException extends Exception {

  /**
   * Constructs a new exception with the specified detail message.  The
   * cause is not initialized, and may subsequently be initialized by
   * a call to {@link #initCause}.
   *
   * @param message the detail message. The detail message is saved for
   *                later retrieval by the {@link #getMessage()} method.
   */
  public MiraBotException(String message) {
    super(message);
  }

}
