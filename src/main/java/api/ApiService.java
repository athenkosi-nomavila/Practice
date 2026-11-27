package api;

import Enum.Direction;
import Robot.RobotClass;
import Table.TableClass;
import org.springframework.stereotype.Service;

@Service
public class ApiService {
    public enum Result { OK, INVALID, OFF_TABLE }

    private final TableClass table;
    private final RobotClass robot = new RobotClass();

    public ApiService() {
        this(new TableClass(5, 5));
    }

    public ApiService(TableClass table) {
        this.table = table;
        this.table.setIsRobotOnTable(false);
    }

    public String execute(String instructions) {
        String command = instructions.trim().toLowerCase();
        String[] splitInstructions = command.split(" ");

        if (splitInstructions[0].equals("place")) {
            if (placeRobot(instructions) == Result.OFF_TABLE) {
                return "Position is off the table";
            }
        } else if (command.equals("report") && isRobotOnTable()) {
            return report();
        } else if (command.equals("move")) {
            if (moveRobot() == Result.OFF_TABLE) {
                return "Robot would fall off the table";
            }
        } else if (command.equals("left") || command.equals("right")) {
            changeDirection(command);
        }
        return "";
    }

    public String report() {
        return robot.getReport();
    }

    public boolean isRobotOnTable() {
        return table.getIsRobotOnTable();
    }

    public Result changeDirection(String command) {
        String turn = command.trim().toLowerCase();
        if (!table.getIsRobotOnTable() || !(turn.equals("left") || turn.equals("right"))) {
            return Result.INVALID;
        }

        Direction current = robot.getFacing();
        robot.setFacing(turn.equals("left") ? current.left() : current.right());
        return Result.OK;
    }

    public Result moveRobot() {
        if (!table.getIsRobotOnTable()) {
            return Result.INVALID;
        }

        Direction facing = robot.getFacing();
        int newX_Coordinate = robot.getX_Coordinate() + facing.getDx();
        int newY_Coordinate = robot.getY_Coordinate() + facing.getDy();

        if (!isWithinBounds(newX_Coordinate, newY_Coordinate, table)) {
            return Result.OFF_TABLE;
        }

        robot.setX_Coordinate(newX_Coordinate);
        robot.setY_Coordinate(newY_Coordinate);
        return Result.OK;
    }

    public Result placeRobot(String command) {
        String[] splitInstructions = command.trim().toLowerCase().split(" ");

        if (splitInstructions.length != 3 || !splitInstructions[0].equals("place")) {
            return Result.INVALID;
        }

        Direction direction = parseDirection(splitInstructions[2]);
        if (direction == null) {
            return Result.INVALID;
        }

        String[] coords = splitInstructions[1].split(",");
        if (coords.length != 2) {
            return Result.INVALID;
        }

        int x_Coordinate;
        int y_Coordinate;
        try {
            x_Coordinate = Integer.parseInt(coords[0]);
            y_Coordinate = Integer.parseInt(coords[1]);
        } catch (NumberFormatException e) {
            return Result.INVALID;
        }

        if (!isWithinBounds(x_Coordinate, y_Coordinate, table)) {
            return Result.OFF_TABLE;
        }

        robot.setX_Coordinate(x_Coordinate);
        robot.setY_Coordinate(y_Coordinate);
        robot.setFacing(direction);
        table.setIsRobotOnTable(true);
        return Result.OK;
    }

    private static Direction parseDirection(String direction) {
        for (Direction d : Direction.values()) {
            if (d.name().equalsIgnoreCase(direction)) {
                return d;
            }
        }
        return null;
    }

    public static boolean isWithinBounds(int x_Coordinate, int y_Coordinate, TableClass table) {
        boolean isXWithinBounds = x_Coordinate >= 0 && x_Coordinate < table.getWidth();
        boolean isYWithinBounds = y_Coordinate >= 0 && y_Coordinate < table.getHeight();

        return isXWithinBounds && isYWithinBounds;
    }
}
