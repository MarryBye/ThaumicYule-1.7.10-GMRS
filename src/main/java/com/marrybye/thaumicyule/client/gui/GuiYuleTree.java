package com.marrybye.thaumicyule.client.gui;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleBlessing;
import com.marrybye.thaumicyule.common.network.YuleActions;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

import thaumcraft.api.aspects.Aspect;

public class GuiYuleTree extends GuiYuleBase {

    private static final int BLESSING_X = 132;
    private static final int BLESSING_Y = 144;
    private static final int BLESSING_W = 154;
    private static final int BLESSING_H = 22;
    private static final int BLESSING_STEP = 23;

    public GuiYuleTree(int x, int y, int z) {
        super(x, y, z);
    }

    @Override
    protected String getTitleKey() {
        return "gui.thaumicyule.tree.title";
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
        int stage = Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, tree.getStage()));

        String stageName = tr("gui.thaumicyule.tree.stage." + stage);
        fontRendererObj.drawString(
            stageName,
            guiLeft + xSize - 14 - fontRendererObj.getStringWidth(stageName),
            guiTop + 9,
            COLOR_GOLD_LIGHT);

        drawLeftColumn(tree, stage);
        drawRequirements(tree, stage);
        drawBlessings(tree, stage, mouseX, mouseY);
    }

    private void drawLeftColumn(TileEntityYuleTree tree, int stage) {
        int x = guiLeft + 14;
        int y = guiTop + 38;
        drawItemScaled(new ItemStack(ModBlocks.yuleTree), x + 2, y, 2.0F);
        fontRendererObj.drawString(tr("gui.thaumicyule.tree.stage." + stage), x + 40, y + 2, COLOR_GOLD_LIGHT);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.tree.stageof", stage, TileEntityYuleTree.MAX_STAGE),
            x + 40,
            y + 14,
            COLOR_TEXT);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.tree.height", (int) Math.ceil(TileEntityYuleTree.TREE_HEIGHTS[stage])),
            x + 40,
            y + 25,
            COLOR_MUTED);

        int textY = y + 40;
        drawWrapped(trf("gui.thaumicyule.tree.jarhint", Config.treeJarRadius), x, textY, 108, COLOR_TEXT);
        int jarsY = textY
            + fontRendererObj.listFormattedStringToWidth(trf("gui.thaumicyule.tree.jarhint", Config.treeJarRadius), 108)
                .size() * 9
            + 4;
        int jarColor = tree.getJarsFound() > 0 ? 0xFF9BD7FF : COLOR_MUTED;
        fontRendererObj.drawString(trf("gui.thaumicyule.tree.jars", tree.getJarsFound()), x, jarsY, jarColor);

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
            int barY = guiTop + 150;
            fontRendererObj
                .drawString(trf("gui.thaumicyule.tree.progress", totalFed, totalNeed), x, barY - 11, COLOR_MUTED);
            drawBar(x, barY, 108, 5, progress, 0xFF6FC59A);
        } else {
            drawWrapped(tr("gui.thaumicyule.tree.awakened"), x, guiTop + 146, 108, 0xFFFFD86B);
        }
        if (stage > 1) {
            fontRendererObj
                .drawString(trf("gui.thaumicyule.tree.radius", tree.getBlessingRadius()), x, guiTop + 172, COLOR_MUTED);
        }
    }

    private void drawRequirements(TileEntityYuleTree tree, int stage) {
        int x = guiLeft + BLESSING_X;
        int width = BLESSING_W;
        if (stage >= TileEntityYuleTree.MAX_STAGE) {
            drawSectionHeader(tr("gui.thaumicyule.tree.requirements.done"), x, guiTop + 35, width);
            drawWrapped(tr("gui.thaumicyule.tree.requirements.done.desc"), x, guiTop + 50, width, COLOR_TEXT);
            return;
        }
        drawSectionHeader(tr("gui.thaumicyule.tree.requirements"), x, guiTop + 35, width);
        int count = TileEntityYuleTree.getRequiredAspectCount(stage);
        for (int i = 0; i < count; i++) {
            Aspect aspect = TileEntityYuleTree.getRequiredAspect(stage, i);
            int required = TileEntityYuleTree.getRequiredAmount(stage, i);
            int fed = Math.min(required, tree.getFedAmount(aspect));
            int rowY = guiTop + 50 + i * 26;
            drawAspect(aspect, x, rowY);
            String name = aspect.getLocalizedDescription();
            if (name == null || name.isEmpty()) {
                name = aspect.getName();
            }
            name = EnumChatFormatting.getTextWithoutFormattingCodes(name);
            fontRendererObj.drawString(name, x + 21, rowY + 1, COLOR_TEXT);
            String amount = fed + " / " + required;
            fontRendererObj.drawString(
                amount,
                x + width - fontRendererObj.getStringWidth(amount),
                rowY + 1,
                fed >= required ? 0xFF9BE3A8 : COLOR_MUTED);
            drawBar(x + 21, rowY + 12, width - 21, 5, required <= 0 ? 0.0F : (float) fed / required, 0xFF6FC59A);
        }
    }

    private void drawBlessings(TileEntityYuleTree tree, int stage, int mouseX, int mouseY) {
        int x = guiLeft + BLESSING_X;
        int width = BLESSING_W;
        drawSectionHeader(tr("gui.thaumicyule.tree.blessing"), x, guiTop + 130, width);
        String radiusText = tree.getBlessingRadius() > 0
            ? trf("gui.thaumicyule.tree.blessing.active", tree.getBlessingRadius())
            : tr("gui.thaumicyule.tree.blessing.inactive");
        fontRendererObj.drawString(
            radiusText,
            x + width - fontRendererObj.getStringWidth(radiusText),
            guiTop + 130,
            tree.getBlessingRadius() > 0 ? 0xFF9BE3A8 : COLOR_MUTED);

        YuleBlessing[] values = YuleBlessing.values();
        int selected = tree.getBlessingIndex() % values.length;
        for (int i = 0; i < values.length; i++) {
            int rowX = x;
            int rowY = guiTop + BLESSING_Y + i * BLESSING_STEP;
            boolean hovered = mouseX >= rowX && mouseX < rowX + width && mouseY >= rowY && mouseY < rowY + BLESSING_H;
            boolean isSelected = i == selected;
            int border = isSelected ? COLOR_GOLD : (hovered ? 0xFFE7C16B : 0xFF33594A);
            int fill = isSelected ? 0xFF4B2C20 : (hovered ? 0xFF284D3E : 0xFF1E3F33);
            drawRect(rowX, rowY, rowX + width, rowY + BLESSING_H, border);
            drawRect(rowX + 1, rowY + 1, rowX + width - 1, rowY + BLESSING_H - 1, fill);
            if (isSelected) {
                drawRect(rowX + 1, rowY + 1, rowX + 4, rowY + BLESSING_H - 1, COLOR_GOLD);
            }
            YuleBlessing blessing = values[i];
            fontRendererObj
                .drawString(tr(blessing.getNameKey()), rowX + 9, rowY + 2, isSelected ? COLOR_GOLD_LIGHT : COLOR_TEXT);
            fontRendererObj.drawString(
                tr("gui.thaumicyule.blessing." + blessing.getId() + ".short"),
                rowX + 9,
                rowY + 11,
                COLOR_MUTED);
        }
    }

    @Override
    protected boolean onCustomClick(int mouseX, int mouseY) {
        if (mouseX < guiLeft + BLESSING_X || mouseX >= guiLeft + BLESSING_X + BLESSING_W) {
            return false;
        }
        for (int i = 0; i < YuleBlessing.values().length; i++) {
            int rowY = guiTop + BLESSING_Y + i * BLESSING_STEP;
            if (mouseY >= rowY && mouseY < rowY + BLESSING_H) {
                playClick();
                sendAction(YuleActions.SET_BLESSING, i);
                return true;
            }
        }
        return false;
    }
}
