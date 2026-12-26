package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.tileentity.TileEntity;

import com.marrybye.retromcrenewed.common.ui.widget.UiButton;
import com.marrybye.retromcrenewed.common.ui.widget.UiListItem;
import com.marrybye.retromcrenewed.common.ui.widget.UiText;
import com.marrybye.retromcrenewed.common.ui.widget.UiTheme;
import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.game.YuleDishes;
import com.marrybye.thaumicyule.common.network.YuleActions;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;

/**
 * Holiday Table screen: eight dish delivery rows, feast status and Eat button, built from RetroMC Renewed components.
 */
public class GuiYuleTable extends GuiYuleBase {

    private static final int LEFT_X = UI_PADDING;
    private static final int LEFT_W = 142;
    private static final int RIGHT_X = LEFT_X + LEFT_W + UI_PADDING;
    private static final int RIGHT_W = 122;
    private static final int DISH_LIST_Y = UI_CONTENT_Y;
    private static final int DISH_ROW_STEP = 18;
    private static final int DISH_ROW_HEIGHT = 17;
    private static final int EAT_Y = 164;
    private static final int EAT_HEIGHT = 20;

    private final UiListItem[] dishRows = new UiListItem[YuleDishes.COUNT];
    private UiButton eatButton;
    private UiText statusText;
    private UiText effectLine1;
    private UiText effectLine2;
    private UiText effectLine3;
    private UiText durationText;
    private UiText cooldownText;
    private UiText activeStatusText;
    private UiText servingsText;

    public GuiYuleTable(int x, int y, int z) {
        super(x, y, z);
    }

    @Override
    protected String getTitleKey() {
        return "gui.thaumicyule.table.title";
    }

    private TileEntityYuleTable getTable() {
        if (mc == null || mc.theWorld == null) {
            return null;
        }
        TileEntity tile = mc.theWorld.getTileEntity(tileX, tileY, tileZ);
        if (!(tile instanceof TileEntityYuleTable)) {
            return null;
        }
        TileEntityYuleTable clicked = (TileEntityYuleTable) tile;
        TileEntityYuleTable origin = clicked.resolveOriginTile();
        return origin != null ? origin : clicked;
    }

    @Override
    protected void buildUi() {
        for (int i = 0; i < YuleDishes.COUNT; i++) {
            final int index = i;
            UiListItem row = add(
                new UiListItem(tr(YuleDishes.getNameKey(i))).setIcon(YuleGuiUtil.iconFor(YuleDishes.getDishStack(i))));
            row.x = LEFT_X;
            row.y = DISH_LIST_Y + i * DISH_ROW_STEP;
            row.width = LEFT_W;
            row.height = DISH_ROW_HEIGHT;
            row.setOnPress(() -> sendAction(YuleActions.TABLE_DELIVER, index));
            dishRows[i] = row;
            bindTooltip(row, () -> buildDishTooltip(index));
        }

        statusText = add(new UiText("").setShadow(true));
        statusText.x = LEFT_X;
        statusText.y = DISH_LIST_Y + YuleDishes.COUNT * DISH_ROW_STEP + 2;
        statusText.width = LEFT_W;
        statusText.setWrapWidth(LEFT_W);

        addSectionHeader(tr("gui.thaumicyule.table.info"), RIGHT_X, UI_CONTENT_Y, RIGHT_W, this::buildInfoHelpTooltip);

        effectLine1 = addText(tr("potion.regeneration"), RIGHT_X, 48, RIGHT_W, UiTheme.TEXT);
        effectLine2 = addText(tr("potion.resistance"), RIGHT_X, 59, RIGHT_W, UiTheme.TEXT);
        effectLine3 = addText(tr("potion.saturation"), RIGHT_X, 70, RIGHT_W, UiTheme.TEXT);
        effectLine1.setTrimWidth(RIGHT_W);
        effectLine2.setTrimWidth(RIGHT_W);
        effectLine3.setTrimWidth(RIGHT_W);

        durationText = addText("", RIGHT_X, 86, RIGHT_W, UiTheme.TEXT_MUTED);
        cooldownText = addText("", RIGHT_X, 98, RIGHT_W, UiTheme.TEXT_MUTED);
        activeStatusText = addText("", RIGHT_X, 114, RIGHT_W, UiTheme.TEXT);
        servingsText = addText("", RIGHT_X, 126, RIGHT_W, UiTheme.TEXT_MUTED);

        eatButton = add(new UiButton(tr("gui.thaumicyule.table.eat")));
        eatButton.x = RIGHT_X;
        eatButton.y = EAT_Y;
        eatButton.width = RIGHT_W;
        eatButton.height = EAT_HEIGHT;
        eatButton.setOnPress(() -> sendAction(YuleActions.TABLE_EAT, 0));
        bindTooltip(eatButton, this::buildEatTooltip);
    }

    @Override
    protected void updateUi(int mouseX, int mouseY) {
        TileEntityYuleTable table = getTable();
        if (table == null) {
            return;
        }
        boolean complete = table.isStructureComplete();
        boolean active = complete && table.isActiveState();
        eatButton.enabled = active;

        for (int i = 0; i < YuleDishes.COUNT; i++) {
            int delivered = table.getDelivered(i);
            int required = YuleDishes.getRequirement(i);
            boolean deliveredAll = delivered >= required;
            UiListItem row = dishRows[i];
            row.setLabel(tr(YuleDishes.getNameKey(i)));
            row.setDescription(delivered + "/" + required);
            row.setSelected(deliveredAll);
            row.enabled = complete && !deliveredAll;
        }

        if (!complete) {
            statusText.setText(tr("gui.thaumicyule.table.needstructure"));
            statusText.setColor(UiTheme.METRIC_CRIT);
        } else if (table.isActiveState()) {
            statusText.setText(tr("gui.thaumicyule.table.active"));
            statusText.setColor(UiTheme.TEXT_SELECTED);
        } else {
            int portions = 0;
            int needed = 0;
            for (int i = 0; i < YuleDishes.COUNT; i++) {
                portions += Math.min(table.getDelivered(i), YuleDishes.getRequirement(i));
                needed += YuleDishes.getRequirement(i);
            }
            statusText.setText(trf("gui.thaumicyule.table.placed", portions, needed));
            statusText.setColor(UiTheme.TEXT);
        }
        statusText.height = statusText.wrappedHeight();

        int duration = Math.max(10, Config.tableBuffDurationSeconds);
        durationText.setText(trf("gui.thaumicyule.table.duration", formatSeconds(duration)));
        durationText.setTrimWidth(RIGHT_W);
        String cooldown = formatSeconds(Math.max(1, Config.tableEatCooldownSeconds));
        cooldownText.setText(trf("gui.thaumicyule.table.cooldown", cooldown));
        cooldownText.setTrimWidth(RIGHT_W);
        String statusKey = !complete ? "gui.thaumicyule.table.status.incomplete"
            : active ? "gui.thaumicyule.table.status.active" : "gui.thaumicyule.table.status.building";
        activeStatusText.setText(tr(statusKey));
        activeStatusText.setColor(active ? UiTheme.TEXT_SELECTED : UiTheme.TEXT);
        activeStatusText.setTrimWidth(RIGHT_W);
        servingsText.visible = active;
        if (active) {
            servingsText.setText(
                trf("gui.thaumicyule.table.servings", table.getServingsLeft(), TileEntityYuleTable.MAX_SERVINGS));
            servingsText.setTrimWidth(RIGHT_W);
        }
    }

    private List<String> buildDishTooltip(int index) {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr(YuleDishes.getNameKey(index)));
        lines.add("\u00A77" + tr(YuleDishes.getEffectKey(index)));
        return lines;
    }

    private List<String> buildEatTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.table.eat"));
        TileEntityYuleTable table = getTable();
        boolean complete = table != null && table.isStructureComplete();
        boolean active = complete && table.isActiveState();
        String key;
        if (active) {
            key = "gui.thaumicyule.table.eat.ready";
        } else if (!complete) {
            key = "gui.thaumicyule.table.eat.incomplete";
        } else {
            key = "gui.thaumicyule.table.eat.building";
        }
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr(key), 220);
        return lines;
    }

    private List<String> buildInfoHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.table.info"));
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.table.feast.desc"), 220);
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.table.structure.help"), 220);
        return lines;
    }

    private String formatSeconds(int seconds) {
        if (seconds >= 60) {
            int minutes = seconds / 60;
            int rest = seconds % 60;
            return rest == 0 ? trf("gui.thaumicyule.table.duration.minshort", minutes)
                : trf("gui.thaumicyule.table.duration.min", minutes, rest);
        }
        return trf("gui.thaumicyule.table.duration.sec", seconds);
    }
}
