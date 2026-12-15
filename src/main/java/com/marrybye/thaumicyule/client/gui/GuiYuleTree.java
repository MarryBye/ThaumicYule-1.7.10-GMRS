package com.marrybye.thaumicyule.client.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.client.ui.YuleUiDraw;
import com.marrybye.thaumicyule.client.ui.YuleUiItem;
import com.marrybye.thaumicyule.client.ui.YuleUiPanel;
import com.marrybye.thaumicyule.client.ui.YuleUiTheme;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.container.ContainerYuleTree;
import com.marrybye.thaumicyule.common.game.YuleHangingCategory;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

import thaumcraft.api.aspects.Aspect;

/**
 * Thaum-Yolka container screen: tree level and essentia requirements, mood points, three ornament slots and inventory.
 */
public class GuiYuleTree extends GuiContainer {

    private static final int RIGHT_X = 142;
    private static final int RIGHT_W = 204;

    private final ContainerYuleTree container;

    public GuiYuleTree(ContainerYuleTree container) {
        super(container);
        this.container = container;
        this.xSize = ContainerYuleTree.GUI_WIDTH;
        this.ySize = ContainerYuleTree.GUI_HEIGHT;
    }

    private TileEntityYuleTree getTree() {
        return container != null ? container.getTree() : null;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        YuleUiPanel.drawChrome(guiLeft, guiTop, xSize, ySize);
        YuleUiPanel.drawSnow(guiLeft, guiTop, xSize, ySize);

        // Player inventory panel and slot wells, so the slots read as a real inventory instead of empty positions.
        YuleUiPanel.drawInset(guiLeft + 94, guiTop + 249, 172, 84);
        for (Object entry : container.inventorySlots) {
            if (!(entry instanceof Slot)) {
                continue;
            }
            Slot slot = (Slot) entry;
            int sx = guiLeft + slot.xDisplayPosition;
            int sy = guiTop + slot.yDisplayPosition;
            YuleUiDraw.rect(sx - 1, sy - 1, sx + 17, sy + 17, YuleUiTheme.BORDER);
            YuleUiDraw.rect(sx, sy, sx + 16, sy + 16, 0xFF10251D);
            YuleUiDraw.rect(sx, sy, sx + 15, sy + 1, 0x66000000);
            YuleUiDraw.rect(sx, sy, sx + 1, sy + 15, 0x66000000);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        TileEntityYuleTree tree = getTree();
        if (tree == null) {
            return;
        }
        int stage = Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, tree.getStage()));

        fontRendererObj.drawStringWithShadow(
            StatCollector.translateToLocal("gui.thaumicyule.tree.title"),
            16,
            9,
            YuleUiTheme.GOLD_LIGHT);
        String stageName = StatCollector.translateToLocal("gui.thaumicyule.tree.stage." + stage);
        fontRendererObj
            .drawString(stageName, xSize - 16 - fontRendererObj.getStringWidth(stageName), 9, YuleUiTheme.GOLD_LIGHT);

        drawLeftColumn(tree, stage);
        drawRequirements(tree, stage);
        drawOrnamentSlots(tree);
    }

    private static String trf(String key, Object... args) {
        return StatCollector.translateToLocalFormatted(key, args);
    }

    private void drawLeftColumn(TileEntityYuleTree tree, int stage) {
        int x = 14;
        int y = 36;
        YuleUiItem.drawItemScaled(fontRendererObj, mc, new ItemStack(ModBlocks.yuleTree), x + 2, y, 2.0F);
        fontRendererObj.drawString(
            StatCollector.translateToLocal("gui.thaumicyule.tree.stage." + stage),
            x + 40,
            y + 2,
            YuleUiTheme.GOLD_LIGHT);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.tree.stageof", stage, TileEntityYuleTree.MAX_STAGE),
            x + 40,
            y + 14,
            YuleUiTheme.TEXT);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.tree.height", (int) Math.ceil(TileEntityYuleTree.TREE_HEIGHTS[stage])),
            x + 40,
            y + 26,
            YuleUiTheme.MUTED);

        if (stage < TileEntityYuleTree.MAX_STAGE) {
            String jarHint = trf("gui.thaumicyule.tree.jarhint", Config.treeJarRadius);
            YuleUiDraw.wrapped(fontRendererObj, jarHint, x, 72, 112, YuleUiTheme.TEXT);
            int cursorY = 72 + fontRendererObj.listFormattedStringToWidth(jarHint, 112)
                .size() * fontRendererObj.FONT_HEIGHT + 2;
            int jarColor = tree.getJarsFound() > 0 ? 0xFF9BD7FF : YuleUiTheme.MUTED;
            fontRendererObj.drawString(trf("gui.thaumicyule.tree.jars", tree.getJarsFound()), x, cursorY, jarColor);
            cursorY += 12;
            if (tree.getVoidJarsFound() > 0) {
                fontRendererObj.drawString(
                    trf("gui.thaumicyule.tree.voidjars", tree.getVoidJarsFound()),
                    x,
                    cursorY,
                    YuleUiTheme.WARM);
                cursorY += 11;
            }
            int totalFed = 0;
            int totalNeed = 0;
            int count = TileEntityYuleTree.getRequiredAspectCount(stage);
            for (int i = 0; i < count; i++) {
                Aspect aspect = TileEntityYuleTree.getRequiredAspect(stage, i);
                int need = TileEntityYuleTree.getRequiredAmount(stage, i);
                totalNeed += need;
                totalFed += Math.min(need, tree.getFedAmount(aspect));
            }
            float progress = totalNeed <= 0 ? 0.0F : (float) totalFed / (float) totalNeed;
            fontRendererObj
                .drawString(trf("gui.thaumicyule.tree.progress", totalFed, totalNeed), x, cursorY, YuleUiTheme.MUTED);
            YuleUiDraw.bar(x, cursorY + 12, 112, 5, progress, YuleUiTheme.BAR_FILL);
        } else {
            YuleUiDraw.wrapped(
                fontRendererObj,
                StatCollector.translateToLocal("gui.thaumicyule.tree.awakened"),
                x,
                74,
                112,
                YuleUiTheme.WARM);
        }

        YuleUiDraw
            .sectionHeader(fontRendererObj, StatCollector.translateToLocal("gui.thaumicyule.tree.mood"), x, 154, 112);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.tree.mood.tree", tree.getTreeMoodPoints()),
            x,
            168,
            YuleUiTheme.GOLD_LIGHT);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.tree.mood.ornaments", tree.getOrnamentMoodPoints()),
            x,
            181,
            YuleUiTheme.TEXT);
        YuleUiDraw.wrapped(
            fontRendererObj,
            StatCollector.translateToLocal("gui.thaumicyule.tree.mood.region"),
            x,
            198,
            112,
            YuleUiTheme.MUTED);
    }

    private void drawRequirements(TileEntityYuleTree tree, int stage) {
        int x = RIGHT_X;
        int width = RIGHT_W;
        if (stage >= TileEntityYuleTree.MAX_STAGE) {
            YuleUiDraw.sectionHeader(
                fontRendererObj,
                StatCollector.translateToLocal("gui.thaumicyule.tree.requirements.done"),
                x,
                35,
                width);
            YuleUiDraw.wrapped(
                fontRendererObj,
                StatCollector.translateToLocal("gui.thaumicyule.tree.requirements.done.desc"),
                x,
                48,
                width,
                YuleUiTheme.TEXT);
            return;
        }
        YuleUiDraw.sectionHeader(
            fontRendererObj,
            StatCollector.translateToLocal("gui.thaumicyule.tree.requirements"),
            x,
            35,
            width);
        int count = TileEntityYuleTree.getRequiredAspectCount(stage);
        for (int i = 0; i < count; i++) {
            Aspect aspect = TileEntityYuleTree.getRequiredAspect(stage, i);
            int required = TileEntityYuleTree.getRequiredAmount(stage, i);
            int fed = Math.min(required, tree.getFedAmount(aspect));
            int rowY = 49 + i * 22;
            YuleUiItem.drawAspect(mc, aspect, x, rowY);
            String name = aspect.getLocalizedDescription();
            if (name == null || name.isEmpty()) {
                name = aspect.getName();
            }
            name = EnumChatFormatting.getTextWithoutFormattingCodes(name);
            fontRendererObj.drawString(name, x + 21, rowY + 1, YuleUiTheme.TEXT);
            String amount = fed + " / " + required;
            fontRendererObj.drawString(
                amount,
                x + width - fontRendererObj.getStringWidth(amount),
                rowY + 1,
                fed >= required ? YuleUiTheme.SUCCESS : YuleUiTheme.MUTED);
            YuleUiDraw.bar(
                x + 21,
                rowY + 11,
                width - 21,
                4,
                required <= 0 ? 0.0F : (float) fed / required,
                YuleUiTheme.BAR_FILL);
        }
    }

    private void drawOrnamentSlots(TileEntityYuleTree tree) {
        YuleUiDraw.sectionHeader(
            fontRendererObj,
            trf("gui.thaumicyule.tree.hanging", tree.getOrnamentMoodPoints()),
            RIGHT_X,
            119,
            RIGHT_W);
        YuleHangingCategory[] categories = YuleHangingCategory.values();
        for (int i = 0; i < categories.length; i++) {
            int centerX = ContainerYuleTree.ORNAMENT_SLOT_X[i] + 9;
            String label = StatCollector.translateToLocal(categories[i].getLabelKey());
            YuleUiDraw.centered(fontRendererObj, label, centerX, 130, YuleUiTheme.MUTED);
        }
        String ornamentHint = trf("gui.thaumicyule.tree.ornament.hint", tree.getStage());
        YuleUiDraw.wrapped(fontRendererObj, ornamentHint, RIGHT_X, 164, RIGHT_W, YuleUiTheme.MUTED);
        if (tree.getStage() == 0) {
            int lines = fontRendererObj.listFormattedStringToWidth(ornamentHint, RIGHT_W)
                .size();
            YuleUiDraw.wrapped(
                fontRendererObj,
                StatCollector.translateToLocal("gui.thaumicyule.tree.ornament.level0"),
                RIGHT_X,
                164 + lines * fontRendererObj.FONT_HEIGHT + 2,
                RIGHT_W,
                YuleUiTheme.WARM);
        }
    }
}
