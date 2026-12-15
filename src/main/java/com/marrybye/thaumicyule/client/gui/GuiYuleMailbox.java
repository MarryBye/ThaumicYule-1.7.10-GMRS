package com.marrybye.thaumicyule.client.gui;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.client.ui.YuleUiButton;
import com.marrybye.thaumicyule.client.ui.YuleUiPanel;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleFestival;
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
        if (!pending) {
            claimRequested = false;
        }
        YuleUiButton claim = getButton(CLAIM_BUTTON);
        if (claim != null) {
            claim.setEnabled(pending && !claimRequested);
        }

        drawLeftColumn(mailbox);
        drawDecorationColumn(mailbox, mouseX, mouseY);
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
        drawInset(x, y, 104, 44);
        long now = System.currentTimeMillis();
        int bob = pending ? (int) Math.round(Math.sin(now / 320.0D) * 2.0D) : 0;
        drawItemScaled(icon, x + 34, y + 6 + bob, 2.0F);
        if (pending) {
            for (int i = 0; i < 4; i++) {
                double phase = now / 560.0D + i * 1.5708D;
                if (Math.sin(phase) < 0.15D) {
                    continue;
                }
                int sx = x + 10 + (i * 23) % 84;
                int sy = y + 4 + (i * 11) % 30 + bob;
                int color = i % 2 == 0 ? 0xFFFFE9A8 : 0xFFFFFFFF;
                drawRect(sx, sy, sx + 2, sy + 2, color);
                drawRect(sx - 1, sy + 1, sx + 3, sy + 2, 0x88FFE9A8);
            }
        }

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
            drawCenteredString(fontRendererObj, time, x + 52, guiTop + 103, COLOR_GOLD_LIGHT);
        }
        drawCenteredString(
            fontRendererObj,
            trf("gui.thaumicyule.mailbox.interval", Config.mailboxIntervalMinutes),
            x + 52,
            guiTop + 148,
            COLOR_MUTED);
        drawWrapped(tr("gui.thaumicyule.mailbox.realtime"), x, guiTop + 162, 104, COLOR_MUTED);
    }

    private void drawDecorationColumn(TileEntityYuleMailbox mailbox, int mouseX, int mouseY) {
        int x = guiLeft + 136;
        int width = 152;
        int level = mailbox.getFestivalLevel();
        if (mc != null && mc.theWorld != null) {
            level = YuleFestival.findMoodLevelAt(mc.theWorld, tileX + 0.5D, tileY + 0.5D, tileZ + 0.5D);
        }
        YuleMailboxRarity current = YuleMailboxRarity.fromFestivalLevel(level);

        drawSectionHeader(tr("gui.thaumicyule.mailbox.festival"), x, guiTop + 35, width - 14);
        java.util.List<String> helpLines = new java.util.ArrayList<String>();
        addTooltipWrapped(helpLines, tr("gui.thaumicyule.mailbox.rollhint"));
        addHelpIcon(mouseX, mouseY, 136 + width - 11, 33, helpLines);

        fontRendererObj.drawString(trf("gui.thaumicyule.mailbox.levelvalue", level), x, guiTop + 48, COLOR_TEXT);

        int nextThreshold;
        switch (current) {
            case COMMON:
                nextThreshold = Config.mailboxRareFestivalLevel;
                break;
            case RARE:
                nextThreshold = Config.mailboxEpicFestivalLevel;
                break;
            case EPIC:
                nextThreshold = Config.mailboxLegendaryFestivalLevel;
                break;
            case LEGENDARY:
            default:
                nextThreshold = -1;
                break;
        }
        float progress = nextThreshold <= 0 ? 1.0F
            : Math.max(0.0F, Math.min(1.0F, (float) level / Math.max(1, nextThreshold)));
        drawBar(x, guiTop + 61, width, 6, progress, 0xFF6FC59A);
        String goalText = nextThreshold <= 0 ? tr("gui.thaumicyule.mailbox.maxrarity")
            : trf("gui.thaumicyule.mailbox.nextraritylevel", Math.max(0, nextThreshold - level));
        fontRendererObj.drawString(goalText, x, guiTop + 71, COLOR_MUTED);

        YuleMailboxRarity[] rarities = YuleMailboxRarity.values();
        int[] thresholds = { 0, Config.mailboxRareFestivalLevel, Config.mailboxEpicFestivalLevel,
            Config.mailboxLegendaryFestivalLevel };
        for (int i = 0; i < rarities.length; i++) {
            int rowY = guiTop + 86 + i * 17;
            YuleMailboxRarity rarity = rarities[i];
            boolean active = rarity == current;
            boolean unlocked = level >= thresholds[i];
            int rowColor = active ? COLOR_GOLD_LIGHT : (unlocked ? COLOR_TEXT : COLOR_MUTED);
            if (active) {
                YuleUiPanel.drawRow(x - 3, rowY - 2, width + 6, 14, true, false);
            }
            drawRect(x, rowY + 1, x + 7, rowY + 8, 0xFF000000 | rarity.getColor());
            fontRendererObj.drawString(tr(rarity.getNameKey()), x + 13, rowY + 1, rowColor);
            String need = i == 0 ? "" : String.valueOf(thresholds[i]);
            fontRendererObj.drawString(need, x + width - fontRendererObj.getStringWidth(need), rowY + 1, rowColor);
        }
    }

    @Override
    protected void onButton(int id) {
        if (id == CLAIM_BUTTON) {
            claimRequested = true;
            YuleUiButton button = getButton(CLAIM_BUTTON);
            if (button != null) {
                button.setEnabled(false);
            }
            sendAction(YuleActions.CLAIM_MAILBOX, 0);
        }
    }
}
