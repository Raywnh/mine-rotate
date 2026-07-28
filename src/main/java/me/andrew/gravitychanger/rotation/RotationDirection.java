package me.andrew.gravitychanger.rotation;

import net.minecraft.util.math.Direction;

import java.util.Random;

public enum RotationDirection {
    FORWARD,
    BACKWARD,
    LEFT,
    RIGHT;

    private static final Random RANDOM = new Random();

    public RotationDirection getOpposite() {
        return switch (this) {
            case FORWARD -> BACKWARD;
            case BACKWARD -> FORWARD;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }

    public static RotationDirection getRandom() {
        RotationDirection[] values = values();
        return values[RANDOM.nextInt(values.length)];
    }

    public Direction getLocalDirection() {
        return switch (this) {
            case FORWARD -> Direction.NORTH;
            case BACKWARD -> Direction.SOUTH;
            case LEFT -> Direction.WEST;
            case RIGHT -> Direction.EAST;
        };
    }
}
