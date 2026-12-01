package api.dto;

import Enum.Direction;

public record RobotPosition(int x, int y, Direction facing) {
}
