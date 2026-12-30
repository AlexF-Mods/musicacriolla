package io.github.alexf6.musicacriolla.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.alexf6.musicacriolla.MusicaCriollaConfig;
import io.github.alexf6.musicacriolla.MusicaCriollaMod;
import io.github.alexf6.musicacriolla.stage.StageBuilder;
import io.github.alexf6.musicacriolla.stage.StagePieces;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Plano de la tarima. El primer clic marca el sitio y dibuja su contorno; el segundo, cerca, la arma.
 * Agachado sobre una pieza, desarma la tarima. Con nombre de yunque, ese es el letrero.
 */
public class StageBlueprintItem extends Item {

    /** Sitio marcado, pendiente de confirmar. */
    public record Site(Identifier dimension, BlockPos origin, Direction front) {
        static final Codec<Site> CODEC = RecordCodecBuilder.create(i -> i.group(
                Identifier.CODEC.fieldOf("dimension").forGetter(Site::dimension),
                BlockPos.CODEC.fieldOf("origin").forGetter(Site::origin),
                Direction.CODEC.fieldOf("front").forGetter(Site::front)).apply(i, Site::new));
    }

    public static final DataComponentType<Site> SITE = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
            MusicaCriollaMod.id("stage_site"), DataComponentType.<Site>builder().persistent(Site.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(Site.CODEC)).build());

    /** El segundo clic no tiene que dar en el mismo bloque. */
    private static final int CONFIRM_DISTANCE = 4;
    private static final int OUTLINE_TICKS = 10;

    public StageBlueprintItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel() instanceof ServerLevel level) || !(context.getPlayer() instanceof ServerPlayer player)) {
            return InteractionResult.SUCCESS;
        }
        if (!MusicaCriollaConfig.get().enableStageBlueprint()) {
            player.sendOverlayMessage(Component.translatable("message.musicacriolla.stage.disabled"));
            return InteractionResult.FAIL;
        }
        if (!player.mayBuild()) {
            return InteractionResult.FAIL;
        }
        BlockPos clicked = context.getClickedPos();
        if (player.isSecondaryUseActive() && StagePieces.isPiece(level.getBlockState(clicked))) {
            int removed = player.mayInteract(level, clicked) ? StageBuilder.dismantle(level, player, clicked) : 0;
            player.sendOverlayMessage(Component.translatable("message.musicacriolla.stage.dismantled", removed));
            return InteractionResult.SUCCESS;
        }

        ItemStack stack = context.getItemInHand();
        BlockPos origin = level.getBlockState(clicked).canBeReplaced() ? clicked : clicked.relative(context.getClickedFace());
        Site site = stack.get(SITE);
        if (site == null || !site.dimension.equals(dimensionOf(level)) || !site.origin.closerThan(origin, CONFIRM_DISTANCE)) {
            stack.set(SITE, new Site(dimensionOf(level), origin.immutable(), context.getHorizontalDirection().getOpposite()));
            player.sendOverlayMessage(Component.translatable("message.musicacriolla.stage.marked"));
            return InteractionResult.SUCCESS;
        }
        Component name = stack.get(DataComponents.CUSTOM_NAME);
        if (StageBuilder.build(level, player, site.origin, site.front, name == null ? "" : name.getString())) {
            player.sendOverlayMessage(Component.translatable("message.musicacriolla.stage.built"));
        }
        stack.remove(SITE);
        return InteractionResult.SUCCESS;
    }

    private static Identifier dimensionOf(ServerLevel level) {
        return level.dimension().identifier();
    }

    /** Dibuja el contorno del sitio marcado mientras el plano está en la mano. Solo lo ve quien lo lleva. */
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        Site site = slot == EquipmentSlot.MAINHAND ? stack.get(SITE) : null;
        if (site == null || owner.tickCount % OUTLINE_TICKS != 0 || !(owner instanceof ServerPlayer player)
                || !site.dimension.equals(dimensionOf(level))) {
            return;
        }
        AABB box = StageBuilder.bounds(site.origin, site.front);
        for (int edge = 0; edge < 4; edge++) {
            boolean a = (edge & 1) == 0;
            boolean b = (edge & 2) == 0;
            for (double t = 0; t <= 1.0; t += 1.0 / 30.0) {
                double x = box.minX + box.getXsize() * t;
                double y = box.minY + box.getYsize() * t;
                double z = box.minZ + box.getZsize() * t;
                dot(level, player, x, a ? box.minY : box.maxY, b ? box.minZ : box.maxZ);
                dot(level, player, a ? box.minX : box.maxX, y, b ? box.minZ : box.maxZ);
                dot(level, player, a ? box.minX : box.maxX, b ? box.minY : box.maxY, z);
            }
        }
    }

    private static void dot(ServerLevel level, ServerPlayer player, double x, double y, double z) {
        level.sendParticles(player, ParticleTypes.END_ROD, true, true, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
    }

    @Override
    @SuppressWarnings("deprecation") // Así lo hacen también los ítems del juego.
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        for (int i = 1; i <= 3; i++) {
            lines.accept(Component.translatable("tooltip.musicacriolla.plano_tarima." + i).withStyle(ChatFormatting.GRAY));
        }
    }
}
