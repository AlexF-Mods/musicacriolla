package io.github.alexf6.musicacriolla.item;

import io.github.alexf6.musicacriolla.logic.NoteMath;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/**
 * Instrumento. Clic derecho abre el teclado, que es del cliente; agachado, cada clic toca una nota, más aguda cuanto
 * más arriba se mire.
 */
public class PlayableInstrumentItem extends Item {

    /** Límite al tocar agachado: una nota cada 2 ticks. */
    private static final int COOLDOWN_TICKS = 2;

    private final InstrumentKind kind;

    public PlayableInstrumentItem(InstrumentKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public InstrumentKind kind() {
        return kind;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.isSecondaryUseActive()) {
            return InteractionResult.CONSUME;
        }
        ItemStack stack = player.getItemInHand(hand);
        int note = NoteMath.zone(player.getXRot(), kind.notes());
        player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
        if (player instanceof ServerPlayer serverPlayer) {
            InstrumentPerformance.INSTANCE.play(serverPlayer, this, note);
        } else {
            playToSelf(player, note);
            if (kind.melodic()) {
                player.sendOverlayMessage(Component.translatable("message.musicacriolla.note." + kind.noteId(note)));
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** Quien toca lo oye al instante en su cliente; el servidor se lo envía a los demás. */
    public void playToSelf(Player player, int note) {
        player.level().playSound(player, player, kind.sound(note), SoundSource.RECORDS, InstrumentPerformance.VOLUME, kind.pitch(note));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines,
            TooltipFlag flag) {
        lines.accept(Component.translatable("tooltip.musicacriolla.instrument.1").withStyle(ChatFormatting.GRAY));
        lines.accept(Component.translatable("tooltip.musicacriolla.instrument.2").withStyle(ChatFormatting.GRAY));
    }
}
