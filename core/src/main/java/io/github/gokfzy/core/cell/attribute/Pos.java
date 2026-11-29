package io.github.gokfzy.core.cell.attribute;

import io.github.gokfzy.core.enums.NeighborhoodType;

import java.math.BigInteger;
import java.util.List;

/**
 * This class is used to record the coordinates of a cell.
 * @param x a BigInteger
 * @param y a BigInteger
 * @author Gokfzy
 * @since 1.0.0
 */
public record Pos(BigInteger x, BigInteger y) {
    /**
     * Returns a new Pos object.
     * @param x a <code>BigInteger</code>
     * @param y a <code>BigInteger</code>
     * @return A Pos object.
     * @since 1.0.0
     */
    public static Pos of(BigInteger x, BigInteger y) { return new Pos(x, y); }

    /**
     * Returns a new Pos object with a modified x-coordinate.
     * @param x The x-coordinate to be added.
     * @return A new Pos object with a modified x-coordinate.
     * @since 1.0.0
     */
    public Pos addX(BigInteger x) { return Pos.of(this.x.add(x), y); }

    /**
     * Returns a new Pos object with a modified y-coordinate.
     * @param y The y-coordinate to be added.
     * @return A new Pos object with a modified y-coordinate.
     * @since 1.0.0
     */
    public Pos addY(BigInteger y) {
        return Pos.of(x, this.y.add(y));
    }

    /**
     * Returns a list of the coordinates of other cells within the specified <code>NeighborhoodType</code>.
     * @param type The <code>NeighborhoodType</code>.
     * @return a list of the coordinates of other cells within the specified <code>NeighborhoodType</code>.
     * @since 1.0.0
     */
    public List<Pos> getNeighborCoordinates(NeighborhoodType type) {
        return switch (type) {
            case NONE -> List.of();
            case VON_NEUMANN -> List.of(
                    this.addX(BigInteger.ONE),
                    this.addX(BigInteger.valueOf(-1)),
                    this.addY(BigInteger.ONE),
                    this.addY(BigInteger.valueOf(-1))
            );
            case MOORE -> List.of(
                    this.addX(BigInteger.ONE),
                    this.addX(BigInteger.valueOf(-1)),
                    this.addY(BigInteger.ONE),
                    this.addY(BigInteger.valueOf(-1)),
                    this.addX(BigInteger.ONE).addY(BigInteger.ONE),
                    this.addX(BigInteger.valueOf(-1)).addY(BigInteger.valueOf(-1)),
                    this.addY(BigInteger.ONE).addX(BigInteger.valueOf(-1)),
                    this.addY(BigInteger.valueOf(-1)).addX(BigInteger.ONE)
            );
        };
    }
}