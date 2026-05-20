package de.blokus.game;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class for all board types containing shared placement and validation logic.
 *
 * @author sestreit
 */
public abstract class AbstractBoard implements Board {

    protected final int sizeX;
    protected final int sizeY;
    protected final PlayerColor[][] board;

    /**
     * @author sestreit
     */
    protected AbstractBoard(int sizeX, int sizeY) {
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        this.board = new PlayerColor[sizeX][sizeY];
    }

    /**
     * Resets every cell of the board to null so the board starts empty.
     *
     * @author sestreit
     */
    @Override
    public void initialize() {
        for (int i = 0; i < sizeX; i++) {
            for (int j = 0; j < sizeY; j++) {
                board[i][j] = null;
            }
        }
    }

    /**
     * @author sestreit
     */
    @Override
    public PlayerColor getOccupant(int x, int y) {
        return board[x][y];
    }

    /**
     * @author sestreit
     */
    @Override
    public boolean isInsideBounds(int x, int y) {
        return x >= 0 && x < sizeX && y >= 0 && y < sizeY;
    }

    /**
     * @author sestreit
     */
    @Override
    public int getWidth() {
        return sizeX;
    }

    /**
     * @author sestreit
     */
    @Override
    public int getHeight() {
        return sizeY;
    }

    /**
     * @author sestreit
     */
    @Override
    public void reset() {
        initialize();
    }

    /**
     * Validates the move and places the piece if it is legal, then decrements
     * the player's remaining piece count.
     *
     * @author sestreit
     */
    public void move(Piece piece, int x, int y, Player player) {
        if (isValidMove(piece, x, y, player)) {
            placePiece(piece, x, y, player);
            player.setNumberOfRemainingPieces(player.getNumberOfRemainingPieces() - 1);
        }
    }

    /**
     * Places the piece on the board, marks it as placed and clears the player's first-move flag.
     *
     * @author sestreit
     */
    public void placePiece(Piece piece, int x, int y, Player player) {
        for (Point point : piece.getShape().getPointList()) {
            int px = x + point.getY();
            int py = y + point.getX();
            board[px][py] = player.getColor();
        }
        piece.setPlaced(true);
        player.setFirstMove(false);
    }

    /**
     * Checks whether a move is valid by verifying the piece is not null or already placed,
     * that no cell would touch an edge of the same color, that at least one corner contact
     * exists with the same color, and that the first move covers the player's starting corner.
     *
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
            int px = x + point.getY();
            int py = y + point.getX();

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

    /**
     * Checks whether any unplaced piece for the player has at least one valid placement
     * on the board by iterating all orientations and all positions.
     *
     * @author sestreit
     */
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
     * Generates all distinct orientations for a shape by applying four rotations
     * and their mirrored variants, deduplicating the result.
     *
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
     * Adds the shape to the list only if no shape with the same point pattern is already present.
     *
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
     * Returns true if two shapes have identical point patterns.
     *
     * @author sestreit
     */
    private boolean sameShape(Shape a, Shape b) {
        return shapeToString(a).equals(shapeToString(b));
    }

    /**
     * Converts a shape to a canonical string representation for comparison.
     *
     * @author sestreit
     */
    private String shapeToString(Shape shape) {
        if (shape == null) {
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
     * Returns true if the given cell shares an edge with any cell of the same color.
     *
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
     * Returns true if the given cell shares a corner with any cell of the same color.
     *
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
     * Returns true if at least one cell of the piece covers the player's starting coordinate.
     * Only relevant for each player's first move.
     *
     * @author sestreit
     */
    protected boolean coversStartCoordinate(Piece piece, int x, int y, PlayerColor color) {
        int[] start = getStartCoordinate(color);
        for (Point point : piece.getShape().getPointList()) {
            int px = x + point.getY();
            int py = y + point.getX();
            if (px == start[0] && py == start[1]) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the starting coordinates for each player color on this board.
     *
     * @author sestreit
     */
    protected abstract int[] getStartCoordinate(PlayerColor color);

    /**
     * Creates a deep copy of this board so the AI can simulate moves without
     * changing the real game state.
     *
     * @author sestreit
     */
    public abstract AbstractBoard cloneBoard();
}