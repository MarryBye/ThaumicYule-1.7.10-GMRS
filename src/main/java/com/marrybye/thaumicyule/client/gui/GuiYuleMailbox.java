package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.client.ui.YuleUiButton;
import com.marrybye.thaumicyule.client.ui.YuleUiDraw;
import com.marrybye.thaumicyule.client.ui.YuleUiItem;
import com.marrybye.thaumicyule.client.ui.YuleUiLayout;
import com.marrybye.thaumicyule.client.ui.YuleUiPanel;
import com.marrybye.thaumicyule.client.ui.YuleUiSection;
import com.marrybye.thaumicyule.client.ui.YuleUiTheme;
import com.marrybye.thaumicyule.client.ui.YuleUiTooltip;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YuleLoot;
import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;
import com.marrybye.thaumicyule.common.network.YuleActions;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;

public class GuiYuleMailbox extends GuiYuleBase {

    private static final int CLAIM_BUTTON = 1;
    private static final YuleUiLayout.Columns COLUMNS = YuleUiLayout
        .columns(0, YuleUiTheme.PANEL_WIDTH, 16, 12, 16, 104);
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
        addButton(CLAIM_BUTTON, COLUMNS.rightX, 192, COLUMNS.rightWidth, 24, "gui.thaumicyule.mailbox.claim");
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
            List<String> lines = new ArrayList<String>();
            lines.add("\u00A7e" + tr("gui.thaumicyule.mailbox.claim"));
            if (pending && !claimRequested) {
                addTooltipWrapped(lines, tr("gui.thaumicyule.mailbox.claim.ready"));
            } else if (pending) {
                addTooltipWrapped(lines, tr("gui.thaumicyule.mailbox.claim.opening"));
            } else {
                long remaining = Math.max(0L, mailbox.getNextGiftAt() - System.currentTimeMillis());
                addTooltipWrapped(lines, trf("gui.thaumicyule.mailbox.claim.wait", formatDuration(remaining)));
            }
            claim.setTooltipLines(lines);
        }

        drawLeftColumn(mailbox);
        drawDecorationColumn(mailbox, mouseX, mouseY);
    }

    private void drawLeftColumn(TileEntityYuleMailbox mailbox) {
        int x = guiLeft + COLUMNS.leftX;
        int width = COLUMNS.leftWidth;
        int centerX = x + width / 2;
        int y = guiTop + 38;
        boolean pending = mailbox.hasPendingGift();
        ItemStack icon;
        if (pending) {
            icon = mailbox.getPendingGift()
                .copy();
        } else {
            icon = new ItemStack(ModBlocks.yuleDecor, 1, 8);
        }
        drawInset(x, y, width, 44);
        long now = System.currentTimeMillis();
        int bob = pending ? (int) Math.round(Math.sin(now / 320.0D) * 2.0D) : 0;
        drawItemScaled(icon, x + (width - 32) / 2, y + 6 + bob, 2.0F);
        if (pending) {
            for (int i = 0; i < 4; i++) {
                double phase = now / 560.0D + i * 1.5708D;
                if (Math.sin(phase) < 0.15D) {
                    continue;
                }
                int sx = x + 10 + (i * 23) % Math.max(1, width - 20);
                int sy = y + 4 + (i * 11) % 30 + bob;
                int color = i % 2 == 0 ? YuleUiTheme.MAILBOX_SPARKLE_WARM : YuleUiTheme.MAILBOX_SPARKLE;
                YuleUiDraw.rect(sx, sy, sx + 2, sy + 2, color);
                YuleUiDraw.rect(sx - 1, sy + 1, sx + 3, sy + 2, YuleUiTheme.MAILBOX_SPARKLE_GLOW);
            }
        }

        if (pending) {
            YuleMailboxRarity rarity = mailbox.getPendingRarity();
            YuleUiDraw.centered(
                fontRendererObj,
                tr("gui.thaumicyule.mailbox.waiting"),
                centerX,
                guiTop + 88,
                COLOR_GOLD_LIGHT);
            String rarityName = tr(rarity.getNameKey());
            YuleUiDraw
                .centered(fontRendererObj, rarityName, centerX, guiTop + 101, YuleUiTheme.opaque(rarity.getColor()));
            String giftName = YuleLoot.displayNameWithCount(mailbox.getPendingGift());
            drawWrapped(giftName, x, guiTop + 114, width, COLOR_TEXT);
        } else {
            YuleUiDraw.centered(fontRendererObj, tr("gui.thaumicyule.mailbox.next"), centerX, guiTop + 88, COLOR_TEXT);
            long remaining = Math.max(0L, mailbox.getNextGiftAt() - System.currentTimeMillis());
            String time = formatDuration(remaining);
            YuleUiDraw.centered(fontRendererObj, time, centerX, guiTop + 103, COLOR_GOLD_LIGHT);
        }
        YuleUiDraw.centered(
            fontRendererObj,
            trf("gui.thaumicyule.mailbox.interval", Config.mailboxIntervalMinutes),
            centerX,
            guiTop + 148,
            COLOR_MUTED);
        drawWrapped(tr("gui.thaumicyule.mailbox.realtime"), x, guiTop + 162, width, COLOR_MUTED);
    }

    private void drawDecorationColumn(TileEntityYuleMailbox mailbox, int mouseX, int mouseY) {
        int x = guiLeft + COLUMNS.rightX;
        int width = COLUMNS.rightWidth;
        int level = mailbox.getFestivalLevel();
        if (mc != null && mc.theWorld != null) {
            level = YuleFestival.findMoodLevelAt(mc.theWorld, tileX + 0.5D, tileY + 0.5D, tileZ + 0.5D);
        }
        int displayLevel = Math.max(1, level);

        YuleUiSection section = drawSection(
            tr("gui.thaumicyule.mailbox.festival"),
            COLUMNS.rightX,
            35,
            width,
            true,
            mouseX,
            mouseY);
        if (section.isHelpHovered(mouseX, mouseY)) {
            List<String> helpLines = new ArrayList<String>();
            addTooltipWrapped(helpLines, tr("gui.thaumicyule.mailbox.rollhint"));
            pendingTooltip = helpLines;
        }

        fontRendererObj.drawString(trf("gui.thaumicyule.mailbox.levelvalue", level), x, guiTop + 48, COLOR_TEXT);

        YuleMailboxRarity nextLocked = null;
        for (YuleMailboxRarity rarity : YuleMailboxRarity.values()) {
            if (!rarity.isUnlocked(level)) {
                nextLocked = rarity;
                break;
            }
        }
        int nextThreshold = nextLocked == null ? -1 : nextLocked.getUnlockLevel();
        float progress = nextThreshold <= 0 ? 1.0F
            : Math.max(0.0F, Math.min(1.0F, (float) Math.max(0, level) / Math.max(1, nextThreshold)));
        drawBar(x, guiTop + 61, width, 6, progress, YuleUiTheme.BAR_FILL);
        String goalText = nextLocked == null ? tr("gui.thaumicyule.mailbox.maxrarity")
            : trf("gui.thaumicyule.mailbox.nextrarity", tr(nextLocked.getNameKey()), nextLocked.getUnlockLevel());
        fontRendererObj.drawString(fontRendererObj.trimStringToWidth(goalText, width), x, guiTop + 71, COLOR_MUTED);

        YuleMailboxRarity[] rarities = YuleMailboxRarity.values();
        for (int i = 0; i < rarities.length; i++) {
            int rowY = guiTop + 86 + i * 16;
            YuleMailboxRarity rarity = rarities[i];
            boolean unlocked = rarity.isUnlocked(level);
            boolean hovered = YuleUiTooltip.isOver(mouseX, mouseY, x - 3, rowY - 2, width + 6, 14);
            YuleUiPanel.drawRow(x - 3, rowY - 2, width + 6, 14, false, hovered);
            YuleUiItem.drawColorSwatch(x, rowY + 1, 7, rarity.getColor());
            int nameColor = !unlocked ? COLOR_MUTED : (hovered ? COLOR_GOLD_LIGHT : COLOR_TEXT);
            fontRendererObj.drawString(tr(rarity.getNameKey()), x + 13, rowY + 1, nameColor);
            String right = unlocked
                ? String.valueOf(YuleLoot.getChance(YuleLoot.Source.MAILBOX, displayLevel, rarity)) + "%"
                : trf("gui.thaumicyule.mailbox.lockedlevel", rarity.getUnlockLevel());
            int rightColor = !unlocked ? COLOR_MUTED : (hovered ? COLOR_GOLD_LIGHT : COLOR_TEXT);
            fontRendererObj.drawString(right, x + width - fontRendererObj.getStringWidth(right), rowY + 1, rightColor);
            if (hovered) {
                pendingTooltip = buildRarityTooltip(rarity, level, displayLevel);
            }
        }
    }

    private List<String> buildRarityTooltip(YuleMailboxRarity rarity, int level, int displayLevel) {
        List<String> lines = new ArrayList<String>();
        lines.add(
            rarity.getRarity()
                .getColor() + tr(rarity.getNameKey()));
        lines.add(
            "\u00A77" + trf(
                "gui.thaumicyule.loot.mailboxchance",
                YuleLoot.getChance(YuleLoot.Source.MAILBOX, displayLevel, rarity)));
        lines.add(
            "\u00A77" + trf(
                "gui.thaumicyule.loot.giftchance",
                YuleLoot.getChance(YuleLoot.Source.GIFT, displayLevel, rarity)));
        if (rarity.isUnlocked(level)) {
            lines.add("\u00A7a" + trf("gui.thaumicyule.loot.unlocked", rarity.getUnlockLevel()));
        } else {
            lines.add("\u00A7c" + trf("gui.thaumicyule.loot.locked", rarity.getUnlockLevel()));
        }
        addTooltipWrapped(lines, "\u00A77" + tr("gui.thaumicyule.loot.details"));
        return lines;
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
