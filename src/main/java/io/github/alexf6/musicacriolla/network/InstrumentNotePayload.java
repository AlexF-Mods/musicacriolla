package io.github.alexf6.musicacriolla.network;

import io.github.alexf6.musicacriolla.MusicaCriollaMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

/**
 * Paquete cliente -> servidor: una nota tocada con el teclado. El servidor comprueba el instrumento, la nota y el ritmo.
 *
 * @param startsTune si es el primer intento de la primera nota de una melodía guiada
 */
public record InstrumentNotePayload(InteractionHand hand, int note, boolean startsTune) implements CustomPacketPayload {

    public static final Type<InstrumentNotePayload> TYPE = new Type<>(MusicaCriollaMod.id("instrument_note"));

    public static final StreamCodec<RegistryFriendlyByteBuf, InstrumentNotePayload> CODEC = StreamCodec.composite(
            InteractionHand.STREAM_CODEC, InstrumentNotePayload::hand,
            ByteBufCodecs.VAR_INT, InstrumentNotePayload::note,
            ByteBufCodecs.BOOL, InstrumentNotePayload::startsTune,
            InstrumentNotePayload::new);

    @Override
    public Type<InstrumentNotePayload> type() {
        return TYPE;
    }
}
