package net.azisaba.electronics.listeners;

import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

final class MenuTextures {
    private static final Key FONT = Key.key("electronics", "gui");
    private static final NamespacedKey TRANSPARENT_MODEL = new NamespacedKey("electronics", "transparent");
    private static final int BACKGROUND_ADVANCE = 177;

    enum Gauge {
        GENERATOR("\uE000", 111, 30, '\uE100', true),
        ENERGY_CUBE("\uE813\uE003", 102, 56, '\uE140', false),
        MICROWAVE("\uE813\uE006", 66, 44, '\uE180', false),
        CRUSHER("\uE813\uE007", 66, 44, '\uE1C0', false),
        ELECTRIC_FURNACE("\uE813\uE008", 66, 44, '\uE180', false),
        REDSTONE_INFUSER("\uE813\uE009", 66, 44, '\uE200', false);

        private final String background;
        private final int x;
        private final int width;
        private final char firstFillGlyph;
        private final boolean centered;

        Gauge(String background, int x, int width, char firstFillGlyph, boolean centered) {
            this.background = background;
            this.x = x;
            this.width = width;
            this.firstFillGlyph = firstFillGlyph;
            this.centered = centered;
        }

        int fill(int energy, int capacity) {
            return (int) ((long) Math.clamp(energy, 0, capacity) * width / capacity);
        }

        Component title(int fill) {
            StringBuilder glyphs = new StringBuilder(background);
            if (fill > 0) {
                move(glyphs, x - BACKGROUND_ADVANCE);
                glyphs.append((char) (firstFillGlyph + fill - 1));
                if (centered) {
                    // Each fill has two transparent leading pixels and one pixel of font spacing.
                    move(glyphs, BACKGROUND_ADVANCE - x - fill - 3);
                }
            }
            return Component.text(glyphs.toString(), NamedTextColor.WHITE).font(FONT);
        }
    }

    private MenuTextures() {
    }

    static ItemStack transparentTooltip(Component label) {
        ItemStack item = ItemStack.of(Material.REDSTONE);
        item.editMeta(meta -> {
            meta.itemName(label);
            meta.setItemModel(TRANSPARENT_MODEL);
        });
        return item;
    }

    private static void move(StringBuilder glyphs, int pixels) {
        int first = pixels < 0 ? 0xE810 : 0xE800;
        int distance = Math.abs(pixels);
        for (int bit = 0; distance != 0; bit++, distance >>>= 1) {
            if ((distance & 1) != 0) {
                glyphs.append((char) (first + bit));
            }
        }
    }

    static void updateTitle(Player player, Component title) {
        var handle = ((CraftPlayer) player).getHandle();
        var menu = handle.containerMenu;
        handle.connection.send(new ClientboundOpenScreenPacket(
                menu.containerId, menu.getType(), PaperAdventure.asVanilla(title)));
        // The client recreates the screen for this packet, including its slots and properties.
        menu.sendAllDataToRemote();
    }
}
