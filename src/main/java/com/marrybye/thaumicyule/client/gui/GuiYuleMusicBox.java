package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.tileentity.TileEntity;

import com.marrybye.thaumicyule.client.ui.YuleUiButton;
import com.marrybye.thaumicyule.client.ui.YuleUiItem;
import com.marrybye.thaumicyule.client.ui.YuleUiPanel;
import com.marrybye.thaumicyule.client.ui.YuleUiTheme;
import com.marrybye.thaumicyule.client.ui.YuleUiTooltip;
import com.marrybye.thaumicyule.common.game.YuleSounds;
import com.marrybye.thaumicyule.common.network.YuleActions;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleDecor;

/** Music box screen: choose one of the holiday melodies and press Play or Stop. */
public class GuiYuleMusicBox extends GuiYuleBase {

    private static final int PLAY_BUTTON = 1;
    private static final int LIST_X = 20;
    private static final int LIST_Y = 33;
    private static final int ROW_WIDTH = 260;
    private static final int ROW_HEIGHT = 15;
    private static final int ROW_STEP = 16;
    private static final int HINT_Y = 228;
    private static final int BUTTON_Y = 261;
    private static final int BUTTON_HEIGHT = 20;
    private int selectedSong;

    public GuiYuleMusicBox(int x, int y, int z) {
        super(x, y, z);
        this.ySize = 300;
    }

    @Override
    protected String getTitleKey() {
        return "gui.thaumicyule.musicbox.title";
    }

    private TileEntityYuleDecor getMusicBox() {
        if (mc == null || mc.theWorld == null) {
            return null;
        }
        TileEntity tile = mc.theWorld.getTileEntity(tileX, tileY, tileZ);
        return tile instanceof TileEntityYuleDecor ? (TileEntityYuleDecor) tile : null;
    }

    @Override
    public void initGui() {
        super.initGui();
        TileEntityYuleDecor box = getMusicBox();
        if (box != null) {
            selectedSong = box.getMusicSong();
        }
    }

    @Override
    protected void buildButtons() {
        addButton(PLAY_BUTTON, LIST_X, BUTTON_Y, ROW_WIDTH, BUTTON_HEIGHT, "gui.thaumicyule.musicbox.play");
    }

    @Override
    protected void drawContent(int mouseX, int mouseY, float partialTicks) {
        TileEntityYuleDecor box = getMusicBox();
        if (box == null) {
            return;
        }
        boolean playing = box.isMusicPlaying();
        if (playing) {
            selectedSong = box.getMusicSong();
        }
        selectedSong = Math.max(0, Math.min(YuleSounds.musicBoxSongCount() - 1, selectedSong));

        int count = YuleSounds.musicBoxSongCount();
        for (int i = 0; i < count; i++) {
            int rowX = guiLeft + LIST_X;
            int rowY = guiTop + LIST_Y + i * ROW_STEP;
            boolean selected = i == selectedSong;
            boolean hovered = !playing && YuleUiTooltip.isOver(mouseX, mouseY, rowX, rowY, ROW_WIDTH, ROW_HEIGHT);
            YuleUiPanel.drawRow(rowX, rowY, ROW_WIDTH, ROW_HEIGHT, selected, hovered);
            YuleUiItem.drawColorSwatch(rowX + 7, rowY + 5, 6, selected ? YuleUiTheme.GOLD_LIGHT : YuleUiTheme.GOLD);
            int nameColor = selected ? YuleUiTheme.GOLD_LIGHT : (hovered ? YuleUiTheme.TEXT_HOVER : YuleUiTheme.TEXT);
            fontRendererObj.drawString(tr(YuleSounds.MUSIC_BOX_SONG_KEYS[i]), rowX + 19, rowY + 4, nameColor);
            String duration = formatDuration(YuleSounds.musicBoxDurationTicks(i));
            fontRendererObj.drawString(
                duration,
                rowX + ROW_WIDTH - 8 - fontRendererObj.getStringWidth(duration),
                rowY + 4,
                selected ? YuleUiTheme.GOLD_LIGHT : YuleUiTheme.MUTED);
        }

        String hintKey = playing ? "gui.thaumicyule.musicbox.stop_hint" : "gui.thaumicyule.musicbox.hint";
        drawWrapped(tr(hintKey), guiLeft + LIST_X, guiTop + HINT_Y, ROW_WIDTH, YuleUiTheme.MUTED);

        YuleUiButton button = getButton(PLAY_BUTTON);
        if (button != null) {
            button.setEnabled(true);
            button.setLiteralText(tr(playing ? "gui.thaumicyule.musicbox.stop" : "gui.thaumicyule.musicbox.play"));
            List<String> lines = new ArrayList<String>();
            lines.add("\u00A7e" + tr(playing ? "gui.thaumicyule.musicbox.stop" : "gui.thaumicyule.musicbox.play"));
            addTooltipWrapped(
                lines,
                tr(playing ? "gui.thaumicyule.musicbox.stop.tooltip" : "gui.thaumicyule.musicbox.play.tooltip"));
            button.setTooltipLines(lines);
        }
    }

    private String formatDuration(int ticks) {
        int totalSeconds = Math.max(0, ticks / 20);
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    @Override
    protected boolean onCustomClick(int mouseX, int mouseY) {
        TileEntityYuleDecor box = getMusicBox();
        if (box == null || box.isMusicPlaying()) {
            return false;
        }
        int count = YuleSounds.musicBoxSongCount();
        for (int i = 0; i < count; i++) {
            int rowY = guiTop + LIST_Y + i * ROW_STEP;
            if (YuleUiTooltip.isOver(mouseX, mouseY, guiLeft + LIST_X, rowY, ROW_WIDTH, ROW_HEIGHT)) {
                selectedSong = i;
                playClick();
                sendAction(YuleActions.MUSIC_BOX_SELECT, i);
                return true;
            }
        }
        return false;
    }

    @Override
    protected void onButton(int id) {
        if (id != PLAY_BUTTON) {
            return;
        }
        TileEntityYuleDecor box = getMusicBox();
        if (box == null) {
            return;
        }
        if (box.isMusicPlaying()) {
            sendAction(YuleActions.MUSIC_BOX_STOP, 0);
        } else {
            sendAction(YuleActions.MUSIC_BOX_PLAY, selectedSong);
        }
    }
}
