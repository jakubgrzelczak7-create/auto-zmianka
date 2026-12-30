package autozmianka;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
    private EditBox target, delay, limit;

    public ConfigScreen() {
        super(Component.literal("AutoZmianka"));
    }

    @Override
    protected void init() {
        target = field(0, String.valueOf(AutoZmianka.target));
        delay = field(1, String.valueOf(AutoZmianka.delay));
        limit = field(2, String.valueOf(AutoZmianka.limit));
        addRenderableWidget(Button.builder(Component.literal("WŁĄCZ"), b -> {
            try {
                AutoZmianka.target = Double.parseDouble(target.getValue().replace(',', '.'));
                AutoZmianka.delay = Math.max(5, Integer.parseInt(delay.getValue()));
                AutoZmianka.limit = Math.max(1, Integer.parseInt(limit.getValue()));
                AutoZmianka.start();
                onClose();
            } catch (NumberFormatException e) {
                b.setMessage(Component.literal("Wpisz liczby!"));
            }
        }).bounds(width / 2 - 100, 160, 95, 20).build());
        addRenderableWidget(Button.builder(Component.literal("WYŁĄCZ"), b -> {
            AutoZmianka.enabled = false;
            onClose();
        }).bounds(width / 2 + 5, 160, 95, 20).build());
    }

    private EditBox field(int row, String value) {
        EditBox box = new EditBox(font, width / 2 + 20, 60 + row * 30, 80, 20, Component.empty());
        box.setValue(value);
        return addRenderableWidget(box);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 35, 0xFFFFFF);
        String[] labels = {"Zatrzymaj od (%)", "Opóźnienie (tyki)", "Limit zmianek"};
        for (int i = 0; i < 3; i++) g.drawString(font, labels[i], width / 2 - 100, 66 + i * 30, 0xFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
