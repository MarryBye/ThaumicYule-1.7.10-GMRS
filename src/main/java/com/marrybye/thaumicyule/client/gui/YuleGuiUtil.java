package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.common.ui.widget.UiIcon;

import thaumcraft.api.ThaumcraftApiHelper;
import thaumcraft.api.aspects.Aspect;

/** Small presentation helpers shared by the RetroMC Renewed-based Thaumic Yule screens. */
final class YuleGuiUtil {

    private YuleGuiUtil() {}

    static String formatDuration(long millis) {
        long totalSeconds = Math.max(0L, millis / 1000L);
        long hours = totalSeconds / 3600L;
        long minutes = (totalSeconds % 3600L) / 60L;
        long seconds = totalSeconds % 60L;
        if (hours > 0L) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%02d:%02d", minutes, seconds);
    }

    static UiIcon iconFor(ItemStack stack) {
        if (stack == null) {
            return UiIcon.pack("description");
        }
        IIcon icon;
        if (stack.getItem() instanceof ItemBlock) {
            Block block = Block.getBlockFromItem(stack.getItem());
            icon = block == null ? null : block.getIcon(2, stack.getItemDamage());
        } else {
            icon = stack.getItem()
                .getIconFromDamage(stack.getItemDamage());
        }
        if (icon != null) {
            String iconName = icon.getIconName();
            if (iconName != null && !iconName.isEmpty()) {
                String domain = "minecraft";
                String path = iconName;
                int colon = iconName.indexOf(':');
                if (colon >= 0) {
                    domain = iconName.substring(0, colon);
                    path = iconName.substring(colon + 1);
                }
                String folder = stack.getItem() instanceof ItemBlock ? "blocks" : "items";
                return UiIcon.resource(domain, "textures/" + folder + "/" + path + ".png", 16, 16);
            }
        }
        return UiIcon.pack("description");
    }

    static UiIcon aspectIcon(Aspect aspect) {
        if (aspect == null) {
            return UiIcon.pack("star");
        }
        ResourceLocation image = aspect.getImage();
        if (image == null) {
            return UiIcon.pack("star");
        }
        return UiIcon.resource(image.getResourceDomain(), image.getResourcePath(), 16, 16);
    }

    static List<String> itemTooltip(ItemStack stack, Minecraft mc, FontRenderer font) {
        List<String> lines = new ArrayList<String>();
        if (stack == null || mc == null || mc.thePlayer == null) {
            return lines;
        }
        @SuppressWarnings("unchecked")
        List<String> raw = stack.getTooltip(mc.thePlayer, mc.gameSettings.advancedItemTooltips);
        for (String line : raw) {
            if (line == null) {
                continue;
            }
            String value = String.valueOf(line);
            if (font == null) {
                lines.add(value);
            } else {
                lines.addAll(font.listFormattedStringToWidth(value, 190));
            }
        }
        return lines;
    }

    static boolean isAspectKnown(Minecraft mc, Aspect aspect) {
        if (aspect == null || mc == null || mc.thePlayer == null) {
            return false;
        }
        try {
            return ThaumcraftApiHelper.hasDiscoveredAspect(mc.thePlayer.getCommandSenderName(), aspect);
        } catch (RuntimeException e) {
            return false;
        }
    }

    static String aspectName(Aspect aspect) {
        if (aspect == null) {
            return "?";
        }
        String name = aspect.getName();
        return name == null || name.isEmpty() ? aspect.getTag() : name;
    }

    static void addWrapped(List<String> lines, FontRenderer font, String text, int width) {
        if (text == null || text.isEmpty()) {
            return;
        }
        lines.addAll(font.listFormattedStringToWidth(text, width));
    }

    static int color(int rgb) {
        return 0xFF000000 | (rgb & 0xFFFFFF);
    }
}
