package Table;

public class TableClass {
        final int width;
        final int height;
        boolean isRobotOnTable;

        public TableClass(int width, int height) {
            this.width = width;
            this.height = height;
        }

        public int getWidth() {
            return width;
        }

        public int getHeight() {
            return height;
        }

        public boolean getIsRobotOnTable() {
            return isRobotOnTable;
        }

        public void setIsRobotOnTable(boolean isOnTable) {
            this.isRobotOnTable = isOnTable;
        }
}
