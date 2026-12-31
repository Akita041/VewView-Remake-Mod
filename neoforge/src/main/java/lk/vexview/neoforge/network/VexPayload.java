package lk.vexview.neoforge.network;

import lk.vexview.core.protocol.v3.Channel;

import java.util.Objects;
import lk.vexview.core.protocol.v3.Channel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * NeoForge raw byte-array payload for the four V3 channels.
 */
public record VexPayload(Type<VexPayload> type, byte[] bytes) implements CustomPacketPayload {

    public static final Type<VexPayload> NORMAL = type(Channel.NORMAL);
    public static final Type<VexPayload> CHAT = type(Channel.CHAT);
    public static final Type<VexPayload> BASE64 = type(Channel.BASE64);
    public static final Type<VexPayload> BASE64_HUD = type(Channel.BASE64_HUD);

    public VexPayload {
        type = Objects.requireNonNull(type, "type");
        bytes = Objects.requireNonNull(bytes, "bytes").clone();
    }

    public byte[] bytes() {
        return this.bytes.clone();
    }

    public static StreamCodec<FriendlyByteBuf, VexPayload> streamCodec(Type<VexPayload> type) {
        Objects.requireNonNull(type, "type");
        return StreamCodec.of(
                (buf, payload) -> buf.writeBytes(payload.bytes),
                buf -> {
                    int len = buf.readableBytes();
                    byte[] data = new byte[len];
                    buf.readBytes(data);
                    return new VexPayload(type, data);
                });
    }

    public static Type<VexPayload> typeFor(Channel channel) {
        return switch (Objects.requireNonNull(channel, "channel")) {
            case NORMAL -> NORMAL;
            case CHAT -> CHAT;
            case BASE64 -> BASE64;
            case BASE64_HUD -> BASE64_HUD;
        };
    }

    private static Type<VexPayload> type(Channel channel) {
        return new Type<>(ResourceLocation.fromNamespaceAndPath("vexview", channel.id().substring("vexview:".length())));
    }
}
