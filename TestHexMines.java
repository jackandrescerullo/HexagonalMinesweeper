/**
 * Jack Cerullo
 * CS251
 * 11-21-25
 * This file is to test my HexMineManager file, and it does all of it 
 * in the main method taking no arguments.
 */
/**
 * Class for testing HexMineManager
 */
public class TestHexMines {
    /**
     * This method tests the functionality of my hexMinemanager at different
     * sizes.
     * @param args, takes no arguments
     */
    public static void main(String[] args) {
        System.out.println("Test first manager");
        HexMineManager m1 = new HexMineManager(10, 6);
        testManager(m1);
        System.out.println("Test second manager");
        HexMineManager m2 = new HexMineManager(7, 15);
        testManager(m2);
        System.out.println("Test first manager again");
        testManager(m1);
    }
    /*
    my test manager tests uncovering and flagging at different indexes using my indexing
    method and checks for out of bounds exceptions to see if my indexing works you can also
    see that when i uncover a mine, every mine is displayed which shows that my manager
    knows when i am uncovering a mine.*/
    private static void testManager(HexMineManager m) {

        System.out.println("initial board:");
        System.out.println(m);

        System.out.println("uncover index 5");
        m.uncoverTile(5);
        System.out.println(m);

        System.out.println("toggle flag at index 12");
        m.toggleFlagged(12);
        System.out.println(m);

        System.out.println("uncover index 20");
        m.uncoverTile(20);
        System.out.println(m);

        System.out.println("toggle flag at index 3");
        m.toggleFlagged(3);
        System.out.println(m);

        System.out.println("uncover index 0");
        m.uncoverTile(0);
        System.out.println(m);

        System.out.println("toggle flag at index 5 (flag on an uncovered?)");
        m.toggleFlagged(5);
        System.out.println(m);

        System.out.println("uncover index 12");
        m.uncoverTile(12);
        System.out.println(m);

        System.out.println("uncover index 3");
        m.uncoverTile(3);
        System.out.println(m);

        System.out.println("uncover index 35 (if exists)");
        try {
            m.uncoverTile(35);
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }
        System.out.println(m);

        System.out.println("toggle flag on an out-of-bounds index (99)");
        try {
            m.toggleFlagged(99);
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }
        System.out.println(m);
    }}
