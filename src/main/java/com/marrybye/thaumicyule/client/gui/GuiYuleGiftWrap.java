package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.marrybye.thaumicyule.client.ui.YuleUiButton;
import com.marrybye.thaumicyule.client.ui.YuleUiDraw;
import com.marrybye.thaumicyule.client.ui.YuleUiItem;
import com.marrybye.thaumicyule.client.ui.YuleUiPanel;
import com.marrybye.thaumicyule.client.ui.YuleUiSection;
import com.marrybye.thaumicyule.client.ui.YuleUiTheme;
import com.marrybye.thaumicyule.client.ui.YuleUiTooltip;
import com.marrybye.thaumicyule.common.container.ContainerYuleGiftWrap;
import com.marrybye.thaumicyule.common.game.YulePlayerGift;
import com.marrybye.thaumicyule.common.network.ThaumicYuleNetwork;
import com.marrybye.thaumicyule.common.network.YuleActionMessage;
import com.marrybye.thaumicyule.common.network.YuleActions;

/**
 * Gift Wrapping Table screen: one slot for the item/stack to wrap, a list of required materials on the right, and a
 * Wrap button. After wrapping, the slot holds the wrapped gift item which the player takes out and places in the world.
 */
public class GuiYuleGiftWrap extends GuiContainer {

    private static final int LEFT_X = 18;
    private static final int LEFT_W = 126;
    private static final int RIGHT_X = 152;
    private static final int RIGHT_W = 130;
    private static final int SECTION_Y = 32;
    private static final int ROW_Y = 44;
    private static final int ROW_STEP = 21;
    private static final int ROW_H = 18;
    private static final int BUTTON_Y = 112;
    private static final int BUTTON_H = 22;
    private static final int WRAP_BUTTON = 1;

    private final ContainerYuleGiftWrap container;
    private YuleUiButton wrapButton;
    private List<String> pendingTooltip;

    public GuiYuleGiftWrap(ContainerYuleGiftWrap container) {
        super(container);
        this.container = container;
        this.xSize = ContainerYuleGiftWrap.GUI_WIDTH;
        this.ySize = ContainerYuleGiftWrap.GUI_HEIGHT;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void initGui() {
        super.initGui();
        wrapButton = new YuleUiButton(
            WRAP_BUTTON,
            RIGHT_X,
            BUTTON_Y,
            RIGHT_W,
            BUTTON_H,
            "gui.thaumicyule.giftwrap.button");
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        pendingTooltip = null;
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (pendingTooltip != null && !pendingTooltip.isEmpty()) {
            drawHoveringText(pendingTooltip, mouseX, mouseY, fontRendererObj);
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        YuleUiPanel.drawChrome(guiLeft, guiTop, xSize, ySize);
        YuleUiPanel.drawSnow(guiLeft, guiTop, xSize, ySize);
        YuleUiPanel.drawInset(guiLeft + LEFT_X, guiTop + 46, LEFT_W, 46);
        YuleUiPanel.drawInset(
            guiLeft + ContainerYuleGiftWrap.INV_INSET_X,
            guiTop + ContainerYuleGiftWrap.INV_INSET_Y,
            ContainerYuleGiftWrap.INV_INSET_W,
            ContainerYuleGiftWrap.INV_INSET_H);
        for (Object entry : container.inventorySlots) {
            if (!(entry instanceof Slot)) {
                continue;
            }
            Slot slot = (Slot) entry;
            YuleUiItem.drawSlotWell(guiLeft + slot.xDisplayPosition, guiTop + slot.yDisplayPosition);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        int relMouseX = mouseX - guiLeft;
        int relMouseY = mouseY - guiTop;
        fontRendererObj.drawStringWithShadow(tr("gui.thaumicyule.giftwrap.title"), 10, 9, YuleUiTheme.GOLD_LIGHT);

        drawSection(tr("gui.thaumicyule.giftwrap.item_header"), LEFT_X, SECTION_Y, LEFT_W, relMouseX, relMouseY);
        drawSection(tr("gui.thaumicyule.giftwrap.materials_header"), RIGHT_X, SECTION_Y, RIGHT_W, relMouseX, relMouseY);

        drawLeftColumn(relMouseX, relMouseY);
        drawRightColumn(relMouseX, relMouseY);
    }

    private void drawLeftColumn(int relMouseX, int relMouseY) {
        ItemStack stack = container.getStationStack();
        String statusKey;
        int statusColor;
        if (stack == null) {
            statusKey = "gui.thaumicyule.giftwrap.status.empty";
            statusColor = YuleUiTheme.MUTED;
        } else if (YulePlayerGift.isWrappedGift(stack)) {
            statusKey = "gui.thaumicyule.giftwrap.status.wrapped";
            statusColor = YuleUiTheme.SUCCESS;
        } else if (YulePlayerGift.canWrap(stack) && YulePlayerGift.hasAllResources(mc.thePlayer)) {
            statusKey = "gui.thaumicyule.giftwrap.status.ready";
            statusColor = YuleUiTheme.SUCCESS;
        } else {
            statusKey = "gui.thaumicyule.giftwrap.status.missing";
            statusColor = YuleUiTheme.WARM;
        }
        YuleUiDraw.wrapped(fontRendererObj, tr(statusKey), LEFT_X, 98, LEFT_W, statusColor);
        if (YuleUiTooltip.isOver(relMouseX, relMouseY, LEFT_X, 98, LEFT_W, 28)) {
            List<String> lines = new ArrayList<String>();
            lines.add("\u00A7e" + tr("gui.thaumicyule.giftwrap.item_header"));
            YuleUiTooltip.appendWrapped(lines, fontRendererObj, tr("gui.thaumicyule.giftwrap.hint"), 200);
            pendingTooltip = lines;
        }
    }

    private void drawRightColumn(int relMouseX, int relMouseY) {
        int resourceCount = YulePlayerGift.getResourceCount();
        for (int i = 0; i < resourceCount; i++) {
            ItemStack resource = YulePlayerGift.getResource(i);
            int cost = YulePlayerGift.getCost(i);
            int have = YulePlayerGift.countForDisplay(mc.thePlayer, i);
            int rowX = RIGHT_X;
            int rowY = ROW_Y + i * ROW_STEP;
            boolean hovered = YuleUiTooltip.isOver(relMouseX, relMouseY, rowX, rowY, RIGHT_W, ROW_H);
            boolean enough = have >= cost;
            YuleUiPanel.drawRow(rowX, rowY, RIGHT_W, ROW_H, false, hovered);
            if (resource != null) {
                YuleUiItem.drawItemScaled(fontRendererObj, mc, resource, rowX + 2, rowY + 1, 0.75F);
                String count = have + "/" + cost;
                int countWidth = fontRendererObj.getStringWidth(count);
                String name = fontRendererObj
                    .trimStringToWidth(resource.getDisplayName(), Math.max(20, RIGHT_W - 24 - countWidth - 6));
                fontRendererObj.drawString(name, rowX + 21, rowY + 5, YuleUiTheme.TEXT);
                fontRendererObj.drawString(
                    count,
                    rowX + RIGHT_W - 4 - countWidth,
                    rowY + 5,
                    enough ? YuleUiTheme.SUCCESS : YuleUiTheme.WARM);
                if (hovered) {
                    List<String> lines = new ArrayList<String>();
                    lines.add("\u00A7e" + resource.getDisplayName());
                    lines.add("\u00A77" + tr("gui.thaumicyule.giftwrap.count", have, cost));
                    pendingTooltip = lines;
                }
            }
        }

        ItemStack stack = container.getStationStack();
        boolean canWrap = canWrapClient();
        if (wrapButton != null) {
            wrapButton.setEnabled(canWrap);
            wrapButton.draw(fontRendererObj, relMouseX, relMouseY);
            if (wrapButton.contains(relMouseX, relMouseY)) {
                pendingTooltip = buildButtonTooltip(stack);
            }
        }
        YuleUiDraw.wrapped(
            fontRendererObj,
            tr("gui.thaumicyule.giftwrap.materials_hint"),
            RIGHT_X,
            139,
            RIGHT_W,
            YuleUiTheme.MUTED);
    }

    private boolean canWrapClient() {
        if (mc == null || mc.thePlayer == null) {
            return false;
        }
        ItemStack stack = container.getStationStack();
        return YulePlayerGift.canWrap(stack) && YulePlayerGift.hasAllResources(mc.thePlayer);
    }

    private List<String> buildButtonTooltip(ItemStack stack) {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.giftwrap.button"));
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
        YuleUiTooltip.appendWrapped(lines, fontRendererObj, tr(key), 200);
        return lines;
    }

    private void drawSection(String title, int x, int y, int width, int mouseX, int mouseY) {
        YuleUiSection section = new YuleUiSection(title, x, y, width, false);
        section.draw(fontRendererObj, mouseX, mouseY);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        int relX = mouseX - guiLeft;
        int relY = mouseY - guiTop;
        if (mouseButton == 0 && wrapButton != null && wrapButton.mouseClicked(relX, relY)) {
            if (mc != null && mc.thePlayer != null) {
                mc.thePlayer.playSound("gui.button.press", 1.0F, 1.0F);
            }
            ThaumicYuleNetwork.INSTANCE.sendToServer(
                new YuleActionMessage(
                    container.getTileX(),
                    container.getTileY(),
                    container.getTileZ(),
                    YuleActions.GIFT_WRAP,
                    0));
            return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    private String tr(String key) {
        return StatCollector.translateToLocal(key);
    }

    private String tr(String key, Object... args) {
        return StatCollector.translateToLocalFormatted(key, args);
    }
}
