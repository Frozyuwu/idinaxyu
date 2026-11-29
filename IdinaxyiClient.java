package com.idinaxyi;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class IdinaxyiClient implements ClientModInitializer {
    private static KeyBinding triggerKey;
    private static int popupTicks = 0;
    private static String currentSpeaker = "";

    @Override
    public void onInitializeClient() {
        triggerKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.idinaxyi.trigger",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "category.idinaxyi.main"
        ));

        ClientPlayNetworking.registerGlobalReceiver(IdinaxyiMod.ShowPopupPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                currentSpeaker = payload.senderName();
                popupTicks = 60;
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (popupTicks > 0) {
                popupTicks--;
            }

            while (triggerKey.wasPressed()) {
                if (client.player != null && client.crosshairTarget instanceof EntityHitResult entityHit) {
                    if (entityHit.getEntity() instanceof PlayerEntity targetPlayer) {
                        ClientPlayNetworking.send(new IdinaxyiMod.TriggerPayload(targetPlayer.getId()));
                    }
                }
            }
        });

        HudRenderCallback.EVENT.register((drawContext, renderTickCounter) -> {
            if (popupTicks > 0) {
                MinecraftClient client = MinecraftClient.getInstance();
                int width = client.getWindow().getScaledWidth();
                int height = client.getWindow().getScaledHeight();

                String mainText = "§c§lИди нахуй долбоеб";
                String subText = "§e(" + currentSpeaker + ")";

                drawContext.getMatrices().push();
                drawContext.getMatrices().translate(width / 2.0f, height / 2.0f - 40, 0);
                drawContext.getMatrices().scale(2.0f, 2.0f, 1.0f);

                int textWidth = client.textRenderer.getWidth(mainText);
                drawContext.drawTextWithShadow(client.textRenderer, mainText, -textWidth / 2, 0, 0xFF5555);
                drawContext.getMatrices().pop();

                int subWidth = client.textRenderer.getWidth(subText);
                drawContext.drawTextWithShadow(client.textRenderer, subText, (width - subWidth) / 2, height / 2 - 15, 0xFFFF55);
            }
        });
    }
}
