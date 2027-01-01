package local.lunarplus.sort;

import java.util.Locale;
import java.lang.reflect.Method;
import local.lunarplus.modules.ExtraModules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class InventoryOrder {
    private InventoryOrder() {}

    // 26.4 replaced the direct Slot result with a SlotWidget. Resolve once on first use.
    private record Hover(Method getter, Method unwrap) {
        static Hover resolve() {
            try {
                Method method;
                Method slot = null;
                try {
                    method = AbstractContainerScreen.class.getDeclaredMethod("getHoveredSlot", double.class, double.class);
                } catch (NoSuchMethodException newer) {
                    method = AbstractContainerScreen.class.getDeclaredMethod("getHoveredSlot");
                    slot = method.getReturnType().getMethod("slot");
                }
                method.setAccessible(true);
                return new Hover(method, slot);
            } catch (ReflectiveOperationException | RuntimeException incompatible) {
                System.err.println("[Lunar Plus Only] Inventory sorting unavailable: " + incompatible);
                return null;
            }
        }

        Slot at(InventoryScreen screen, MouseButtonEvent event) throws ReflectiveOperationException {
            if (unwrap == null) return (Slot)getter.invoke(screen, event.x(), event.y());
            var widget = getter.invoke(screen);
            return widget == null ? null : (Slot)unwrap.invoke(widget);
        }
    }

    private static final Hover HOVER = Hover.resolve();

    public static boolean sort(InventoryScreen screen, MouseButtonEvent event) {
        if (HOVER == null || !ExtraModules.sortEnabled()) return false;
        Minecraft mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || player.isSpectator() || mc.gameMode == null || mc.gui.screen() != screen) return false;
        var menu = player.inventoryMenu;
        if (screen.getMenu() != menu || player.containerMenu != menu || !menu.getCarried().isEmpty()
                || menu.slots.size() != 46) return false;
        Slot hover;
        try {
            hover = HOVER.at(screen, event);
        } catch (ReflectiveOperationException incompatible) {
            return false;
        }
        if (hover == null || hover.index < 9 || hover.index >= 45 || menu.getSlot(hover.index) != hover) return false;
        boolean bar = ExtraModules.includeHotbar();
        if (!bar && hover.index >= 36) return false;
        var inventory = player.getInventory();
        var names = new String[36];
        var expected = new ItemStack[36];
        int pivot = inventory.getSelectedSlot() == 8 ? 34 : 35;
        for (int i = 0; i < 36; i++) {
            Slot slot = menu.getSlot(9 + i);
            var stack = slot.getItem();
            if (slot.container != inventory || slot.getContainerSlot() != (9 + i) % 36
                    || !slot.isActive() || !slot.mayPickup(player)
                    || (!stack.isEmpty() && stack.getCount() > slot.getMaxStackSize(stack))) return false;
            expected[i] = stack.copy();
            names[i] = stack.isEmpty() ? null : stack.getHoverName().getString();
        }
        Locale locale = Locale.forLanguageTag(mc.getLanguageManager().getSelected().replace('_', '-'));
        var plan = SortPlan.swaps(names, locale, bar, pivot);
        // Only standard player slots. Validate every exchange before sending the first click.
        for (int i : plan) {
            if (!accepts(menu.getSlot(9 + i), expected[pivot]) || !accepts(menu.getSlot(9 + pivot), expected[i]))
                return false;
            var old = expected[i];
            expected[i] = expected[pivot];
            expected[pivot] = old;
        }
        for (int i : plan) {
            if (mc.player != player || player.containerMenu != menu || !menu.getCarried().isEmpty()
                    || mc.gui.screen() != screen) break;
            Slot slot = menu.getSlot(9 + i);
            Slot other = menu.getSlot(9 + pivot);
            var a = slot.getItem();
            var b = other.getItem();
            if (ItemStack.matches(a, b)) continue;
            mc.gameMode.handleContainerInput(menu.containerId, slot.index, pivot - 27, ContainerInput.SWAP, player);
            if (!ItemStack.matches(slot.getItem(), b) || !ItemStack.matches(other.getItem(), a)) break;
        }
        return true;
    }

    private static boolean accepts(Slot slot, ItemStack stack) {
        return stack.isEmpty() || (slot.mayPlace(stack) && slot.getMaxStackSize(stack) >= stack.getCount());
    }
}
