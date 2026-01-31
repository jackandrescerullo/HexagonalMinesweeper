/**
 * Jack Cerullo
 * CS251
 * 11-21-25
 * This is the file that holds my game logic for hexagonal
 * minesweeper, and it in all held in one class called
 * hexminemanager.
 */

import java.util.ArrayList;
import java.util.Collection;
import java.util.Random;
/**
 * Outer class for my hexagonal minesweeper logic
 */
public class HexMineManager {
    private final Board board;
    /*
     * This is an inner class to represent a single tile, and it
    holds the parameters that a tile would hold
     */
    public class Tile {
        private boolean mine;
        private boolean flagged;
        private boolean hidden;
        private int neighbors;
        /**
         * Constructor for a tile object, takes a boolean representing if
         * the tile is a mine or not.
         * @param mine - boolean representing mine
         */
        public Tile(boolean mine) {
            this.mine = mine;
            flagged = false;
            hidden = true;
            neighbors = 0;
        }
        /**
         * Gets if a tile is a mine
         * @return, boolean representing if tile is mine
         */
        public boolean getMine() {
            return this.mine;
        }
        /**
         * Toggles if a tile is a mine
         */
        public void toggleMine() {
            mine = !mine;
        }
        /**
         * Gets if a tile is flagged
         * @return, boolean representing if tile is flagged
         */
        public boolean getFlagged() {
            return this.flagged;
        }
        /**
         * Toggles if tile is flagged
         */
        public void toggleFlagged() {
            flagged = !flagged;
        }
        /**
         * gets if tile is hidden (not uncovered)
         * @return, boolean representing if tile is hidden
         */
        public boolean getHidden() {
            return hidden;
        }
        /**
         * makes a tile not hidden
         */
        public void reveal() {
            hidden = false;
        }
        /**
         * gets the number of neighbors that are mines that
         *  a tile has
         * @return, int representing the number of mine neighbors
         * a tile has
         */
        public int getNeighbors() {
            return neighbors;
        }
        /**
         * sets the number of neighbors a tile has
         * @param n, number of neighbors to set
         */
        public void setNeighbors(int n) {
            neighbors = n;
        }
    }
    /*
    inner public class representing a gameboard
    with a bunch of useful methods for the gameboard */
    public class Board {
        private final int boardWidth;
        // might be unnecessary variable, but i want to keep it
        private int numMines;    
        private final Tile board[];
        private final int mineCoords[];
        /**
         * Constructs a Board object
         * @param boardWidth, represents width of hexagonal board
         * @param numMines, represents number of mines a board will have
         */
        public Board(int boardWidth, int numMines) {
            this.boardWidth = boardWidth;
            this.numMines = numMines;

            /*
            I am using a fomula that you can come up with inductively
            by starting with a width of 1, and adding additional number
            for each tile. My method works by starting with a width of 1,
            and for a width  of 2 the tile number is 1 + (2 + 2 + 2).
            For a width of 3, the tile number is 1 + (2 + 2 + 2) + (3 + 2 + 2 + 2 + 3),
            for a width of 4: 1 + (2 + 2 + 2) + (3 + 2 + 2 + 2 + 3) + 
            (4 + 2 + 2 + 2 + 2 + 2 + 4),
            and so on. This leads to a general formula for a with n,
            if f(n) represents the number of tiles then
            f(n) = (2 * n) + (2 * (2 * n - 3)) + f(n-1), where f(1) = 1. Solving this recurrence relation,
            you get 
            f(n) = 2n + 2(2n - 3) + f(n-1) 
            = 2n + 4n - 6 + f(n-1)
            = 6n - 6 + f(n-1)
            = 6(n-1) + f(n-1)
            = 6(n-1) + 6(n-2) + ... + 6 + 1
            = 3n(n-1) + 1
             */
            int tileNum = getTileNum();
            board = new Tile[tileNum];
            Random random = new Random();
            mineCoords = random.ints(0, tileNum).distinct().limit(numMines).toArray();
            for (int i = 0 ; i < tileNum; i++) {
                board[i] = new Tile(false);
            }
            for (int i = 0; i < numMines; i++) {
                board[mineCoords[i]].toggleMine();
            }

        }
        /**
         * gets a tile on the board at a given index
         * @param i, index to get
         * @return, Tile at i
         */
        public Tile getTile(int i) {
            return board[i];
        }
        /**
         * toggles if Tile at index is flagged
         * @param i, index of Tile
         */
        public void toggleFlagged(int i) {
            board[i].toggleFlagged();
        }
        /**
         * gets the coordinates of all mines on a board
         * @return int[] containing all coordinates of mines
         */
        public int[] getMineCoords() {
            return mineCoords;
        }
        /**
         * gets the width of a board
         * @return, int representign width of board
         */
        public int getBoardWidth() {
            return boardWidth;
        }
        /**
         * gets the number of total tiles in a board,
         * same formula as above.
         * @return, int representing number of tiles a board has
         */
        public int getTileNum() {
            return 3*boardWidth*(boardWidth-1) + 1;        
        }
        /**
         * gets the indexes of every neighbor, mine or not, for a given tile
         * @param i index of tile
         * @return Collection of indexes of neighbors
         */
        public Collection<Integer> getNeighborIndexes(int i) {
            /*
            i check all cases for the bottom and top halfs by using row/column conversions
            to my indexing method */
            int row = getRowColFromIndex(i)[0];
            int col = getRowColFromIndex(i)[1];
            ArrayList<Integer> neighbors = new ArrayList<>();
            int rowSize = (row < boardWidth) ? (boardWidth + row) : (3*boardWidth - 2 - row);
            // left
            if (col > 0) neighbors.add(getIndexFromRowCol(row, col-1));
            // right
            if (col < rowSize - 1) neighbors.add(getIndexFromRowCol(row, col+1));
            // top half
            if (row < boardWidth - 1) {
                // top-left
                if (row > 0 && col-1 >= 0) neighbors.add(getIndexFromRowCol(row-1, col-1));
            
                // top-right
                int topRowSize = boardWidth + (row-1);
                if (row > 0 && col < topRowSize) neighbors.add(getIndexFromRowCol(row-1, col));
            
                // bottom-left
                neighbors.add(getIndexFromRowCol(row+1, col));
            
                // bottom-right
                neighbors.add(getIndexFromRowCol(row+1, col+1));
            }
            else if (row == boardWidth - 1) {
                int neighborRowSize = 2*boardWidth -1;
                if (row > 0 && col-1 >= 0) neighbors.add(getIndexFromRowCol(row-1, col-1)); // top left
                if (row > 0 && col < neighborRowSize) neighbors.add(getIndexFromRowCol(row-1, col)); // top right
                if (row + 1 < 2*boardWidth - 1 && col > 0) neighbors.add(getIndexFromRowCol(row+1, col-1)); // bottom left
                if (row + 1 < 2*boardWidth - 1) neighbors.add(getIndexFromRowCol(row+1, col)); // bottom right

            }
            else {
                neighbors.add(getIndexFromRowCol(row-1, col));               // top left
                neighbors.add(getIndexFromRowCol(row-1, col+1)); // top right
                if (row + 1 < 2*boardWidth - 1 && col > 0) neighbors.add(getIndexFromRowCol(row+1, col-1)); // bottom left
                if (row + 1 < 2*boardWidth - 1) neighbors.add(getIndexFromRowCol(row+1, col)); // bottom right
            }
        
            /* deleting out of bounds neighbors */
            for (int j = neighbors.size() - 1; j >= 0; j--) {
                if (neighbors.get(j) == -1) {
                    neighbors.remove(j);
                }
            }
            return neighbors;
        }
        /*
        converts from row/col to my indexing */
        public int getIndexFromRowCol(int row, int col) {       
            /*
            this works by using the fact that the shart of each row
            gets offset by the length of the previous row beforehand,
            and uses the simplication of the formula for the sum
            of numbers up to n-1, which is where the row*(row-1)/2
            comes in. */
            int i;
            if (row <= boardWidth) {
                int rowStart = row * boardWidth + (row * (row - 1)) / 2;
                i = rowStart + col;
            }
            else {
                int totalTiles = getTileNum();
                int bottomStart = (totalTiles + 2 * boardWidth - 1) / 2;
                int rowStart = bottomStart;
                for (int r = boardWidth; r < row; r++) {
                    rowStart += (3 * boardWidth - 2 - r);
                }
                i = rowStart + col;
            }
            if (i < 0 || i >= getTileNum()) {
                return -1;
            } else {
                return i;
            }
        }
        /* this works by traversing the rows of
        my hexagonal grid, and then by getting the column inside of a given row
        based on the  
        starting index of the row, and the index you are given*/
        /*
        converts fro my indexing to row/col */
        public  int[] getRowColFromIndex(int i) {
            if (i >= getTileNum() || i < 0) {
                return new int[] {};
            }
            int iRow = 0;
            int iCol = 0;
            // top half, same as to string
            for (int row = 0; row < boardWidth; row++) {
                int rowStart = row * boardWidth + (row * (row - 1))/2;
                if (i >= rowStart) {
                    iRow = row;
                    iCol = i-rowStart;
                } else {
                    break;
                }
            }
            // bottom half, same as to string
            for (int row = boardWidth; row < 2 * boardWidth - 1; row++) {
                int bottomStart = (getTileNum() + 2 * boardWidth - 1)/2;
                int rowStart = bottomStart;
                for (int j = 0; j < row - boardWidth; j++) {
                    rowStart += 2*boardWidth-2 - j;
                }
                if (i >= rowStart) {
                    iRow = row;
                    iCol = i-rowStart;
                }
                else {
                    break;
                }
            }
            return new int[] {iRow, iCol};
        }
        
    }
    
    /**
     * Constructs a new HexMineManager object
     * @param boardSize, size of board
     * @param numMines, number of mines in game
     */
    public HexMineManager(int boardSize, int numMines) {
        board = new Board(boardSize, numMines);
    }
    /**
     * returns the Board object for a game
     * @return, Board representing game.
     */
    public Board getBoard() {
        return board;
    }
    /**
     * Toggles if a Tile on the board at a given index
     * is flagged
     * @param i
     */

    /** Gets the total number of tiles in a board
     * @return int of total number of tiles
     */
    public int getTileNum() {
        return board.getTileNum();
    }
    public void toggleFlagged(int i) {
        board.toggleFlagged(i);
    }
    /**
     * Uncovers a tile, and either reveals mines,
     * reveals number of neighbors that are mines, or floodfills
     * until hitting a tile with neighbors.
     * @param i, index to uncover.
     */
    public void uncoverTile(int i) {
        Tile tile = board.getTile(i);
        int mineCounter = 0;
        for (int mineI : board.getNeighborIndexes(i)) {
            if (board.getTile(mineI).getMine()) {
                mineCounter++;
            }
        }
        if (i >= 0 && i < board.getTileNum() && tile.getHidden()) {
            if (tile.getMine()) {
                for (int mineI = 0; mineI < board.getMineCoords().length; mineI++) {
                    board.getTile(board.getMineCoords()[mineI]).reveal();
                }
            } else if (mineCounter > 0) {
                tile.reveal();
                tile.setNeighbors(mineCounter);
            } else {
                for (int neighborI : board.getNeighborIndexes(i)) {
                    tile.reveal();
                    uncoverTile(neighborI);
                }
            }
        }
    }
    /**
     * Returns a string representation of the game
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        int width = board.getBoardWidth();
        int tiles = board.getTileNum();
        /*
        This whole method of looping over is pretty complicated,
        but i go row by row and use the fact that in the top half,
        the number of rows is equal to the width of the grid,
        and that the size of each row starts at the width,
        and increases by 1 every level that you go down. */
        // top half
        for (int row = 0; row < width; row++) {
            for (int i = 0; i < width - row - 1; i++) {
                sb.append(' ');
            }
            int rowStart = row * width + (row * (row - 1))/2;
            int numTilesInRow = width + row;
            for (int i = rowStart; i < rowStart + numTilesInRow; i++) {
                // System.out.println(i);

                if (board.getTile(i).getFlagged()) {
                    sb.append('F');
                }
                else if (board.getTile(i).getHidden()) {
                    sb.append('*');
                }
                else if (board.getTile(i).getMine()) {
                    sb.append('M');
                } else {
                    sb.append(board.getTile(i).getNeighbors());
                }
                sb.append(' ');
            }
            sb.append('\n');
        }
        // System.out.println("");
        /*
        This is the same principle as the top half, however i have a bottom
        starting index to make things simpler that uses the number of tiles
        to find, and then i go down the remaining rows. */

        // bottom half
        for (int row = width; row < 2*width - 1; row++) {
            for (int i = 0; i < row - width + 1; i++) {
                sb.append(' ');
            }
            int numTilesInRow = 2 * width - 2 - row + width;
            int bottomStart = (tiles + 2 * width - 1)/2;
            int rowStart = bottomStart;
            for (int i = 0; i < row - width; i++) {
                rowStart += 2*width-2 - i;
            }
            for(int i = rowStart; i < rowStart+numTilesInRow; i++) {
                // System.out.println(i);

                if (board.getTile(i).getFlagged()) {
                    sb.append('F');
                }
                else if (board.getTile(i).getHidden()) {
                    sb.append('*');
                }
                else if (board.getTile(i).getMine()) {
                    sb.append('M');
                } else {
                    sb.append(board.getTile(i).getNeighbors());
                }
                sb.append(' ');
            }
            sb.append('\n');
            }
        sb.append('\n');
        String solution = solution();
        return sb.toString() + '\n' + solution;
    }
    /* this was a method that would just show the board with all mine locations
    for testing purposes */
    private String solution() {        
        StringBuilder sb = new StringBuilder();
        int width = board.getBoardWidth();
        int tiles = board.getTileNum();
        for (int row = 0; row < width; row++) {
            for (int i = 0; i < width - row - 1; i++) {
                sb.append(' ');
            }
            int rowStart = row * width + (row * (row - 1))/2;
            int numTilesInRow = width + row;
            for (int i = rowStart; i < rowStart + numTilesInRow; i++) {
                // System.out.println(i);

                if (board.getTile(i).getFlagged()) {
                    sb.append('F');
                }
                else if (board.getTile(i).getMine()) {
                    sb.append('M');
                } else {
                    sb.append('o');
                }
                sb.append(' ');
            }
            sb.append('\n');
        }
        // bottom half
        for (int row = width; row < 2*width - 1; row++) {
            for (int i = 0; i < row - width + 1; i++) {
                sb.append(' ');
            }
            int numTilesInRow = 2 * width - 2 - row + width;
            int bottomStart = (tiles + 2 * width - 1)/2;
            int rowStart = bottomStart;
            for (int i = 0; i < row - width; i++) {
                rowStart += 2*width-2 - i;
            }
            for(int i = rowStart; i < rowStart+numTilesInRow; i++) {
                // System.out.println(i);

                if (board.getTile(i).getFlagged()) {
                    sb.append('F');
                }
                else if (board.getTile(i).getMine()) {
                    sb.append('M');
                } else {
                    sb.append('o');
                }
                sb.append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
    /**
     * gets the number of remaining mines
     * @return num of remaining mines
     */
    public int getRemainingMines() {
        int remainingMines = 0;
        for (int i : getBoard().getMineCoords()) {
            if (!getBoard().getTile(i).getFlagged()) {
                remainingMines++;
            }
        }
        return remainingMines;
    }
    /**
     * gets a string representing the status of the game,
     * IN_PROGRESS is in progress, LOSE is the player lose,
     * and WIN is the player won.
     * @return
     */
    public String gameStatus() {
        for (int i : getBoard().getMineCoords()) {
            if (!getBoard().getTile(i).getFlagged() && !getBoard().getTile(i).getHidden()) {
                return "LOSE";
            }
        }
        if (getRemainingMines() == 0) {
            return "WIN";
        }
        else {
            return "IN_PROGRESS";
        }
    }
    
}