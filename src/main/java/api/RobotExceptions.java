package api;

public final class RobotExceptions {
    private RobotExceptions() {
    }

    /** The robot has not been placed on the table yet. */
    public static class NotPlacedException extends RuntimeException {
        public NotPlacedException() {
            super("Robot is not on the table");
        }
    }

    /** The requested place or move would put the robot off the table. */
    public static class OffTableException extends RuntimeException {
        public OffTableException(String message) {
            super(message);
        }
    }

    /** The request body is missing required values. */
    public static class InvalidRequestException extends RuntimeException {
        public InvalidRequestException(String message) {
            super(message);
        }
    }
}
