package me.andrew.gravitychanger.rotation;

import me.andrew.gravitychanger.api.GravityChangerAPI;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.Direction;

public class RotationManager {
    public static final int CYCLE_TICKS = 1200; // 60 seconds
    private static RotationDirection activeRotationDirection = RotationDirection.getRandom();
    private static int timerTicks = 0;

    public static RotationDirection getActiveRotationDirection() {
        return activeRotationDirection;
    }

    public static void tick(MinecraftServer server) {
        if (server == null) return;

        timerTicks++;

        int remainingTicks = CYCLE_TICKS - timerTicks;

        // Countdown at 5, 4, 3, 2, 1 seconds left
        if (remainingTicks == 100) {
            broadcastMessage(server, "5");
        } else if (remainingTicks == 80) {
            broadcastMessage(server, "4");
        } else if (remainingTicks == 60) {
            broadcastMessage(server, "3");
        } else if (remainingTicks == 40) {
            broadcastMessage(server, "2");
        } else if (remainingTicks == 20) {
            broadcastMessage(server, "1");
        } else if (remainingTicks <= 0) {
            timerTicks = 0;
            activeRotationDirection = RotationDirection.getRandom();
            broadcastMessage(server, activeRotationDirection.name());
            syncRotationDirectionToAll(server);
        }
    }

    public static void syncRotationDirectionToAll(MinecraftServer server) {
        if (server == null) return;
        net.minecraft.network.PacketByteBuf buf = net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
        buf.writeEnumConstant(activeRotationDirection);
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, me.andrew.gravitychanger.GravityChangerMod.CHANNEL_ROTATION_DIRECTION, buf);
        }
    }

    public static void syncRotationDirection(ServerPlayerEntity player) {
        if (player == null) return;
        net.minecraft.network.PacketByteBuf buf = net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
        buf.writeEnumConstant(activeRotationDirection);
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, me.andrew.gravitychanger.GravityChangerMod.CHANNEL_ROTATION_DIRECTION, buf);
    }

    public static void onBlockPlaced(PlayerEntity player) {
        if (player.world.isClient()) return;

        Direction currentGravity = GravityChangerAPI.getGravityDirection(player);
        Direction facing = player.getHorizontalFacing();
        Direction newGravity = calculateNextGravity(currentGravity, facing, activeRotationDirection);

        GravityChangerAPI.setGravityDirection(player, newGravity);
    }

    public static Direction calculateNextGravity(Direction currentGravity, Direction facing, RotationDirection activeRotation) {
        RotationDirection oppositeRotation = activeRotation.getOpposite();
        Direction targetDir = switch (oppositeRotation) {
            case FORWARD -> facing;
            case BACKWARD -> facing.getOpposite();
            case RIGHT -> facing.rotateYClockwise();
            case LEFT -> facing.rotateYCounterclockwise();
        };

        if (currentGravity == Direction.DOWN || currentGravity == Direction.UP) {
            return targetDir;
        }

        if (targetDir == currentGravity) {
            return Direction.UP;
        } else if (targetDir == currentGravity.getOpposite()) {
            return Direction.DOWN;
        } else {
            return targetDir;
        }
    }

    private static void broadcastMessage(MinecraftServer server, String text) {
        Text message = new LiteralText(text);
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            player.sendMessage(message, false);
        }
    }
}
