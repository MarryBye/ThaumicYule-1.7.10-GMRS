package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import com.marrybye.retromcrenewed.common.ui.widget.UiButton;
import com.marrybye.retromcrenewed.common.ui.widget.UiListItem;
import com.marrybye.retromcrenewed.common.ui.widget.UiMetricRow;
import com.marrybye.retromcrenewed.common.ui.widget.UiText;
import com.marrybye.retromcrenewed.common.ui.widget.UiTheme;
import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YuleLoot;
import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;
import com.marrybye.thaumicyule.common.network.YuleActions;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;

/**
 * Frost's Mailbox screen: delivery timer, pending gift and local rarity table, built from RetroMC Renewed components.
 */
public class GuiYuleMailbox extends GuiYuleBase {

    private static final int LEFT_X = 12;
    private static final int LEFT_W = 110;
    private static final int RIGHT_X = 134;
    private static final int RIGHT_W = 154;

    private boolean claimRequested;
    private UiButton claimButton;
    private UiListItem previewRow;
    private UiText waitingTitle;
    private UiText rarityNameText;
    private UiText giftNameText;
    private UiText nextTitle;
    private UiText timeText;
    private UiText intervalText;
    private UiText realtimeText;
    private UiText levelText;
    private UiMetricRow moodProgress;
    private UiText goalText;
    private final UiListItem[] rarityRows = new UiListItem[5];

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

    private int getMoodLevel(TileEntityYuleMailbox mailbox) {
        int level = mailbox.getFestivalLevel();
        if (mc != null && mc.theWorld != null) {
            level = YuleFestival.findMoodLevelAt(mc.theWorld, tileX + 0.5D, tileY + 0.5D, tileZ + 0.5D);
        }
        return level;
    }

    @Override
    protected void buildUi() {
        previewRow = add(new UiListItem(""));
        previewRow.x = LEFT_X + (LEFT_W - 16) / 2 - 6;
        previewRow.y = UI_CONTENT_Y;
        previewRow.width = 28;
        previewRow.height = 40;
        previewRow.enabled = false;

        waitingTitle = add(
            new UiText("").setCentered(true)
                .setShadow(true)
                .setColor(UiTheme.TEXT_SELECTED));
        waitingTitle.x = LEFT_X;
        waitingTitle.y = 78;
        waitingTitle.width = LEFT_W;
        waitingTitle.height = 10;

        rarityNameText = add(
            new UiText("").setCentered(true)
                .setShadow(true));
        rarityNameText.x = LEFT_X;
        rarityNameText.y = 91;
        rarityNameText.width = LEFT_W;
        rarityNameText.height = 10;

        giftNameText = add(new UiText("").setShadow(true));
        giftNameText.x = LEFT_X;
        giftNameText.y = 104;
        giftNameText.width = LEFT_W;
        giftNameText.setWrapWidth(LEFT_W);

        nextTitle = add(
            new UiText("").setCentered(true)
                .setShadow(true)
                .setColor(UiTheme.TEXT));
        nextTitle.x = LEFT_X;
        nextTitle.y = 78;
        nextTitle.width = LEFT_W;
        nextTitle.height = 10;

        timeText = add(
            new UiText("").setCentered(true)
                .setShadow(true)
                .setColor(UiTheme.TEXT_SELECTED));
        timeText.x = LEFT_X;
        timeText.y = 93;
        timeText.width = LEFT_W;
        timeText.height = 10;

        intervalText = add(
            new UiText("").setCentered(true)
                .setShadow(true)
                .setColor(UiTheme.TEXT_MUTED));
        intervalText.x = LEFT_X;
        intervalText.y = 136;
        intervalText.width = LEFT_W;
        intervalText.height = 10;

        realtimeText = add(
            new UiText("").setShadow(true)
                .setColor(UiTheme.TEXT_MUTED));
        realtimeText.x = LEFT_X;
        realtimeText.y = 150;
        realtimeText.width = LEFT_W;
        realtimeText.setWrapWidth(LEFT_W);
        realtimeText.setText(tr("gui.thaumicyule.mailbox.realtime"));
        realtimeText.height = realtimeText.wrappedHeight();

        addSectionHeader(
            tr("gui.thaumicyule.mailbox.festival"),
            RIGHT_X,
            UI_CONTENT_Y,
            RIGHT_W,
            this::buildRollHelpTooltip);

        levelText = add(
            new UiText("").setShadow(true)
                .setColor(UiTheme.TEXT));
        levelText.x = RIGHT_X;
        levelText.y = 45;
        levelText.width = RIGHT_W;
        levelText.height = 10;
        levelText.setTrimWidth(RIGHT_W);

        moodProgress = add(
            new UiMetricRow("").setShowBar(true)
                .setHighIsBad(false));
        moodProgress.x = RIGHT_X;
        moodProgress.y = 56;
        moodProgress.width = RIGHT_W;
        moodProgress.height = 14;

        goalText = add(
            new UiText("").setShadow(true)
                .setColor(UiTheme.TEXT_MUTED));
        goalText.x = RIGHT_X;
        goalText.y = 72;
        goalText.width = RIGHT_W;
        goalText.height = 10;
        goalText.setTrimWidth(RIGHT_W);

        YuleMailboxRarity[] rarities = YuleMailboxRarity.values();
        for (int i = 0; i < rarities.length; i++) {
            final YuleMailboxRarity rarity = rarities[i];
            UiListItem row = add(new UiListItem(""));
            row.x = RIGHT_X - 6;
            row.y = 86 + i * 16;
            row.width = RIGHT_W + 12;
            row.height = 14;
            rarityRows[i] = row;
            bindTooltip(row, () -> buildRarityTooltip(rarity));
        }

        claimButton = add(new UiButton(tr("gui.thaumicyule.mailbox.claim")));
        claimButton.x = RIGHT_X;
        claimButton.y = 180;
        claimButton.width = RIGHT_W;
        claimButton.height = 20;
        claimButton.setOnPress(() -> {
            if (!claimRequested) {
                claimRequested = true;
                sendAction(YuleActions.CLAIM_MAILBOX, 0);
            }
        });
        bindTooltip(claimButton, this::buildClaimTooltip);
    }

    @Override
    protected void updateUi(int mouseX, int mouseY) {
        TileEntityYuleMailbox mailbox = getMailbox();
        if (mailbox == null) {
            return;
        }
        boolean pending = mailbox.hasPendingGift();
        if (!pending) {
            claimRequested = false;
        }
        claimButton.enabled = pending && !claimRequested;
        claimButton.setLabel(tr("gui.thaumicyule.mailbox.claim"));

        ItemStack iconStack = pending ? mailbox.getPendingGift()
            .copy() : new ItemStack(ModBlocks.yuleDecor, 1, 8);
        previewRow.setIcon(YuleGuiUtil.iconFor(iconStack));
        previewRow.setLabel("");

        waitingTitle.setText(tr("gui.thaumicyule.mailbox.waiting"));
        waitingTitle.visible = pending;
        rarityNameText.visible = pending;
        giftNameText.visible = pending;
        nextTitle.setText(tr("gui.thaumicyule.mailbox.next"));
        nextTitle.visible = !pending;
        timeText.visible = !pending;
        if (pending) {
            YuleMailboxRarity rarity = mailbox.getPendingRarity();
            giftNameText.setText(YuleLoot.displayNameWithCount(mailbox.getPendingGift()));
            giftNameText.height = giftNameText.wrappedHeight();
            rarityNameText.setText(tr(rarity.getNameKey()));
            rarityNameText.setColor(YuleGuiUtil.color(rarity.getColor()));
        } else {
            long remaining = Math.max(0L, mailbox.getNextGiftAt() - System.currentTimeMillis());
            timeText.setText(YuleGuiUtil.formatDuration(remaining));
        }
        intervalText.setText(trf("gui.thaumicyule.mailbox.interval", Config.mailboxIntervalMinutes));

        int level = getMoodLevel(mailbox);
        int displayLevel = Math.max(1, level);
        levelText.setText(trf("gui.thaumicyule.mailbox.levelvalue", level));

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
        moodProgress.setFraction(progress);
        moodProgress.setLabel("");
        moodProgress.setValue("");
        goalText.setText(
            nextLocked == null ? tr("gui.thaumicyule.mailbox.maxrarity")
                : trf("gui.thaumicyule.mailbox.nextrarity", tr(nextLocked.getNameKey()), nextLocked.getUnlockLevel()));

        YuleMailboxRarity[] rarities = YuleMailboxRarity.values();
        for (int i = 0; i < rarities.length; i++) {
            YuleMailboxRarity rarity = rarities[i];
            boolean unlocked = rarity.isUnlocked(level);
            UiListItem row = rarityRows[i];
            row.setLabel(
                (unlocked ? rarity.getRarity()
                    .getColor() : "\u00A77") + tr(rarity.getNameKey()));
            row.setDescription(
                unlocked ? YuleLoot.getChance(YuleLoot.Source.MAILBOX, displayLevel, rarity) + "%"
                    : trf("gui.thaumicyule.mailbox.lockedlevel", rarity.getUnlockLevel()));
        }
    }

    private List<String> buildClaimTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.mailbox.claim"));
        TileEntityYuleMailbox mailbox = getMailbox();
        boolean pending = mailbox != null && mailbox.hasPendingGift();
        if (pending && !claimRequested) {
            YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.mailbox.claim.ready"), 220);
        } else if (pending) {
            YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.mailbox.claim.opening"), 220);
        } else if (mailbox != null) {
            long remaining = Math.max(0L, mailbox.getNextGiftAt() - System.currentTimeMillis());
            YuleGuiUtil.addWrapped(
                lines,
                fontRendererObj,
                trf("gui.thaumicyule.mailbox.claim.wait", YuleGuiUtil.formatDuration(remaining)),
                220);
        }
        return lines;
    }

    private List<String> buildRarityTooltip(YuleMailboxRarity rarity) {
        List<String> lines = new ArrayList<String>();
        TileEntityYuleMailbox mailbox = getMailbox();
        int level = mailbox == null ? 1 : getMoodLevel(mailbox);
        int displayLevel = Math.max(1, level);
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
        YuleGuiUtil.addWrapped(lines, fontRendererObj, "\u00A77" + tr("gui.thaumicyule.loot.details"), 220);
        return lines;
    }

    private List<String> buildRollHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.mailbox.festival"));
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.mailbox.rollhint"), 220);
        return lines;
    }
}
