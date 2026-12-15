package com.marrybye.thaumicyule.client.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import com.marrybye.thaumicyule.client.ui.YuleUiDraw;
import com.marrybye.thaumicyule.client.ui.YuleUiItem;
import com.marrybye.thaumicyule.client.ui.YuleUiPanel;
import com.marrybye.thaumicyule.client.ui.YuleUiTheme;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.container.ContainerYuleTree;
import com.marrybye.thaumicyule.common.game.YuleBlessing;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YuleHangingCategory;
import com.marrybye.thaumicyule.common.network.ThaumicYuleNetwork;
import com.marrybye.thaumicyule.common.network.YuleActionMessage;
import com.marrybye.thaumicyule.common.network.YuleActions;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

import thaumcraft.api.aspects.Aspect;

/** Thaum-Yolka screen with festival readout, aspect requirements, blessings and three hanging-decoration slots. */
public class GuiYuleTree extends GuiContainer {

    private static final int RIGHT_X = 142;
    private static final int RIGHT_W = 204;
    private static final int BLESSING_Y = 178;
    private static final int BLESSING_H = 22;
    private static final int BLESSING_STEP = 23;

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
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        TileEntityYuleTree tree = getTree();
        if (tree == null) {
            return;
        }
        int relX = mouseX - guiLeft;
        int relY = mouseY - guiTop;
        int stage = Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, tree.getStage()));

        fontRendererObj
            .drawStringWithShadow(StatCollectorTranslate("gui.thaumicyule.tree.title"), 16, 9, YuleUiTheme.GOLD_LIGHT);
        String stageName = StatCollectorTranslate("gui.thaumicyule.tree.stage." + stage);
        fontRendererObj
            .drawString(stageName, xSize - 16 - fontRendererObj.getStringWidth(stageName), 9, YuleUiTheme.GOLD_LIGHT);

        drawLeftColumn(tree, stage);
        drawRequirements(tree, stage);
        drawOrnamentSlots(tree);
        drawBlessings(tree, relX, relY);
    }

    private static String StatCollectorTranslate(String key) {
        return net.minecraft.util.StatCollector.translateToLocal(key);
    }

    private static String trf(String key, Object... args) {
        return net.minecraft.util.StatCollector.translateToLocalFormatted(key, args);
    }

    private void drawLeftColumn(TileEntityYuleTree tree, int stage) {
        int x = 14;
        int y = 36;
        YuleUiItem.drawItemScaled(fontRendererObj, mc, new ItemStack(ModBlocks.yuleTree), x + 2, y, 2.0F);
        fontRendererObj.drawString(
            StatCollectorTranslate("gui.thaumicyule.tree.stage." + stage),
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

        YuleUiDraw.wrapped(
            fontRendererObj,
            trf("gui.thaumicyule.tree.jarhint", com.marrybye.thaumicyule.Config.treeJarRadius),
            x,
            74,
            112,
            YuleUiTheme.TEXT);
        int jarColor = tree.getJarsFound() > 0 ? 0xFF9BD7FF : YuleUiTheme.MUTED;
        fontRendererObj.drawString(trf("gui.thaumicyule.tree.jars", tree.getJarsFound()), x, 106, jarColor);

        if (stage < TileEntityYuleTree.MAX_STAGE) {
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
                .drawString(trf("gui.thaumicyule.tree.progress", totalFed, totalNeed), x, 122, YuleUiTheme.MUTED);
            YuleUiDraw.bar(x, 134, 112, 5, progress, YuleUiTheme.BAR_FILL);
        } else {
            YuleUiDraw.wrapped(
                fontRendererObj,
                StatCollectorTranslate("gui.thaumicyule.tree.awakened"),
                x,
                118,
                112,
                YuleUiTheme.WARM);
        }

        // Festival summary in the lower left column.
        YuleUiDraw.sectionHeader(fontRendererObj, StatCollectorTranslate("gui.thaumicyule.tree.festival"), x, 154, 112);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.tree.festival.level", tree.getFestivalLevel()),
            x,
            167,
            YuleUiTheme.GOLD_LIGHT);
        YuleUiDraw.bar(x, 180, 112, 5, YuleFestival.progress(tree.getFestivalPoints()), YuleUiTheme.BAR_FILL);
        String pointsText = tree.getFestivalLevel() >= YuleFestival.MAX_LEVEL
            ? trf("gui.thaumicyule.tree.festival.pointsmax", tree.getFestivalPoints())
            : trf(
                "gui.thaumicyule.tree.festival.points",
                tree.getFestivalPoints(),
                YuleFestival.getPointsForNextLevel(tree.getFestivalLevel()));
        fontRendererObj.drawString(pointsText, x, 190, YuleUiTheme.MUTED);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.tree.festival.radius", tree.getFestivalRadius()),
            x,
            201,
            YuleUiTheme.MUTED);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.tree.festival.gifts", tree.getFestivalGiftsCount(), tree.getFestivalGiftsMax()),
            x,
            212,
            YuleUiTheme.TEXT);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.tree.festival.remaining", tree.getFestivalGiftsRemaining()),
            x,
            223,
            tree.getFestivalGiftsRemaining() > 0 ? YuleUiTheme.WARM : YuleUiTheme.MUTED);
    }

    private void drawRequirements(TileEntityYuleTree tree, int stage) {
        int x = RIGHT_X;
        int width = RIGHT_W;
        if (stage >= TileEntityYuleTree.MAX_STAGE) {
            YuleUiDraw.sectionHeader(
                fontRendererObj,
                StatCollectorTranslate("gui.thaumicyule.tree.requirements.done"),
                x,
                35,
                width);
            YuleUiDraw.wrapped(
                fontRendererObj,
                StatCollectorTranslate("gui.thaumicyule.tree.requirements.done.desc"),
                x,
                48,
                width,
                YuleUiTheme.TEXT);
            return;
        }
        YuleUiDraw
            .sectionHeader(fontRendererObj, StatCollectorTranslate("gui.thaumicyule.tree.requirements"), x, 35, width);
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
            trf("gui.thaumicyule.tree.hanging", tree.getFestivalOrnamentPoints()),
            RIGHT_X,
            116,
            RIGHT_W);
        YuleHangingCategory[] categories = YuleHangingCategory.values();
        for (int i = 0; i < categories.length; i++) {
            int centerX = ContainerYuleTree.ORNAMENT_SLOT_X[i] + 9;
            String label = StatCollectorTranslate(categories[i].getLabelKey());
            YuleUiDraw.centered(fontRendererObj, label, centerX, 129, YuleUiTheme.MUTED);
        }
    }

    private void drawBlessings(TileEntityYuleTree tree, int relX, int relY) {
        int x = RIGHT_X;
        int width = RIGHT_W;
        YuleUiDraw
            .sectionHeader(fontRendererObj, StatCollectorTranslate("gui.thaumicyule.tree.blessing"), x, 166, width);
        String radiusText = tree.getBlessingRadius() > 0
            ? trf("gui.thaumicyule.tree.blessing.active", tree.getBlessingRadius())
            : StatCollectorTranslate("gui.thaumicyule.tree.blessing.inactive");
        fontRendererObj.drawString(
            radiusText,
            x + width - fontRendererObj.getStringWidth(radiusText),
            166,
            tree.getBlessingRadius() > 0 ? YuleUiTheme.SUCCESS : YuleUiTheme.MUTED);

        YuleBlessing[] values = YuleBlessing.values();
        int selected = tree.getBlessingIndex() % values.length;
        for (int i = 0; i < values.length; i++) {
            int rowY = BLESSING_Y + i * BLESSING_STEP;
            boolean hovered = relX >= x && relX < x + width && relY >= rowY && relY < rowY + BLESSING_H;
            boolean isSelected = i == selected;
            YuleUiPanel.drawRow(x, rowY, width, BLESSING_H, isSelected, hovered);
            YuleBlessing blessing = values[i];
            fontRendererObj.drawString(
                StatCollectorTranslate(blessing.getNameKey()),
                x + 9,
                rowY + 2,
                isSelected ? YuleUiTheme.GOLD_LIGHT : YuleUiTheme.TEXT);
            fontRendererObj.drawString(
                StatCollectorTranslate("gui.thaumicyule.blessing." + blessing.getId() + ".short"),
                x + 9,
                rowY + 11,
                YuleUiTheme.MUTED);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0) {
            int relX = mouseX - guiLeft;
            int relY = mouseY - guiTop;
            if (relX >= RIGHT_X && relX < RIGHT_X + RIGHT_W) {
                for (int i = 0; i < YuleBlessing.values().length; i++) {
                    int rowY = BLESSING_Y + i * BLESSING_STEP;
                    if (relY >= rowY && relY < rowY + BLESSING_H) {
                        playClick();
                        TileEntityYuleTree tree = getTree();
                        if (tree != null) {
                            ThaumicYuleNetwork.INSTANCE.sendToServer(
                                new YuleActionMessage(
                                    tree.xCoord,
                                    tree.yCoord,
                                    tree.zCoord,
                                    YuleActions.SET_BLESSING,
                                    i));
                        }
                        return;
                    }
                }
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    private void playClick() {
        if (mc != null && mc.thePlayer != null) {
            mc.thePlayer.playSound("gui.button.press", 1.0F, 1.0F);
        }
    }
}
