package com.marrybye.thaumicyule.client.gui;

import net.minecraft.tileentity.TileEntity;

import com.marrybye.thaumicyule.client.ui.YuleUiDraw;
import com.marrybye.thaumicyule.client.ui.YuleUiPanel;
import com.marrybye.thaumicyule.client.ui.YuleUiTheme;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

/** Holiday Planning Table screen: festival level, points to next level, zone breakdown and tree summary. */
public class GuiYulePlanner extends GuiYuleBase {

    public GuiYulePlanner(int x, int y, int z) {
        super(x, y, z);
        this.xSize = 320;
        this.ySize = 280;
    }

    @Override
    protected String getTitleKey() {
        return "gui.thaumicyule.planner.title";
    }

    private TileEntityYuleTree getTree() {
        if (mc == null || mc.theWorld == null) {
            return null;
        }
        TileEntity tile = mc.theWorld.getTileEntity(tileX, tileY, tileZ);
        return tile instanceof TileEntityYuleTree ? (TileEntityYuleTree) tile : null;
    }

    @Override
    protected void drawContent(int mouseX, int mouseY, float partialTicks) {
        TileEntityYuleTree tree = getTree();
        if (tree == null) {
            return;
        }
        int leftX = guiLeft + 14;
        int leftW = 134;
        int rightX = guiLeft + 158;
        int rightW = 148;

        YuleUiDraw
            .sectionHeader(fontRendererObj, tr("gui.thaumicyule.planner.section.festival"), leftX, guiTop + 35, leftW);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.planner.level", tree.getFestivalLevel(), YuleFestival.MAX_LEVEL),
            leftX,
            guiTop + 49,
            YuleUiTheme.GOLD_LIGHT);
        YuleUiDraw
            .bar(leftX, guiTop + 63, leftW, 6, YuleFestival.progress(tree.getFestivalPoints()), YuleUiTheme.BAR_FILL);
        fontRendererObj.drawString(
            trf(
                "gui.thaumicyule.planner.points",
                tree.getFestivalPoints(),
                YuleFestival.getPointsForNextLevel(tree.getFestivalLevel()) < 0 ? tree.getFestivalPoints()
                    : YuleFestival.getPointsForNextLevel(tree.getFestivalLevel())),
            leftX,
            guiTop + 74,
            YuleUiTheme.MUTED);
        String nextText = tree.getFestivalLevel() >= YuleFestival.MAX_LEVEL ? tr("gui.thaumicyule.planner.maxlevel")
            : trf("gui.thaumicyule.planner.tonext", YuleFestival.pointsToNext(tree.getFestivalPoints()));
        fontRendererObj.drawString(nextText, leftX, guiTop + 86, YuleUiTheme.WARM);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.planner.radius", tree.getFestivalRadius()),
            leftX,
            guiTop + 98,
            YuleUiTheme.TEXT);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.planner.gifts", tree.getFestivalGiftsCount(), tree.getFestivalGiftsMax()),
            leftX,
            guiTop + 110,
            YuleUiTheme.TEXT);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.planner.remaining", tree.getFestivalGiftsRemaining()),
            leftX,
            guiTop + 122,
            tree.getFestivalGiftsRemaining() > 0 ? YuleUiTheme.WARM : YuleUiTheme.MUTED);
        YuleUiDraw.wrapped(
            fontRendererObj,
            tr("tooltip.thaumicyule.gift_finder"),
            leftX,
            guiTop + 138,
            leftW,
            YuleUiTheme.MUTED);

        YuleUiDraw.sectionHeader(
            fontRendererObj,
            tr("gui.thaumicyule.planner.section.breakdown"),
            rightX,
            guiTop + 35,
            rightW);
        int rowY = guiTop + 49;
        drawBreakdownRow(rightX, rowY, rightW, "gui.thaumicyule.planner.row.tree", tree.getFestivalTreePoints());
        drawBreakdownRow(
            rightX,
            rowY + 18,
            rightW,
            "gui.thaumicyule.planner.row.ornaments",
            tree.getFestivalOrnamentPoints());
        drawBreakdownRow(
            rightX,
            rowY + 36,
            rightW,
            trf("gui.thaumicyule.planner.row.decorations", tree.getFestivalDecorationCount()),
            tree.getFestivalDecorationCount() * 2);
        drawBreakdownRow(
            rightX,
            rowY + 54,
            rightW,
            trf("gui.thaumicyule.planner.row.tables", tree.getFestivalTableCount(), tree.getFestivalSetTableCount()),
            tree.getFestivalTablePoints());
        YuleUiDraw.rect(rightX, rowY + 75, rightX + rightW, rowY + 76, 0x66D7B45A);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.planner.row.total", tree.getFestivalPoints()),
            rightX,
            rowY + 80,
            YuleUiTheme.GOLD_LIGHT);

        YuleUiDraw.sectionHeader(
            fontRendererObj,
            tr("gui.thaumicyule.planner.section.tree"),
            leftX,
            guiTop + 176,
            xSize - 28);
        int stage = Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, tree.getStage()));
        String stageName = tr("gui.thaumicyule.tree.stage." + stage);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.planner.tree.stage", stageName, stage, TileEntityYuleTree.MAX_STAGE),
            leftX,
            guiTop + 190,
            YuleUiTheme.TEXT);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.planner.tree.height", (int) Math.ceil(TileEntityYuleTree.TREE_HEIGHTS[stage])),
            leftX,
            guiTop + 202,
            YuleUiTheme.TEXT);
        fontRendererObj.drawString(
            trf(
                "gui.thaumicyule.planner.tree.blessing",
                tr(
                    tree.getBlessing()
                        .getNameKey())),
            leftX,
            guiTop + 214,
            YuleUiTheme.TEXT);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.planner.tree.jars", tree.getJarsFound()),
            leftX,
            guiTop + 226,
            YuleUiTheme.MUTED);
    }

    private void drawBreakdownRow(int x, int y, int width, String label, int points) {
        YuleUiPanel.drawRow(x, y, width, 16, false, false);
        fontRendererObj.drawString(label, x + 5, y + 4, YuleUiTheme.TEXT);
        String pts = "+" + points;
        fontRendererObj
            .drawString(pts, x + width - 5 - fontRendererObj.getStringWidth(pts), y + 4, YuleUiTheme.GOLD_LIGHT);
    }
}
