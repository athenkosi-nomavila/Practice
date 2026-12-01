package api;

import Enum.Direction;
import Robot.RobotClass;
import Table.TableClass;
import api.RobotExceptions.NotPlacedException;
import api.RobotExceptions.OffTableException;
import api.dto.RobotPosition;
import api.dto.TurnRequest.Turn;
import org.springframework.stereotype.Service;

/**
 * Holds the single robot shared by every client. Methods are synchronized so
 * that concurrent clients cannot interleave a read and a write of its position.
 */
@Service
public class ApiService {
    private final TableClass table;
    private final RobotClass robot = new RobotClass();

    public ApiService() {
        this(new TableClass(5, 5));
    }

    public ApiService(TableClass table) {
        this.table = table;
        this.table.setIsRobotOnTable(false);
    }

    public synchronized RobotPosition report() {
        requireOnTable();
        return position();
    }

    /** Places the robot and returns true if it was not on the table before. */
    public synchronized boolean place(int x, int y, Direction facing) {
        if (!isWithinBounds(x, y, table)) {
            throw new OffTableException("Position is off the table");
        }

        boolean wasOnTable = table.getIsRobotOnTable();
        robot.setX_Coordinate(x);
        robot.setY_Coordinate(y);
        robot.setFacing(facing);
        table.setIsRobotOnTable(true);
        return !wasOnTable;
    }

    public synchronized void 2git ad  move() {
        requireOnTable();

        Direction facing = robot.getFacing();
        int newX_Coordinate = robot.getX_Coordinate() + facing.getDx();
        int newY_Coordinate = robot.getY_Coordinate() + facing.getDy();

        if (!isWithinBounds(newX_Coordinate, newY_Coordinate, table)) {
            throw new OffTableException("Robot would fall off the table");
        }

        robot.setX_Coordinate(newX_Coordinate);
        robot.setY_Coordinate(newY_Coordinate);
    }

    public synchronized void turn(Turn turn) {
        requireOnTable();

        Direction current = robot.getFacing();
        robot.setFacing(turn == Turn.LEFT ? current.left() : current.right());
    }

    public synchronized RobotPosition position() {
        return new RobotPosition(robot.getX_Coordinate(), robot.getY_Coordinate(), robot.getFacing());
    }

    private void requireOnTable() {
        if (!table.getIsRobotOnTable()) {
            throw new NotPlacedException();
        }
    }

    public static boolean isWithinBounds(int x_Coordinate, int y_Coordinate, TableClass table) {
        boolean isXWithinBounds = x_Coordinate >= 0 && x_Coordinate < table.getWidth();
        boolean isYWithinBounds = y_Coordinate >= 0 && y_Coordinate < table.getHeight();

        return isXWithinBounds && isYWithinBounds;
    }
}
