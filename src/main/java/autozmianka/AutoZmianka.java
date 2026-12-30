package autozmianka;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import org.lwjgl.glfw.GLFW;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AutoZmianka implements ClientModInitializer {
    // ustawienia z GUI
    static double target = 20;
    static int delay = 12;    // tyki (20 = 1 sekunda)
    static int limit = 50;    // maks. liczba zmianek
    static boolean enabled = false;

    private static final Pattern PERCENT = Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*%");

    private ItemStack clicked;   // przedmiot sprzed ostatniego kliknięcia
    private int wait, age, count;
    private boolean inMenu;

    static void start() {
        enabled = true;
    }

    @Override
    public void onInitializeClient() {
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "AutoZmianka GUI", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F9, "AutoZmianka"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.consumeClick()) mc.setScreen(new ConfigScreen());
            tick(mc);
        });
    }

    private void tick(Minecraft mc) {
        if (!enabled || mc.player == null) {
            reset();
            return;
        }
        if (!(mc.screen instanceof AbstractContainerScreen<?> screen)
                || !screen.getTitle().getString().toLowerCase().contains("miksowanie")) {
            if (inMenu) stop(mc, "Zamknięto menu, wyłączam.");
            return;
        }
        inMenu = true;
        age++;
        if (wait > 0) {
            wait--;
            return;
        }

        Slot button = null;
        for (Slot s : screen.getMenu().slots) {
            if (s.getItem().getHoverName().getString().toLowerCase().contains("przebonuj")) {
                button = s;
                break;
            }
        }
        // czekamy, aż serwer odeśle nowy przedmiot
        if (button == null || button.getItem() == clicked) {
            if (age > 100) stop(mc, "Brak odpowiedzi z serwera, wyłączam.");
            return;
        }

        Double value = read(button.getItem());
        if (value == null) {
            stop(mc, "Nie mogę odczytać %, wyłączam.");
            return;
        }
        if (value >= target) {
            stop(mc, "TRAFIONE: " + value + "% po " + count + " zmiankach!");
            return;
        }
        if (count >= limit) {
            stop(mc, "Osiągnięto limit " + limit + " zmianek.");
            return;
        }

        clicked = button.getItem();
        count++;
        age = 0;
        wait = delay;
        mc.gameMode.handleInventoryMouseClick(screen.getMenu().containerId, button.index,
                1, ClickType.PICKUP, mc.player); // 1 = PPM
    }

    // pierwszy % pod napisem "Ostatnie wylosowane bonusy"
    private static Double read(ItemStack stack) {
        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore == null) return null;
        boolean header = false;
        for (Component line : lore.lines()) {
            String text = line.getString();
            if (text.toLowerCase().contains("wylosowane")) header = true;
            if (header) {
                Matcher m = PERCENT.matcher(text);
                if (m.find()) return Double.parseDouble(m.group(1).replace(',', '.'));
            }
        }
        return null;
    }

    private void stop(Minecraft mc, String message) {
        enabled = false;
        mc.player.displayClientMessage(Component.literal("[AutoZmianka] " + message), false);
        reset();
    }

    private void reset() {
        clicked = null;
        wait = age = count = 0;
        inMenu = false;
    }
}
