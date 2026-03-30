//@author sestreit
package de.blokus.game;

import java.util.ArrayList;
import java.util.List;

//abstract class for the board, it contains all common methods used in other board types
public abstract class AbstractBoard implements Board {

	protected final int sizeX;
	protected final int sizeY;
	protected final PlayerColor[][] board;

	protected AbstractBoard(int sizeX, int sizeY) {
		this.sizeX = sizeX;
		this.sizeY = sizeY;
		this.board = new PlayerColor[sizeX][sizeY];
	}
    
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

	//@author sestreit
	/*This method controls all if there is any valid move left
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

	//@author sestreit
	/*This method creates all 8 orientations (4 rotations + mirrored 
	variants) without duplicate filtering.*/
	protected List<Shape> getAllOrientations(Shape shape) {
		List<Shape> orientations = new ArrayList<>();
		Shape rotated = shape;

		for (int i = 0; i < 4; i++) {
			orientations.add(rotated);
			orientations.add(rotated.mirrorVertikal());
			rotated = rotated.rotate90Degrees();
		}

		return orientations;
	}

    //@author sestreit
    /*This method checks if the coordinates touch the edge
    of another coordinate from the same color */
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
	
    //@author sestreit
    /*This method checks if the coordinates touch a corner
    of another coordinate from the same color */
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

    //@author sestreit
    /*This method checks if the piece covers the starting coordinate of the player
     * This is only relevant for the first move of each player */
	protected boolean coversStartCoordinate(Piece piece, int x, int y, PlayerColor color) {
		int[] start = getStartCoordinate(color);
		for (Point point : piece.getShape().getPointList()) {
			int px = x + point.getX();
			int py = y + point.getY();
			if (px == start[0] && py == start[1]) {
				return true;
			}
		}
		return false;
	}

	protected abstract int[] getStartCoordinate(PlayerColor color);
}
