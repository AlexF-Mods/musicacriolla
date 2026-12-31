package io.github.alexf6.musicacriolla.network;

import io.github.alexf6.musicacriolla.MusicaCriollaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Paquete servidor -> cliente: aquí toca una banda. Se repite mientras siga tocando. */
public record BandPayload(BlockPos pos) implements CustomPacketPayload {

    public static final Type<BandPayload> TYPE = new Type<>(MusicaCriollaMod.id("band"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BandPayload> CODEC =
            StreamCodec.composite(BlockPos.STREAM_CODEC, BandPayload::pos, BandPayload::new);

    @Override
    public Type<BandPayload> type() {
        return TYPE;
    }
}
