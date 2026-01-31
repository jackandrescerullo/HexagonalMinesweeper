This game is a hexagonal minesweeper game, and it has 2 possible modes
an easy mode or a hard mode. The way that you can do this is by
providing in the command line either the word 'easy' or the word 'hard'
You win by flagging every mine on the board, and you lose if you accidentally
uncover a mine.
A black tile represents a mine, and you only see this if you lose.
A red tile is a flagged tile, and you can flag a tile by right clicking
on a mouse.
A gray tile represents a tile that has not been uncovered, and a white
tile is a tile that has been uncovered, and it has either a number attached to it
if it has that number of neighbors as mines, or if none of the neighbors are
mines than it does not have a number attached to it.
In the top left corner, you are able to see how many mines you have left to flag,
and in the top middle of the game you are able to see how many seconds have elapsed since
you revealed your first mine.

The way that I worked the game logic was by having a main class called HexMineManager
with subclasses representing the gameboard, which is a 1D array of Tile object, and a Tile object,
which represents the state of each Tile. I didn't like any of the indexing that I saw online
so I made 2 different indexing methods that seemed pretty intuitive to me. The main indexing method that
I used only used 1 integer to represent the index, and it started in the top left of a hexagonal grid and 
as you increase column in each row, or as you increase row, the index increases by 1 until you get to the bottom
right of the hexagonal grid. The other indexing method that I made was a pretty intuitive row column indexing method
where you would just see the row that a tile is in, and which column in that row it is in. The methods that I made behind
this relied on the fact that the number of rows in a hexagonal grid is 2 * width_of_grid - 1, and that in the top half,
the size of a row increases by one each row you go down, and in the bottom half, the size of a row decreases by one each
row you go down. My floodfill method was recursive, and I just used booleans to see if a tile is hidden, flagged, a mine,
and I used an int to represent the number of mine neighbors a tile has. I just used a Random object to make an array of
a given size that contains random indexes up to the size of my board.

With my GUI it was a lot less complicated, as my row column indexing method made it pretty easy to plot my grid. I used the fact
that as you increase a row by one, then you increase y and decrease x if it is in the top half, and increase y and increase x if it is
in the bottom half. More simply, that there is an offset every time you go down a row and keep the column constant. As you increase a column,
the y position of the hexagon is constant, and only the x increases. My game logic was built into my handle-click-at, becase the game logic
was pretty simple after all of my helper methods, and I used drawPolygon to draw my hexagons. My GUI was organized by BorderLayout and GridLayout
the full game, and timer+mine information component respecively.
I couldn't really find any bugs, however I didn't really have time to make a reset button for the game, or an easier way to chose
if you are playing easy mode or hardmode, so keep that in mind. I also had trouble tuning the difficulty of easy or hardmode because
the hexagonal grid is less "connected" that a normal minesweeper grid, so it is either way too easy, or you hit a mine on the first
tile you uncover.