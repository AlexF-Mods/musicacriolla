package io.github.alexf6.musicacriolla.item;

import io.github.alexf6.musicacriolla.logic.NoteMath;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

/** Instrumento: cada clic derecho toca una nota, más aguda cuanto más arriba se mire. */
public class PlayableInstrumentItem extends Item {

    /** Límite de notas por jugador: una cada 2 ticks. */
    private static final int COOLDOWN_TICKS = 2;
    private static final float VOLUME = 2.0F;
    private static final String[] NOTE_NAMES = {"do", "re", "mi", "fa", "sol", "la", "si"};

    private final InstrumentKind kind;

    public PlayableInstrumentItem(InstrumentKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int note = NoteMath.zone(player.getXRot(), kind.notes());
        // Quien toca lo oye al instante en su cliente; el servidor se lo envía a los demás.
        level.playSound(player, player, kind.sound(note), SoundSource.RECORDS, VOLUME, kind.pitch(note));
        level.gameEvent(GameEvent.INSTRUMENT_PLAY, player.position(), GameEvent.Context.of(player));
        player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
        if (level instanceof ServerLevel serverLevel) {
            // Con cantidad 0, el primer desplazamiento es el color de la nota.
            serverLevel.sendParticles(ParticleTypes.NOTE, player.getX(), player.getEyeY() + 0.6, player.getZ(),
                    0, note / (double) kind.notes(), 0.0, 0.0, 1.0);
            player.awardStat(Stats.ITEM_USED.get(this));
        } else if (kind.melodic()) {
            player.sendOverlayMessage(Component.translatable(
                    "message.musicacriolla.note." + NOTE_NAMES[note % NOTE_NAMES.length]));
        }
        return InteractionResult.SUCCESS;
    }
}
