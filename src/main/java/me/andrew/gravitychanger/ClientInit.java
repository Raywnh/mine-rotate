package me.andrew.gravitychanger;

import me.andrew.gravitychanger.accessor.RotatableEntityAccessor;
import me.andrew.gravitychanger.api.GravityChangerAPI;
import me.andrew.gravitychanger.client.ClientRotationState;
import me.andrew.gravitychanger.rotation.RotationDirection;
import me.andrew.gravitychanger.rotation.RotationManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Direction;

public class ClientInit implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(GravityChangerMod.CHANNEL_GRAVITY, (client, handler, buf, responseSender) -> {
            Direction gravityDirection = buf.readEnumConstant(Direction.class);
            boolean initialGravity = buf.readBoolean();
            client.execute(() -> {
                if(client.player == null) return;

                ((RotatableEntityAccessor) client.player).gravitychanger$setGravityDirection(gravityDirection, initialGravity);
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(GravityChangerMod.CHANNEL_ROTATION_DIRECTION, (client, handler, buf, responseSender) -> {
            RotationDirection rotationDirection = buf.readEnumConstant(RotationDirection.class);
            client.execute(() -> {
                ClientRotationState.activeRotationDirection = rotationDirection;
            });
        });

        HudRenderCallback.EVENT.register((matrixStack, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;

            RotationDirection activeDir = ClientRotationState.activeRotationDirection;
            if (activeDir == null) return;

            Direction currentGravity = GravityChangerAPI.getGravityDirection(client.player);
            Direction facing = client.player.getHorizontalFacing();
            Direction nextGravity = RotationManager.calculateNextGravity(currentGravity, facing, activeDir);

            matrixStack.push();
            matrixStack.scale(0.75f, 0.75f, 1.0f);

            String textRotation = "Rotation: " + activeDir.name();
            String textGravity = "Next Gravity: " + nextGravity.getName().toUpperCase();

            client.textRenderer.drawWithShadow(matrixStack, textRotation, 10, 10, 0xFFFFFF);
            client.textRenderer.drawWithShadow(matrixStack, textGravity, 10, 22, 0xDDDDDD);

            matrixStack.pop();
        });
    }
}

