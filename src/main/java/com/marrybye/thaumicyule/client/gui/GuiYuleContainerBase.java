package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Mouse;

import com.marrybye.retromcrenewed.common.ui.widget.UiBackground;
import com.marrybye.retromcrenewed.common.ui.widget.UiComponent;
import com.marrybye.retromcrenewed.common.ui.widget.UiPanel;
import com.marrybye.retromcrenewed.common.ui.widget.UiText;
import com.marrybye.retromcrenewed.common.ui.widget.UiTheme;
import com.marrybye.retromcrenewed.common.ui.widget.UiTooltip;

/**
 * Shared base for container screens built from RetroMC Renewed components. The background panel and slot wells are
 * RetroMC Renewed panels
 * rendered below the vanilla slot layer; all screen content is rendered with RetroMC Renewed widgets at
 * container-relative
 * coordinates on top of the background layer.
 */
public abstract class GuiYuleContainerBase extends GuiContainer {

    /** Shared outer padding for container screens inside the Minecraft window. */
    protected static final int UI_PADDING = 12;
    protected static final int UI_TITLE_Y = 10;
    protected static final int UI_CONTENT_Y = 32;

    protected final List<UiComponent> widgets = new ArrayList<UiComponent>();
    protected final List<UiPanel> backgroundPanels = new ArrayList<UiPanel>();
    private final Map<UiComponent, Supplier<List<String>>> tooltipBindings = new LinkedHashMap<UiComponent, Supplier<List<String>>>();
    private final List<UiPanel> slotWells = new ArrayList<UiPanel>();

    protected final Container container;
    private final UiBackground background = new UiBackground();
    private final UiPanel panel = new UiPanel().setPadding(0)
        .setClip(false);
    private final UiText title = new UiText("").setShadow(true)
        .setColor(UiTheme.TEXT_SELECTED);
    private List<String> pendingTooltip;

    protected GuiYuleContainerBase(Container container) {
        super(container);
        this.container = container;
    }

    protected abstract String getTitleKey();

    protected void buildUi() {}

    protected void updateUi(int mouseX, int mouseY) {}

    protected <T extends UiComponent> T add(T widget) {
        widgets.add(widget);
        return widget;
    }

    protected UiPanel addBackgroundPanel(int relX, int relY, int width, int height) {
        UiPanel widget = new UiPanel().setPadding(0)
            .setClip(false);
        widget.x = guiLeft + relX;
        widget.y = guiTop + relY;
        widget.width = width;
        widget.height = height;
        backgroundPanels.add(widget);
        return widget;
    }

    protected void bindTooltip(UiComponent component, Supplier<List<String>> lines) {
        tooltipBindings.put(component, lines);
    }

    protected UiText addText(String text, int relX, int relY, int width, int color) {
        UiText widget = add(
            new UiText(text).setColor(color)
                .setShadow(true));
        widget.x = relX;
        widget.y = relY;
        widget.width = width;
        widget.height = 10;
        return widget;
    }

    protected UiText addSectionHeader(String text, int relX, int relY, int width, Supplier<List<String>> helpLines) {
        UiText heading = addText(text, relX, relY, width, UiTheme.TEXT_SELECTED);
        heading.setTrimWidth(width);
        if (helpLines != null) {
            UiText help = addText("?", relX + width - 7, relY, 8, UiTheme.TEXT_SELECTED);
            help.width = 8;
            help.height = 8;
            bindTooltip(help, helpLines);
        }
        return heading;
    }

    protected String tr(String key) {
        return StatCollector.translateToLocal(key);
    }

    protected String trf(String key, Object... args) {
        return StatCollector.translateToLocalFormatted(key, args);
    }

    @Override
    public void initGui() {
        super.initGui();
        background.x = guiLeft;
        background.y = guiTop;
        background.width = xSize;
        background.height = ySize;
        panel.x = guiLeft;
        panel.y = guiTop;
        panel.width = xSize;
        panel.height = ySize;
        title.setText(tr(getTitleKey()));
        title.x = UI_PADDING;
        title.y = UI_TITLE_Y;
        title.width = xSize - UI_PADDING * 2;
        title.height = 10;
        title.setTrimWidth(xSize - UI_PADDING * 2);
        widgets.clear();
        tooltipBindings.clear();
        backgroundPanels.clear();
        slotWells.clear();
        buildUi();
        for (Object entry : container.inventorySlots) {
            if (!(entry instanceof Slot)) {
                continue;
            }
            Slot slot = (Slot) entry;
            UiPanel well = new UiPanel().setPadding(0)
                .setClip(false)
                .setFill(UiTheme.FIELD_BG)
                .setBorder(UiTheme.TRACK_BORDER);
            well.x = guiLeft + slot.xDisplayPosition - 1;
            well.y = guiTop + slot.yDisplayPosition - 1;
            well.width = 18;
            well.height = 18;
            slotWells.add(well);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    /** Keep the world visible behind the window; the dirt texture is drawn only inside the RetroMC Renewed panel. */
    @Override
    public void drawDefaultBackground() {}

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        background.render(mouseX, mouseY);
        panel.render(mouseX, mouseY);
        for (UiPanel widget : backgroundPanels) {
            widget.render(mouseX, mouseY);
        }
        for (UiPanel well : slotWells) {
            well.render(mouseX, mouseY);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        int relMouseX = mouseX - guiLeft;
        int relMouseY = mouseY - guiTop;
        pendingTooltip = null;
        updateUi(relMouseX, relMouseY);
        title.render(relMouseX, relMouseY);
        for (UiComponent widget : widgets) {
            if (widget.visible) {
                widget.render(relMouseX, relMouseY);
            }
        }
        for (Map.Entry<UiComponent, Supplier<List<String>>> entry : tooltipBindings.entrySet()) {
            UiComponent component = entry.getKey();
            if (component.visible && component.contains(relMouseX, relMouseY)) {
                pendingTooltip = entry.getValue()
                    .get();
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (pendingTooltip != null && !pendingTooltip.isEmpty()) {
            UiTooltip.draw(pendingTooltip, mouseX, mouseY, 220);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        int relMouseX = mouseX - guiLeft;
        int relMouseY = mouseY - guiTop;
        for (int i = widgets.size() - 1; i >= 0; i--) {
            UiComponent widget = widgets.get(i);
            if (widget.visible && widget.mouseClicked(relMouseX, relMouseY, mouseButton)) {
                return;
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
        int relMouseX = mouseX - guiLeft;
        int relMouseY = mouseY - guiTop;
        for (UiComponent widget : new ArrayList<UiComponent>(widgets)) {
            widget.mouseReleased(relMouseX, relMouseY, button);
        }
        super.mouseMovedOrUp(mouseX, mouseY, button);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        int relMouseX = mouseX - guiLeft;
        int relMouseY = mouseY - guiTop;
        for (UiComponent widget : new ArrayList<UiComponent>(widgets)) {
            widget.mouseDragged(relMouseX, relMouseY, button, timeSinceLastClick);
        }
        super.mouseClickMove(mouseX, mouseY, button, timeSinceLastClick);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) {
            return;
        }
        int mouseX = Mouse.getEventX() * width / mc.displayWidth;
        int mouseY = height - Mouse.getEventY() * height / mc.displayHeight - 1;
        int relMouseX = mouseX - guiLeft;
        int relMouseY = mouseY - guiTop;
        for (UiComponent widget : widgets) {
            if (widget.visible && widget.contains(relMouseX, relMouseY)) {
                widget.mouseScrolled(wheel);
            }
        }
    }

    @Override
    public void updateScreen() {
        for (UiComponent widget : widgets) {
            widget.tick();
        }
        super.updateScreen();
    }
}
