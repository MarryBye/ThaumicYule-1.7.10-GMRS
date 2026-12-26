package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.ui.widget.UiButton;
import com.marrybye.retromcrenewed.common.ui.widget.UiListItem;
import com.marrybye.retromcrenewed.common.ui.widget.UiText;
import com.marrybye.retromcrenewed.common.ui.widget.UiTheme;
import com.marrybye.thaumicyule.common.container.ContainerYuleGiftWrap;
import com.marrybye.thaumicyule.common.game.YulePlayerGift;
import com.marrybye.thaumicyule.common.network.ThaumicYuleNetwork;
import com.marrybye.thaumicyule.common.network.YuleActionMessage;
import com.marrybye.thaumicyule.common.network.YuleActions;

/**
 * Gift Wrapping Table screen: one slot for the item/stack to wrap, a list of required materials on the right, and a
 * Wrap button, built from RetroMC Renewed components.
 */
public class GuiYuleGiftWrap extends GuiYuleContainerBase {

    private static final int LEFT_X = UI_PADDING;
    private static final int LEFT_W = 132;
    private static final int RIGHT_X = LEFT_X + LEFT_W + UI_PADDING;
    private static final int RIGHT_W = 132;
    private static final int SECTION_Y = UI_CONTENT_Y;
    private static final int PANEL_Y = 44;
    private static final int PANEL_H = 44;
    private static final int ROW_Y = 44;
    private static final int ROW_STEP = 18;
    private static final int ROW_H = 17;
    private static final int BUTTON_Y = 102;
    private static final int BUTTON_H = 20;

    private final ContainerYuleGiftWrap container;
    private UiButton wrapButton;
    private UiText statusText;
    private final UiListItem[] resourceRows = new UiListItem[YulePlayerGift.getResourceCount()];
    private UiText materialsHintText;

    public GuiYuleGiftWrap(ContainerYuleGiftWrap container) {
        super(container);
        this.container = container;
        this.xSize = ContainerYuleGiftWrap.GUI_WIDTH;
        this.ySize = ContainerYuleGiftWrap.GUI_HEIGHT;
    }

    @Override
    protected String getTitleKey() {
        return "gui.thaumicyule.giftwrap.title";
    }

    @Override
    protected void buildUi() {
        addBackgroundPanel(LEFT_X, PANEL_Y, LEFT_W, PANEL_H);
        addBackgroundPanel(
            ContainerYuleGiftWrap.INV_INSET_X,
            ContainerYuleGiftWrap.INV_INSET_Y,
            ContainerYuleGiftWrap.INV_INSET_W,
            ContainerYuleGiftWrap.INV_INSET_H);

        addSectionHeader(tr("gui.thaumicyule.giftwrap.item_header"), LEFT_X, SECTION_Y, LEFT_W, this::buildHintTooltip);
        UiText materialsHeading = addText(
            tr("gui.thaumicyule.giftwrap.materials_header"),
            RIGHT_X,
            SECTION_Y,
            RIGHT_W,
            UiTheme.TEXT_SELECTED);
        materialsHeading.setTrimWidth(RIGHT_W);

        statusText = add(new UiText("").setShadow(true));
        statusText.x = LEFT_X;
        statusText.y = 94;
        statusText.width = LEFT_W;
        statusText.setWrapWidth(LEFT_W);
        bindTooltip(statusText, this::buildHintTooltip);

        int resourceCount = YulePlayerGift.getResourceCount();
        for (int i = 0; i < resourceCount; i++) {
            final int index = i;
            ItemStack resource = YulePlayerGift.getResource(i);
            UiListItem row = add(new UiListItem(resource == null ? "" : resource.getDisplayName()));
            row.x = RIGHT_X;
            row.y = ROW_Y + i * ROW_STEP;
            row.width = RIGHT_W;
            row.height = ROW_H;
            row.setIcon(YuleGuiUtil.iconFor(resource));
            resourceRows[i] = row;
            bindTooltip(row, () -> buildResourceTooltip(index));
        }

        wrapButton = add(new UiButton(tr("gui.thaumicyule.giftwrap.button")));
        wrapButton.x = RIGHT_X;
        wrapButton.y = BUTTON_Y;
        wrapButton.width = RIGHT_W;
        wrapButton.height = BUTTON_H;
        wrapButton.setOnPress(
            () -> ThaumicYuleNetwork.INSTANCE.sendToServer(
                new YuleActionMessage(
                    container.getTileX(),
                    container.getTileY(),
                    container.getTileZ(),
                    YuleActions.GIFT_WRAP,
                    0)));
        bindTooltip(wrapButton, this::buildButtonTooltip);

        materialsHintText = add(
            new UiText(tr("gui.thaumicyule.giftwrap.materials_hint")).setShadow(true)
                .setColor(UiTheme.TEXT_MUTED));
        materialsHintText.x = RIGHT_X;
        materialsHintText.y = 127;
        materialsHintText.width = RIGHT_W;
        materialsHintText.setWrapWidth(RIGHT_W);
        materialsHintText.height = materialsHintText.wrappedHeight();
    }

    @Override
    protected void updateUi(int mouseX, int mouseY) {
        ItemStack stack = container.getStationStack();
        String statusKey;
        int statusColor;
        if (stack == null) {
            statusKey = "gui.thaumicyule.giftwrap.status.empty";
            statusColor = UiTheme.TEXT_MUTED;
        } else if (YulePlayerGift.isWrappedGift(stack)) {
            statusKey = "gui.thaumicyule.giftwrap.status.wrapped";
            statusColor = UiTheme.METRIC_OK;
        } else if (YulePlayerGift.canWrap(stack) && YulePlayerGift.hasAllResources(mc.thePlayer)) {
            statusKey = "gui.thaumicyule.giftwrap.status.ready";
            statusColor = UiTheme.METRIC_OK;
        } else {
            statusKey = "gui.thaumicyule.giftwrap.status.missing";
            statusColor = UiTheme.METRIC_WARN;
        }
        statusText.setText(tr(statusKey));
        statusText.setColor(statusColor);
        statusText.height = statusText.wrappedHeight();

        int resourceCount = YulePlayerGift.getResourceCount();
        for (int i = 0; i < resourceCount && i < resourceRows.length; i++) {
            ItemStack resource = YulePlayerGift.getResource(i);
            int cost = YulePlayerGift.getCost(i);
            int have = YulePlayerGift.countForDisplay(mc.thePlayer, i);
            UiListItem row = resourceRows[i];
            row.setLabel(resource == null ? "" : resource.getDisplayName());
            row.setDescription(have + "/" + cost);
            row.setIcon(YuleGuiUtil.iconFor(resource));
        }
        wrapButton.enabled = canWrapClient();
    }

    private boolean canWrapClient() {
        if (mc == null || mc.thePlayer == null) {
            return false;
        }
        ItemStack stack = container.getStationStack();
        return YulePlayerGift.canWrap(stack) && YulePlayerGift.hasAllResources(mc.thePlayer);
    }

    private List<String> buildHintTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.giftwrap.item_header"));
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.giftwrap.hint"), 220);
        return lines;
    }

    private List<String> buildResourceTooltip(int index) {
        List<String> lines = new ArrayList<String>();
        ItemStack resource = YulePlayerGift.getResource(index);
        if (resource == null) {
            return lines;
        }
        int cost = YulePlayerGift.getCost(index);
        int have = mc != null && mc.thePlayer != null ? YulePlayerGift.countForDisplay(mc.thePlayer, index) : 0;
        lines.add("\u00A7e" + resource.getDisplayName());
        lines.add("\u00A77" + trf("gui.thaumicyule.giftwrap.count", have, cost));
        return lines;
    }

    private List<String> buildButtonTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.giftwrap.button"));
        ItemStack stack = container.getStationStack();
        String key;
        if (stack == null) {
            key = "gui.thaumicyule.giftwrap.tooltip.no_item";
        } else if (YulePlayerGift.isWrappedGift(stack)) {
            key = "gui.thaumicyule.giftwrap.tooltip.already_wrapped";
        } else if (!YulePlayerGift.canWrap(stack)) {
            key = "gui.thaumicyule.giftwrap.tooltip.cannot_wrap";
        } else if (!YulePlayerGift.hasAllResources(mc.thePlayer)) {
            key = "gui.thaumicyule.giftwrap.tooltip.missing";
        } else {
            key = "gui.thaumicyule.giftwrap.button.tooltip";
        }
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr(key), 220);
        return lines;
    }
}
