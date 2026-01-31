/**
 * Jack Cerullo
 * December 2nd 2025
 * CS251
 * This file is my GUI code, and also the code to run the
 * game loop for my full Hexagonal minesweeper game
 */

import java.awt.*;
import javax.swing.*;
/**
 * This is the class for the whole gui and game loop
 * of my hexagonal minesweeper game.
 */
public class HexMineGUI extends JFrame {
    private HexMineManager manager;
    private GamePanel gamePanel;
    private Point[] hexagonCenters;
    private double hexRadius;

    private boolean timerStarted = false;
    private Timer gameTimer;
    private int elapsedSeconds;
    private JLabel minesLabel;
    private JLabel timerLabel;
    /*
    This is a private class to represent the panel of my
    game itself in the gui */
    private class GamePanel extends JPanel {
        private HexMineManager manager;

        public GamePanel(HexMineManager manager) {
            this.manager = manager;
    
            // mouse listener for clicks
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    handleClick(e);
                }
            });
        }
        /*
        this is my logic for clicking, and it works by checking the distance
        of the mouse from the center of each mine, to find if a user clicked on a
        mine, and which mine they clicked on. */
        private void handleClick(java.awt.event.MouseEvent e) {
            if (hexagonCenters == null) return;
    
            Point click = e.getPoint();
            double minDistance = Double.MAX_VALUE;
            int minI = -1;
    
            for (int i = 0; i < hexagonCenters.length; i++) {
                Point p = hexagonCenters[i];
                double distance = click.distance(p);
                if (distance < minDistance) {
                    minDistance = distance;
                    minI = i;
                }
            }
            /*
            this is logic for repaining, updating the timer and mines remaining label,
            and halting the game. */
            if (minDistance <= hexRadius)
            {
                if (!timerStarted) {
                    startTimer();
                    timerStarted = true; 
                }               
                if (SwingUtilities.isRightMouseButton(e)) {
                    manager.toggleFlagged(minI);
                } else if (SwingUtilities.isLeftMouseButton(e)) {
                    manager.uncoverTile(minI);
                }
                updateMinesLabel();
                repaint();

                if (!manager.gameStatus().equals("IN_PROGRESS")) {
                    stopTimer();
                    JOptionPane.showMessageDialog(this, "YOU " + manager.gameStatus() + "!");
                }
            }
        }
        
        
        /*
        thus is how i painted my full gameboard, and i split it apart into lots
        of helper functions to simplify */
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            int width = manager.getBoard().getBoardWidth();
            int totalTiles = manager.getTileNum();
            int maxRowLength = 2 * width - 1;
            hexagonCenters = new Point[totalTiles];
            int totalRows = 2 * width - 1;

            // find hexwidth based on panel size
            double hexWidth = getWidth() / (1.5 * maxRowLength + 0.5);
            double hexHeight = getHeight() / (Math.sqrt(3) * totalRows);
            double hexSize = Math.min(hexWidth / 2, hexHeight / Math.sqrt(3));
            hexRadius = hexSize;
            // draw tiles
            for (int i = 0; i < totalTiles; i++) {
                int[] rc = manager.getBoard().getRowColFromIndex(i);
                Point p = hexToPixel(rc[0], rc[1], width);
                drawHex(g, p.x, p.y, hexSize, i);
                hexagonCenters[i] = p;

            }
        }
        /*
        this helper function uses the geometry of a hexagon, namely how going down
        the rows changes the x and y position of the first index in each row,
        and returns the pixel coordinates in a Point onject of the
        center of a hexagon */
        private Point hexToPixel(int row, int col, int boardWidth) {
            double hexApothem = Math.sqrt(3)*0.5*hexRadius;
            double x;
            double y;
            y = hexRadius;
            for (int i = 0; i < row; i++) {
                y += 1.5*hexRadius;
            }
            if (row < boardWidth) {
                x = boardWidth*hexApothem;
                for (int i = 0; i < row; i++) {
                    x -= hexApothem;
                }
                for (int i = 0; i < col; i++) {
                    x += 2*hexApothem;
                }
            }
            else {
                x = 2*hexApothem;
                for (int i = boardWidth; i < row; i++) {
                    x += hexApothem;
                }
                for (int i = 0; i < col; i++) {
                    x += 2*hexApothem;
                }
            }
            return new Point((int) x, (int) y);
        }
        /*
        this draws a single pointy tophexagon by using the draw polygon 
        function and 6 points that are an equal angle from each other*/
        private void drawHex(Graphics g, int x, int y, double hexSize, int tileIndex) {
            int[] xPoints = new int[6];
            int[] yPoints = new int[6];
        
            for (int i = 0; i < 6; i++) {
                double angle = Math.PI / 180 * (60 * i - 30); // torated because pointy top
                xPoints[i] = x + (int) (hexSize * Math.cos(angle));
                yPoints[i] = y + (int) (hexSize * Math.sin(angle));
            }
        
            // inner part of hex
            HexMineManager.Tile tile = manager.getBoard().getTile(tileIndex);
            if (tile.getFlagged()) g.setColor(Color.RED);
            else if (tile.getHidden()) g.setColor(Color.LIGHT_GRAY);
            else if (tile.getMine()) g.setColor(Color.BLACK);
            else g.setColor(Color.WHITE);
            g.fillPolygon(xPoints, yPoints, 6);

            // border
            g.setColor(Color.DARK_GRAY);
            g.drawPolygon(xPoints, yPoints, 6);

            // draw number
            if (!tile.getHidden() && !tile.getMine() && tile.getNeighbors() > 0) {
                g.setColor(Color.BLACK);
                g.setFont(new Font("Arial", Font.BOLD, (int)(hexSize * 0.8)));
                g.drawString("" + tile.getNeighbors(), x - 4, y + 4);
            }

            // g.fillRect(x, y, 5, 5);
        }


        
    }
    /**
     * This is a constructor for a HexMineGUI object, and it instantializes the pieces
     * timers, and game manager, and organizes the full GUI. The game logic is built into
     * the handle click at.
     * @param radius, radius of the grid
     * @param numMines, number of mines to include
     */
    public HexMineGUI(int radius, int numMines) {
        super("Hexagonal Minesweeper");
        manager = new HexMineManager(radius, numMines);
        gamePanel = new GamePanel(manager);
        
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new GridLayout(1, 2));

        minesLabel = new JLabel("Mines left: "+ manager.getRemainingMines());
        timerLabel = new JLabel("Time: 0");

        infoPanel.add(minesLabel);
        infoPanel.add(timerLabel);

        setLayout(new BorderLayout());
        add(gamePanel, BorderLayout.CENTER);
        add(infoPanel, BorderLayout.NORTH);
        // timer
        gameTimer = new Timer(1000, e -> {
            elapsedSeconds++;
            timerLabel.setText("Time: " + elapsedSeconds);
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 800);
        setVisible(true);
    }
    /*
     * Starts the timer
     */
    private void startTimer() {
        gameTimer.start();
    }
    /*
    stops the timer */
    private void stopTimer() {
        gameTimer.stop();
    }
    /*
    updates the mines remaining label */
    private void updateMinesLabel() {
        minesLabel.setText("Mines left: " + manager.getRemainingMines());
    }
    /*
    unused, however it gets teh manager object */
    private HexMineManager getManager() {
            return manager;
    }
    /**
     * Runable file to make the game playable,
     * takes command line arguments representing if a player
     * wants to play the easy mode or hard mode.
     * @param args, either 'easy' or 'hard'
     */
    public static void main(String[] args) {
        if (args.length > 0) {
            if (args[0].equals("easy")) {
                new HexMineGUI(4, 7);
            }
            else if (args[0].equals("hard")) {
                new HexMineGUI(7, 20);
            }
        }
    }
}
