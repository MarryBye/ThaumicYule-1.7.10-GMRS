package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.tileentity.TileEntity;

import com.marrybye.retromcrenewed.common.ui.widget.UiButton;
import com.marrybye.retromcrenewed.common.ui.widget.UiListItem;
import com.marrybye.retromcrenewed.common.ui.widget.UiText;
import com.marrybye.retromcrenewed.common.ui.widget.UiTheme;
import com.marrybye.thaumicyule.common.game.YuleSounds;
import com.marrybye.thaumicyule.common.network.YuleActions;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleDecor;

/**
 * Music box screen: choose one of the holiday melodies and press Play or Stop, built from RetroMC Renewed components.
 */
public class GuiYuleMusicBox extends GuiYuleBase {

    private static final int LIST_X = UI_PADDING;
    private static final int LIST_Y = UI_CONTENT_Y;
    private static final int ROW_WIDTH = 276;
    private static final int ROW_HEIGHT = 15;
    private static final int ROW_STEP = 16;
    private static final int HINT_Y = 230;
    private static final int BUTTON_Y = 254;
    private static final int BUTTON_HEIGHT = 20;

    private int selectedSong;
    private UiListItem[] songRows;
    private UiText hintText;
    private UiButton playButton;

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
    protected void buildUi() {
        TileEntityYuleDecor box = getMusicBox();
        if (box != null) {
            selectedSong = box.getMusicSong();
        }
        int count = YuleSounds.musicBoxSongCount();
        songRows = new UiListItem[count];
        for (int i = 0; i < count; i++) {
            final int index = i;
            UiListItem row = add(new UiListItem(tr(YuleSounds.MUSIC_BOX_SONG_KEYS[i])));
            row.x = LIST_X;
            row.y = LIST_Y + i * ROW_STEP;
            row.width = ROW_WIDTH;
            row.height = ROW_HEIGHT;
            row.setOnPress(() -> {
                TileEntityYuleDecor current = getMusicBox();
                if (current != null && !current.isMusicPlaying()) {
                    selectedSong = index;
                    sendAction(YuleActions.MUSIC_BOX_SELECT, index);
                }
            });
            songRows[i] = row;
        }

        hintText = add(
            new UiText("").setShadow(true)
                .setColor(UiTheme.TEXT_MUTED));
        hintText.x = LIST_X;
        hintText.y = HINT_Y;
        hintText.width = ROW_WIDTH;
        hintText.setWrapWidth(ROW_WIDTH);

        playButton = add(new UiButton(tr("gui.thaumicyule.musicbox.play")));
        playButton.x = LIST_X;
        playButton.y = BUTTON_Y;
        playButton.width = ROW_WIDTH;
        playButton.height = BUTTON_HEIGHT;
        playButton.setOnPress(() -> {
            TileEntityYuleDecor boxNow = getMusicBox();
            if (boxNow == null) {
                return;
            }
            if (boxNow.isMusicPlaying()) {
                sendAction(YuleActions.MUSIC_BOX_STOP, 0);
            } else {
                sendAction(YuleActions.MUSIC_BOX_PLAY, selectedSong);
            }
        });
        bindTooltip(playButton, this::buildPlayTooltip);
    }

    @Override
    protected void updateUi(int mouseX, int mouseY) {
        TileEntityYuleDecor box = getMusicBox();
        if (box == null) {
            return;
        }
        boolean playing = box.isMusicPlaying();
        if (playing) {
            selectedSong = box.getMusicSong();
        }
        int count = YuleSounds.musicBoxSongCount();
        selectedSong = Math.max(0, Math.min(count - 1, selectedSong));
        for (int i = 0; i < count; i++) {
            UiListItem row = songRows[i];
            row.setLabel(tr(YuleSounds.MUSIC_BOX_SONG_KEYS[i]));
            row.setDescription(formatDuration(YuleSounds.musicBoxDurationTicks(i)));
            row.setSelected(i == selectedSong);
            row.enabled = !playing;
        }
        hintText.setText(tr(playing ? "gui.thaumicyule.musicbox.stop_hint" : "gui.thaumicyule.musicbox.hint"));
        hintText.height = hintText.wrappedHeight();
        playButton.setLabel(tr(playing ? "gui.thaumicyule.musicbox.stop" : "gui.thaumicyule.musicbox.play"));
    }

    private List<String> buildPlayTooltip() {
        List<String> lines = new ArrayList<String>();
        TileEntityYuleDecor box = getMusicBox();
        boolean playing = box != null && box.isMusicPlaying();
        String key = playing ? "gui.thaumicyule.musicbox.stop" : "gui.thaumicyule.musicbox.play";
        lines.add("\u00A7e" + tr(key));
        YuleGuiUtil.addWrapped(
            lines,
            fontRendererObj,
            tr(playing ? "gui.thaumicyule.musicbox.stop.tooltip" : "gui.thaumicyule.musicbox.play.tooltip"),
            220);
        return lines;
    }

    private static String formatDuration(int ticks) {
        int totalSeconds = Math.max(0, ticks / 20);
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
}
