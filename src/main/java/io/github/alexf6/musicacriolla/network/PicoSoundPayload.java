package io.github.alexf6.musicacriolla.network;

import io.github.alexf6.musicacriolla.MusicaCriollaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Paquete servidor -> cliente para iniciar o detener la reproducción de un disco en un Picó.
 *
 * @param elapsedTicks cuánto lleva sonando la canción, para que quien llega tarde la oiga por donde va
 * @param range        alcance en bloques, que depende de los bafles
 */
public record PicoSoundPayload(BlockPos pos, Identifier soundId, boolean playing, int elapsedTicks, int range)
        implements CustomPacketPayload {

    public static final Type<PicoSoundPayload> TYPE = new Type<>(MusicaCriollaMod.id("pico_sound"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PicoSoundPayload> CODEC =
            StreamCodec.of(PicoSoundPayload::encode, PicoSoundPayload::decode);

    private static void encode(RegistryFriendlyByteBuf buf, PicoSoundPayload payload) {
        buf.writeLong(payload.pos().asLong());
        buf.writeUtf(payload.soundId().toString());
        buf.writeBoolean(payload.playing());
        buf.writeVarInt(payload.elapsedTicks());
        buf.writeVarInt(payload.range());
    }

    private static PicoSoundPayload decode(RegistryFriendlyByteBuf buf) {
        BlockPos pos = BlockPos.of(buf.readLong());
        Identifier soundId = Identifier.parse(buf.readUtf());
        boolean playing = buf.readBoolean();
        int elapsedTicks = buf.readVarInt();
        return new PicoSoundPayload(pos, soundId, playing, elapsedTicks, buf.readVarInt());
    }

    @Override
    public Type<PicoSoundPayload> type() {
        return TYPE;
    }
}
