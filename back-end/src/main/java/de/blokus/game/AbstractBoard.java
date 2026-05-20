/**
 * @author sestreit
 */
package de.blokus.game;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract class for the board, it contains all common methods used in other board types
 * @author sestreit
 */
public abstract class AbstractBoard implements Board {

	protected final int sizeX;
	protected final int sizeY;
	protected final PlayerColor[][] board;

	protected AbstractBoard(int sizeX, int sizeY) {
		this.sizeX = sizeX;
		this.sizeY = sizeY;
		this.board = new PlayerColor[sizeX][sizeY];
	}
    
	//This method resets every cell of the board to null so the board starts empty.
	@Override
	public void initialize() {
		for (int i = 0; i < sizeX; i++) {
			for (int j = 0; j < sizeY; j++) {
				board[i][j] = null;
			}
		}
	}

	@Override
	public PlayerColor getOccupant(int x, int y) {
		return board[x][y];
	}

	@Override
	public boolean isInsideBounds(int x, int y) {
		return x >= 0 && x < sizeX && y >= 0 && y < sizeY;
	}

	@Override
	public int getWidth() {
		return sizeX;
	}

	@Override
	public int getHeight() {
		return sizeY;
	}

	@Override
	public void reset() {
		initialize();
	}

	/**
	 * This method checks if the move is valid and it places the piece
	 * @author sestreit
	 */
	public void move(Piece piece, int x, int y, Player player){
		if(isValidMove(piece, x, y, player)){
			placePiece(piece, x, y, player);
			player.setNumberOfRemainingPieces(player.getNumberOfRemainingPieces() - 1);
		}
	}

    /**
     * This method places the piece and marks it as places, it also tells that it's no longer the first move
     * @author sestreit
     */
    public void placePiece(Piece piece, int x, int y, Player player) {
        for (Point point : piece.getShape().getPointList()) {
            int px = x + point.getY(); // x is col, add col offset (Y)
            int py = y + point.getX(); // y is row, add row offset (X)
            board[px][py] = player.getColor();
        }
        piece.setPlaced(true);
        player.setFirstMove(false);
    }

	/**
	 * This method checks if the move is valid by checking
	 * if the piece is null, if it's already placed, if it
	 * touches the edge of another piece from the same color
	 * and if it has a corner contact with another piece
	 * from the same color. For the first move it also
	 * checks if the piece covers the starting corner of
	 * the player
	 * @author sestreit
	 */
    @Override
    public boolean isValidMove(Piece piece, int x, int y, Player player) {
        if (piece == null || player == null || piece.isPlaced()) {
            return false;
        }

        PlayerColor color = player.getColor();
        boolean hasCornerContact = false;

        for (Point point : piece.getShape().getPointList()) {
            int px = x + point.getY(); // x is col, add col offset (Y)
            int py = y + point.getX(); // y is row, add row offset (X)

            if (!isInsideBounds(px, py) || board[px][py] != null) {
                return false;
            }

            if (touchesOwnEdge(px, py, color)) {
                return false;
            }

            if (touchesOwnCorner(px, py, color)) {
                hasCornerContact = true;
            }
        }

        if (player.isFirstMove()) {
            return coversStartCoordinate(piece, x, y, color);
        }

        return hasCornerContact;
    }

	//@author sestreit
	/*This method controls if there is any valid move left
	for the player by iterating through all unplaced pieces and
	all their orientations and checking if any of them can be 
	placed on the board according to the rules.*/
	@Override
	public boolean hasValidMovesLeft(Player player) {
		if (player == null) {
			return false;
		}

		for (Piece piece : player.getUnplacedPlayerPieceList()) {
			List<Shape> orientations = getAllOrientations(piece.getShape());

			for (Shape orientation : orientations) {
				Piece candidate = new Piece(orientation, player.getColor());

				for (int x = 0; x < sizeX; x++) {
					for (int y = 0; y < sizeY; y++) {
						if (isValidMove(candidate, x, y, player)) {
							return true;
						}
					}
				}
			}
		}

		return false;
	}

	/**
	 * This method creates all 8 orientations (4 rotations + mirrored variants) without duplicates
	 * @author sestreit
	 */
	public List<Shape> getAllOrientations(Shape shape) {
		List<Shape> orientations = new ArrayList<>();

		Shape rotated = shape;
		for (int i = 0; i < 4; i++) {
			addIfNotPresent(rotated, orientations);
			addIfNotPresent(rotated.mirror(), orientations);
			rotated = rotated.rotate();
		}

		return orientations;
	}

	/**
	 * This method adds the shape to the List if its not a duplaicate
	 * @author sestreit
	 */
	private void addIfNotPresent(Shape shape, List<Shape> orientations) {
		for (Shape s : orientations) {
			if (sameShape(s, shape)) {
				return;
			}
		}
		orientations.add(shape);
	}

	/**
	 * This method checks if two shapes are the same
	 * @author sestreit
	 */
	private boolean sameShape(Shape a, Shape b){
		return shapeToString(a).equals(shapeToString(b));
	}

	/**
	 * This method converts a shape to a String
	 * @author sestreit
	 */
	private String shapeToString(Shape shape){
		if (shape == null){
			return "";
		}
    
    	List<Point> points = shape.getPointList();
    	int maxX = 0, maxY = 0;
    	for (Point p : points) {
        	maxX = Math.max(maxX, p.getX());
        	maxY = Math.max(maxY, p.getY());
    	}

    	StringBuilder sb = new StringBuilder();
    	for (int y = 0; y <= maxY; y++) {
        	for (int x = 0; x <= maxX; x++) {
            	boolean isPoint = false;
            	for (Point p : points) {
                	if (p.getX() == x && p.getY() == y) {
                    	isPoint = true;
                    	break;
                	}
            	}
            	sb.append(isPoint ? "X" : ".");
        	}
        	sb.append("|"); 
    	}
    	return sb.toString();
	}

    /**
     * This method checks if the coordinates touch the edge
     * of another coordinate from the same color
     * @author sestreit
     */
	protected boolean touchesOwnEdge(int x, int y, PlayerColor color) {
		int[][] directions = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };
		for (int[] dir : directions) {
			int nx = x + dir[0];
			int ny = y + dir[1];
			if (isInsideBounds(nx, ny) && board[nx][ny] == color) {
				return true;
			}
		}
		return false;
	}
	
    /**
     * This method checks if the coordinates touch a corner
     * of another coordinate from the same color
     * @author sestreit
     */
	protected boolean touchesOwnCorner(int x, int y, PlayerColor color) {
		int[][] directions = { { 1, 1 }, { 1, -1 }, { -1, 1 }, { -1, -1 } };
		for (int[] dir : directions) {
			int nx = x + dir[0];
			int ny = y + dir[1];
			if (isInsideBounds(nx, ny) && board[nx][ny] == color) {
				return true;
			}
		}
		return false;
	}

    /**
     * This method checks if the piece covers the starting coordinate of the player
     * This is only relevant for the first move of each player
     * @author sestreit
     */
	protected boolean coversStartCoordinate(Piece piece, int x, int y, PlayerColor color) {
		int[] start = getStartCoordinate(color);
		for (Point point : piece.getShape().getPointList()) {
			int px = x + point.getY(); // col
			int py = y + point.getX(); // row
			if (px == start[0] && py == start[1]) {
				return true;
			}
		}
		return false;
	}

	/**
	 * This method returns the starting coordinates for each player (color)
	 * @author sestreit
	 */
	protected abstract int[] getStartCoordinate(PlayerColor color);

	/**
	 * This method clones the current board
	 * @author sestreit
	 */
	public abstract AbstractBoard cloneBoard();
}