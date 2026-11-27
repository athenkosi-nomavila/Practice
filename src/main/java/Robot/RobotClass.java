package Robot;

import Enum.Direction;

public class RobotClass {
        int x_Coordinate;
        int y_Coordinate;
        Direction facing;

        public String getReport() {
            return getX_Coordinate() + "," + getY_Coordinate() + "," + getFacing();
        }

        public int getX_Coordinate() {
            return x_Coordinate;
        }

        public int getY_Coordinate() {
            return y_Coordinate;
        }

        public Direction getFacing() {
            return facing;
        }

        public void setX_Coordinate(int x_Coordinate) {
            this.x_Coordinate = x_Coordinate;
        }

        public void setY_Coordinate(int y_Coordinate) {
            this.y_Coordinate = y_Coordinate;
        }

        public void setFacing(Direction facing) {
            this.facing = facing;
        }
}
