package ink.on.central.bot.exception;

/**
 * MiraBot运行时异常
 *
 * @author BGLuminous
 * @version 1.0.0-20250519
 * @since 1.0.0-20250519
 */
public class MiraBotRuntimeException extends RuntimeException {

  /**
   * Constructs a new runtime exception with the specified detail message.
   * The cause is not initialized, and may subsequently be initialized by a
   * call to {@link #initCause}.
   *
   * @param message the detail message. The detail message is saved for
   *                later retrieval by the {@link #getMessage()} method.
   */
  public MiraBotRuntimeException(String message) {
    super(message);
  }
  
}

