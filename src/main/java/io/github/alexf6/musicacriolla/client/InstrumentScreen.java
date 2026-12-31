package io.github.alexf6.musicacriolla.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.alexf6.musicacriolla.MusicaCriollaMod;
import io.github.alexf6.musicacriolla.item.InstrumentKind;
import io.github.alexf6.musicacriolla.item.PlayableInstrumentItem;
import io.github.alexf6.musicacriolla.logic.NoteBudget;
import io.github.alexf6.musicacriolla.logic.Tune;
import io.github.alexf6.musicacriolla.logic.TuneGuide;
import io.github.alexf6.musicacriolla.network.InstrumentNotePayload;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Teclado de un instrumento, abajo para que se vea el mundo. Cada tecla es una nota o un golpe; en los melódicos, las dos
 * filas son dos octavas y la misma columna es la misma nota. También enseña una melodía: ilumina la tecla que sigue.
 */
final class InstrumentScreen extends Screen {

    private static final Identifier TEXTURE = MusicaCriollaMod.id("textures/gui/instrumento.png");
    private static final int TEXTURE_SIZE = 256;
    private static final int PANEL_WIDTH = 256;
    private static final int PANEL_HEIGHT = 132;
    private static final int PANEL_MARGIN = 4;

    /** Teclas por su posición en el teclado, no por su letra: sirve igual en AZERTY. */
    private static final int[] LOW_ROW = {InputConstants.KEY_A, InputConstants.KEY_S, InputConstants.KEY_D, InputConstants.KEY_F,
            InputConstants.KEY_G, InputConstants.KEY_H, InputConstants.KEY_J};
    private static final int[] HIGH_ROW = {InputConstants.KEY_Q, InputConstants.KEY_W, InputConstants.KEY_E, InputConstants.KEY_R,
            InputConstants.KEY_T, InputConstants.KEY_Y, InputConstants.KEY_U, InputConstants.KEY_I};

    private static final int PAD_SIZE = 24;
    private static final int PAD_V = 136;
    private static final int PAD_COLUMN = 29;
    private static final int WIDE_PAD_COLUMN = 64;
    private static final int KEYS_LEFT = 12;
    private static final int HIGH_ROW_Y = 49;
    private static final int LOW_ROW_Y = 90;
    private static final int SINGLE_ROW_Y = 68;
    private static final int STRIP_X = 12;
    private static final int STRIP_Y = 30;
    private static final int UPCOMING = 8;

    private static final int INK = 0xFF3B2414;
    private static final int CREAM = 0xFFF6E7C8;
    private static final int GOLD = 0xFFFFD24A;
    private static final int FAINT = 0xFFC9AE86;

    /** Lo que sigue iluminada una tecla tocada con el ratón o por la demostración. */
    private static final long FLASH_MILLIS = 140L;
    private static final double BAND_RANGE = 16.0;

    /** @param x esquina izquierda, en la ventana */
    private record Pad(int note, int key, int x, int y, Component name) {

        boolean contains(double mouseX, double mouseY) {
            return mouseX >= x && mouseX < x + PAD_SIZE && mouseY >= y && mouseY < y + PAD_SIZE;
        }

        Component keyName() {
            return InputConstants.Type.KEYBOARD.getOrCreate(key).getDisplayName();
        }
    }

    private final PlayableInstrumentItem item;
    private final InstrumentKind kind;
    private final InteractionHand hand;
    private final Optional<Tune> tune;
    private final NoteBudget budget = new NoteBudget();
    private final Set<Integer> held = new HashSet<>();
    private final long[] litUntil;
    private final List<Pad> pads = new ArrayList<>();
    /** La melodía que se está aprendiendo; {@code null} al tocar libre. */
    private @Nullable TuneGuide guide;
    private boolean demoPlaying;
    private long demoStart;
    private int demoNext;

    InstrumentScreen(PlayableInstrumentItem item, InteractionHand hand) {
        super(Component.translatable("item.musicacriolla." + item.kind().id()));
        this.item = item;
        this.kind = item.kind();
        this.hand = hand;
        this.tune = Tune.of(this.kind.id());
        this.litUntil = new long[this.kind.notes()];
    }

    private int left() {
        return (this.width - PANEL_WIDTH) / 2;
    }

    private int top() {
        return Math.max(0, this.height - PANEL_HEIGHT - PANEL_MARGIN);
    }

    @Override
    protected void init() {
        this.pads.clear();
        if (this.kind.melodic()) {
            addRow(LOW_ROW, 0, KEYS_LEFT, LOW_ROW_Y, PAD_COLUMN);
            addRow(HIGH_ROW, LOW_ROW.length, KEYS_LEFT, HIGH_ROW_Y, PAD_COLUMN);
        } else {
            int[] keys = Arrays.copyOf(LOW_ROW, this.kind.notes());
            addRow(keys, 0, (PANEL_WIDTH - keys.length * WIDE_PAD_COLUMN) / 2, SINGLE_ROW_Y, WIDE_PAD_COLUMN);
        }
        this.tune.ifPresent(melody -> {
            this.addRenderableWidget(Button.builder(modeLabel(), button -> {
                this.guide = this.guide == null ? new TuneGuide(melody) : null;
                this.demoPlaying = false;
                button.setMessage(modeLabel());
            }).pos(left() + 126, top() + 8).size(60, 16).build());
            this.addRenderableWidget(Button.builder(Component.translatable("gui.musicacriolla.listen"), button -> startDemo())
                    .pos(left() + 189, top() + 8).size(56, 16).build());
        });
    }

    private void addRow(int[] keys, int firstNote, int x, int y, int column) {
        for (int i = 0; i < keys.length; i++) {
            int note = firstNote + i;
            this.pads.add(new Pad(note, keys[i], left() + x + i * column + (column - PAD_SIZE) / 2, top() + y,
                    Component.translatable((this.kind.melodic() ? "gui.musicacriolla.note." : "gui.musicacriolla.hit.")
                            + this.kind.noteId(note))));
        }
    }

    private Component modeLabel() {
        return Component.translatable(this.guide == null ? "gui.musicacriolla.learn" : "gui.musicacriolla.free");
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        for (Pad pad : this.pads) {
            if (pad.key() == event.key()) {
                // Mantenerla pulsada no repite la nota.
                if (this.held.add(pad.key())) {
                    play(pad.note());
                }
                return true;
            }
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        return this.held.remove(event.key()) || super.keyReleased(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (Pad pad : this.pads) {
            if (pad.contains(event.x(), event.y())) {
                play(pad.note());
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    /** Suena aquí al instante y se avisa al servidor, que lo comprueba y lo hace sonar a los demás. */
    private void play(int note) {
        if (!this.budget.spend(this.minecraft.level.getGameTime())) {
            return;
        }
        this.demoPlaying = false;
        sound(note);
        boolean startsTune = false;
        if (this.guide != null) {
            if (this.guide.isFinished()) {
                this.guide = new TuneGuide(this.tune.orElseThrow());
            }
            startsTune = this.guide.position() == 0;
            this.guide.press(note);
        }
        ClientPlayNetworking.send(new InstrumentNotePayload(this.hand, note, startsTune));
    }

    private void sound(int note) {
        this.item.playToSelf(this.minecraft.player, note);
        this.litUntil[note] = Util.getMillis() + FLASH_MILLIS;
    }

    /** La demostración solo la oye quien la pide. */
    private void startDemo() {
        this.demoPlaying = !this.demoPlaying;
        this.demoStart = Util.getMillis();
        this.demoNext = 0;
    }

    /** Se mira en cada fotograma, no en cada tick, para que el ritmo no salte. O(1) amortizado. */
    private void advanceDemo(long now) {
        Tune melody = this.tune.orElseThrow();
        while (this.demoNext < melody.size() && now - this.demoStart >= melody.startMillis(this.demoNext)) {
            sound(melody.notes().get(this.demoNext++));
        }
        if (this.demoNext >= melody.size()) {
            this.demoPlaying = false;
        }
    }

    @Override
    public void tick() {
        // Cambió de objeto, se lo quitaron o murió.
        if (this.minecraft.player == null || !this.minecraft.player.isAlive()
                || this.minecraft.player.getItemInHand(this.hand).getItem() != this.item) {
            this.onClose();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Sin oscurecer ni desenfocar: tocar es para ver a los demás. */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        this.minecraft.gui.hud.extractDeferredSubtitles();
        long now = Util.getMillis();
        if (this.demoPlaying) {
            advanceDemo(now);
        }
        int x = left();
        int y = top();
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0.0F, 0.0F, PANEL_WIDTH, PANEL_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
        graphics.item(new ItemStack(this.item), x + 11, y + 8);
        graphics.text(this.font, this.title, x + 31, y + 12, INK, false);
        extractStrip(graphics, x + STRIP_X, y + STRIP_Y);
        int expected = this.guide == null || this.demoPlaying ? -1 : this.guide.expected();
        for (Pad pad : this.pads) {
            extractPad(graphics, pad, this.held.contains(pad.key()) || this.litUntil[pad.note()] > now, pad.note() == expected);
        }
    }

    private void extractPad(GuiGraphicsExtractor graphics, Pad pad, boolean pressed, boolean next) {
        int state = pressed ? 1 : next ? 2 : 0;
        int u = (this.kind.melodic() ? 0 : 3 * PAD_SIZE) + state * PAD_SIZE;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, pad.x(), pad.y(), u, PAD_V, PAD_SIZE, PAD_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);
        centered(graphics, pad.keyName(), pad.x() + PAD_SIZE / 2, pad.y() + (pressed ? 9 : 7), INK);
        centered(graphics, pad.name(), pad.x() + PAD_SIZE / 2, pad.y() + PAD_SIZE + 2, next ? GOLD : CREAM);
    }

    private void centered(GuiGraphicsExtractor graphics, Component text, int x, int y, int color) {
        graphics.text(this.font, text, x - this.font.width(text) / 2, y, color, false);
    }

    /** Una línea: las teclas que siguen, el resultado o una ayuda. */
    private void extractStrip(GuiGraphicsExtractor graphics, int x, int y) {
        int center = x + (PANEL_WIDTH - 2 * STRIP_X) / 2;
        if (this.demoPlaying || this.guide == null) {
            boolean band = !this.demoPlaying && BandManager.isNear(this.minecraft.level, this.minecraft.player.blockPosition(), BAND_RANGE);
            String key = this.demoPlaying ? "tune.musicacriolla." + this.kind.id()
                    : band ? "gui.musicacriolla.band" : "gui.musicacriolla.hint";
            centered(graphics, Component.translatable(key), center, y + 4, this.demoPlaying || band ? GOLD : FAINT);
        } else if (this.guide.isFinished()) {
            centered(graphics, Component.translatable(this.guide.misses() == 0 ? "gui.musicacriolla.perfect" : "gui.musicacriolla.finished",
                    this.guide.misses()), center, y + 4, GOLD);
        } else {
            List<Integer> notes = this.tune.orElseThrow().notes();
            for (int i = 0; i < UPCOMING && this.guide.position() + i < notes.size(); i++) {
                int note = notes.get(this.guide.position() + i);
                int key = note < LOW_ROW.length ? LOW_ROW[note] : HIGH_ROW[note - LOW_ROW.length];
                centered(graphics, InputConstants.Type.KEYBOARD.getOrCreate(key).getDisplayName(),
                        x + PAD_COLUMN / 2 + i * PAD_COLUMN, y + 4, i == 0 ? GOLD : FAINT);
            }
        }
    }
}
