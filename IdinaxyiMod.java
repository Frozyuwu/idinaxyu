package com.idinaxyi;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public class IdinaxyiMod implements ModInitializer {
    public static final String MOD_ID = "idinaxyi";

    public static final Identifier SOUND_ID = Identifier.of(MOD_ID, "idinaxyi_sound");
    public static final SoundEvent IDINAXYI_SOUND = SoundEvent.of(SOUND_ID);

    private static final List<DelayedReply> DELAYED_REPLIES = new ArrayList<>();

    public record TriggerPayload(int targetEntityId) implements CustomPayload {
        public static final Id<TriggerPayload> ID = new Id<>(Identifier.of(MOD_ID, "trigger"));
        public static final PacketCodec<RegistryByteBuf, TriggerPayload> CODEC = PacketCodec.tuple(
                PacketCodecs.VAR_INT, TriggerPayload::targetEntityId,
                TriggerPayload::new
        );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record ShowPopupPayload(String senderName) implements CustomPayload {
        public static final Id<ShowPopupPayload> ID = new Id<>(Identifier.of(MOD_ID, "popup"));
        public static final PacketCodec<RegistryByteBuf, ShowPopupPayload> CODEC = PacketCodec.tuple(
                PacketCodecs.STRING, ShowPopupPayload::senderName,
                ShowPopupPayload::new
        );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    @Override
    public void onInitialize() {
        Registry.register(Registries.SOUND_EVENT, SOUND_ID, IDINAXYI_SOUND);

        PayloadTypeRegistry.playC2S().register(TriggerPayload.ID, TriggerPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ShowPopupPayload.ID, ShowPopupPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(TriggerPayload.ID, (payload, context) -> {
            ServerPlayerEntity sender = context.player();
            MinecraftServer server = sender.getServer();

            server.execute(() -> {
                if (sender.getWorld().getEntityById(payload.targetEntityId()) instanceof ServerPlayerEntity target) {
                    if (sender.distanceTo(target) <= 6.0) {
                        executePhrase(server, sender, target);
                        DELAYED_REPLIES.add(new DelayedReply(target.getUuid(), sender.getUuid(), 80));
                    }
                }
            });
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Iterator<DelayedReply> iterator = DELAYED_REPLIES.iterator();
            while (iterator.hasNext()) {
                DelayedReply reply = iterator.next();
                reply.ticksLeft--;

                if (reply.ticksLeft <= 0) {
                    ServerPlayerEntity responder = server.getPlayerManager().getPlayer(reply.responderUuid);
                    ServerPlayerEntity originalSender = server.getPlayerManager().getPlayer(reply.originalSenderUuid);

                    if (responder != null) {
                        executePhrase(server, responder, originalSender);
                    }
                    iterator.remove();
                }
            }
        });
    }

    private static void executePhrase(MinecraftServer server, ServerPlayerEntity speaker, ServerPlayerEntity listener) {
        speaker.getWorld().playSound(
                null,
                speaker.getX(), speaker.getY(), speaker.getZ(),
                IDINAXYI_SOUND,
                SoundCategory.PLAYERS,
                1.0f,
                1.0f
        );

        Text chatMsg = Text.literal("<" + speaker.getName().getString() + "> §c§lИди нахуй долбоеб");
        server.getPlayerManager().broadcast(chatMsg, false);

        ServerPlayNetworking.send(speaker, new ShowPopupPayload(speaker.getName().getString()));
        if (listener != null) {
            ServerPlayNetworking.send(listener, new ShowPopupPayload(speaker.getName().getString()));
        }
    }

    private static class DelayedReply {
        final UUID responderUuid;
        final UUID originalSenderUuid;
        int ticksLeft;

        DelayedReply(UUID responderUuid, UUID originalSenderUuid, int ticksLeft) {
            this.responderUuid = responderUuid;
            this.originalSenderUuid = originalSenderUuid;
            this.ticksLeft = ticksLeft;
        }
    }
}
