package com.marrybye.thaumicyule.client.gui;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;
import com.marrybye.thaumicyule.common.network.YuleActions;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;

public class GuiYuleMailbox extends GuiYuleBase {

    private static final int CLAIM_BUTTON = 1;
    private boolean claimRequested;

    public GuiYuleMailbox(int x, int y, int z) {
        super(x, y, z);
    }

    @Override
    protected String getTitleKey() {
        return "gui.thaumicyule.mailbox.title";
    }

    private TileEntityYuleMailbox getMailbox() {
        if (mc == null || mc.theWorld == null) {
            return null;
        }
        TileEntity tile = mc.theWorld.getTileEntity(tileX, tileY, tileZ);
        return tile instanceof TileEntityYuleMailbox ? (TileEntityYuleMailbox) tile : null;
    }

    @Override
    protected void buildButtons() {
        addButton(CLAIM_BUTTON, 160, 192, 124, 24, "gui.thaumicyule.mailbox.claim");
    }

    @Override
    protected void drawContent(int mouseX, int mouseY, float partialTicks) {
        TileEntityYuleMailbox mailbox = getMailbox();
        if (mailbox == null) {
            return;
        }
        boolean pending = mailbox.hasPendingGift();
        YuleButton claim = getButton(CLAIM_BUTTON);
        if (claim != null) {
            claim.enabled = pending && !claimRequested;
        }

        drawLeftColumn(mailbox);
        drawDecorationColumn(mailbox);
    }

    private void drawLeftColumn(TileEntityYuleMailbox mailbox) {
        int x = guiLeft + 16;
        int y = guiTop + 38;
        boolean pending = mailbox.hasPendingGift();
        ItemStack icon;
        if (pending) {
            icon = mailbox.getPendingGift()
                .copy();
        } else {
            icon = new ItemStack(ModBlocks.yuleDecor, 1, 8);
        }
        drawPanelInset(x, y, 104, 44);
        drawItemScaled(icon, x + 34, y + 6, 2.0F);

        if (pending) {
            YuleMailboxRarity rarity = mailbox.getPendingRarity();
            drawCenteredString(
                fontRendererObj,
                tr("gui.thaumicyule.mailbox.waiting"),
                x + 52,
                guiTop + 88,
                COLOR_GOLD_LIGHT);
            String rarityName = tr(rarity.getNameKey());
            drawCenteredString(fontRendererObj, rarityName, x + 52, guiTop + 101, 0xFF000000 | rarity.getColor());
            String giftName = mailbox.getPendingGift()
                .getDisplayName();
            drawWrapped(giftName, x, guiTop + 114, 104, COLOR_TEXT);
        } else {
            drawCenteredString(fontRendererObj, tr("gui.thaumicyule.mailbox.next"), x + 52, guiTop + 88, COLOR_TEXT);
            long remaining = Math.max(0L, mailbox.getNextGiftAt() - System.currentTimeMillis());
            String time = formatDuration(remaining);
            GL11.glPushMatrix();
            GL11.glTranslatef(x + 52.0F - fontRendererObj.getStringWidth(time) * 0.75F, guiTop + 101.0F, 0.0F);
            GL11.glScalef(1.5F, 1.5F, 1.0F);
            fontRendererObj.drawString(time, 0, 0, COLOR_GOLD_LIGHT);
            GL11.glPopMatrix();
        }
        drawWrapped(tr("gui.thaumicyule.mailbox.realtime"), x, guiTop + 138, 104, COLOR_MUTED);
        drawWrapped(
            trf("gui.thaumicyule.mailbox.interval", Config.mailboxIntervalMinutes),
            x,
            guiTop + 164,
            104,
            COLOR_MUTED);
    }

    private void drawDecorationColumn(TileEntityYuleMailbox mailbox) {
        int x = guiLeft + 136;
        int width = 152;
        int decorations = mailbox.getDecorations();
        YuleMailboxRarity current = YuleMailboxRarity.fromDecorations(decorations);

        drawSectionHeader(tr("gui.thaumicyule.mailbox.decorations"), x, guiTop + 35, width);
        String radiusText = trf("gui.thaumicyule.mailbox.radius", Config.mailboxDecorationRadius);
        fontRendererObj
            .drawString(radiusText, x + width - fontRendererObj.getStringWidth(radiusText), guiTop + 35, COLOR_MUTED);

        String countText = String.valueOf(decorations);
        fontRendererObj.drawString(trf("gui.thaumicyule.mailbox.decorcount", countText), x, guiTop + 48, COLOR_TEXT);

        int nextThreshold = current == YuleMailboxRarity.LEGENDARY ? Config.mailboxLegendaryDecorations
            : current == YuleMailboxRarity.EPIC ? Config.mailboxLegendaryDecorations
                : current == YuleMailboxRarity.RARE ? Config.mailboxEpicDecorations : Config.mailboxRareDecorations;
        float progress = current == YuleMailboxRarity.LEGENDARY ? 1.0F
            : Math.max(0.0F, Math.min(1.0F, (float) decorations / Math.max(1, nextThreshold)));
        drawBar(x, guiTop + 61, width, 6, progress, 0xFF6FC59A);
        String goalText = current == YuleMailboxRarity.LEGENDARY ? tr("gui.thaumicyule.mailbox.maxrarity")
            : trf("gui.thaumicyule.mailbox.nextrarity", Math.max(0, nextThreshold - decorations));
        fontRendererObj.drawString(goalText, x, guiTop + 71, COLOR_MUTED);

        YuleMailboxRarity[] rarities = YuleMailboxRarity.values();
        int[] thresholds = { 0, Config.mailboxRareDecorations, Config.mailboxEpicDecorations,
            Config.mailboxLegendaryDecorations };
        for (int i = 0; i < rarities.length; i++) {
            int rowY = guiTop + 86 + i * 17;
            YuleMailboxRarity rarity = rarities[i];
            boolean active = rarity == current;
            boolean unlocked = decorations >= thresholds[i];
            int rowColor = active ? COLOR_GOLD_LIGHT : (unlocked ? COLOR_TEXT : COLOR_MUTED);
            if (active) {
                drawRect(x - 3, rowY - 2, x + width + 3, rowY + 11, 0x55D7B45A);
            }
            drawRect(x, rowY + 1, x + 7, rowY + 8, 0xFF000000 | rarity.getColor());
            fontRendererObj.drawString(tr(rarity.getNameKey()), x + 13, rowY + 1, rowColor);
            String need = String.valueOf(thresholds[i]);
            fontRendererObj.drawString(need, x + width - fontRendererObj.getStringWidth(need), rowY + 1, rowColor);
        }
        drawWrapped(tr("gui.thaumicyule.mailbox.rollhint"), x, guiTop + 158, width, COLOR_MUTED);
    }

    private void drawPanelInset(int x, int y, int width, int height) {
        drawRect(x - 1, y - 1, x + width + 1, y + height + 1, 0xFF33594A);
        drawRect(x, y, x + width, y + height, COLOR_PANEL_INNER);
    }

    @Override
    protected void onButton(int id) {
        if (id == CLAIM_BUTTON) {
            claimRequested = true;
            YuleButton button = getButton(CLAIM_BUTTON);
            if (button != null) {
                button.enabled = false;
            }
            sendAction(YuleActions.CLAIM_MAILBOX, 0);
        }
    }
}
