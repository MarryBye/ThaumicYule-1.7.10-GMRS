package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Mouse;

import com.marrybye.retromcrenewed.common.ui.widget.UiBackground;
import com.marrybye.retromcrenewed.common.ui.widget.UiComponent;
import com.marrybye.retromcrenewed.common.ui.widget.UiPanel;
import com.marrybye.retromcrenewed.common.ui.widget.UiText;
import com.marrybye.retromcrenewed.common.ui.widget.UiTheme;
import com.marrybye.retromcrenewed.common.ui.widget.UiTooltip;
import com.marrybye.thaumicyule.common.network.ThaumicYuleNetwork;
import com.marrybye.thaumicyule.common.network.YuleActionMessage;

/**
 * Shared base for Thaumic Yule screens built from RetroMC Renewed components. The base owns the RetroMC Renewed
 * background, panel, title
 * and tooltip dispatch; concrete screens only add RetroMC Renewed widgets and update their data.
 */
public abstract class GuiYuleBase extends GuiScreen {

    /** Shared outer padding for every Thaumic Yule screen. */
    protected static final int UI_PADDING = 12;
    protected static final int UI_TITLE_Y = 10;
    protected static final int UI_CONTENT_Y = 32;

    protected final int tileX;
    protected final int tileY;
    protected final int tileZ;
    protected int xSize = 300;
    protected int ySize = 236;
    protected int guiLeft;
    protected int guiTop;

    protected final List<UiComponent> widgets = new ArrayList<UiComponent>();
    private final Map<UiComponent, Supplier<List<String>>> tooltipBindings = new LinkedHashMap<UiComponent, Supplier<List<String>>>();

    private final UiBackground background = new UiBackground();
    private final UiPanel panel = new UiPanel().setPadding(0)
        .setClip(false);
    private final UiText title = new UiText("").setShadow(true)
        .setColor(UiTheme.TEXT_SELECTED);
    private final UiText closeHint = new UiText("").setShadow(true)
        .setColor(UiTheme.TEXT_MUTED);
    private List<String> pendingTooltip;

    protected GuiYuleBase() {
        this(0, 0, 0);
    }

    protected GuiYuleBase(int x, int y, int z) {
        this.tileX = x;
        this.tileY = y;
        this.tileZ = z;
    }

    protected abstract String getTitleKey();

    protected void buildUi() {}

    protected void updateUi(int mouseX, int mouseY) {}

    protected boolean onUnhandledClick(int mouseX, int mouseY, int button) {
        return false;
    }

    protected <T extends UiComponent> T add(T widget) {
        widgets.add(widget);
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

    /** Adds a section heading with a RetroMC Renewed text help marker bound to the supplied tooltip lines. */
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

    protected void sendAction(int action, int value) {
        ThaumicYuleNetwork.INSTANCE.sendToServer(new YuleActionMessage(tileX, tileY, tileZ, action, value));
    }

    protected void sendAction(int action, int value, String text) {
        ThaumicYuleNetwork.INSTANCE.sendToServer(new YuleActionMessage(tileX, tileY, tileZ, action, value, text));
    }

    @Override
    public void initGui() {
        guiLeft = (width - xSize) / 2;
        guiTop = (height - ySize) / 2;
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
        closeHint.setText(tr("gui.thaumicyule.common.closehint"));
        closeHint.x = UI_PADDING;
        closeHint.y = ySize - UI_PADDING - 8;
        closeHint.width = xSize - UI_PADDING * 2;
        closeHint.height = 10;
        widgets.clear();
        tooltipBindings.clear();
        buildUi();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    /** Keep the world visible behind the window; the dirt texture is drawn only inside the RetroMC Renewed panel. */
    @Override
    public void drawDefaultBackground() {}

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int relMouseX = mouseX - guiLeft;
        int relMouseY = mouseY - guiTop;
        pendingTooltip = null;
        updateUi(relMouseX, relMouseY);
        background.render(mouseX, mouseY);
        panel.render(mouseX, mouseY);
        org.lwjgl.opengl.GL11.glPushMatrix();
        org.lwjgl.opengl.GL11.glTranslatef(guiLeft, guiTop, 0.0F);
        title.render(relMouseX, relMouseY);
        for (UiComponent widget : widgets) {
            if (widget.visible) {
                widget.render(relMouseX, relMouseY);
            }
        }
        closeHint.render(relMouseX, relMouseY);
        for (Map.Entry<UiComponent, Supplier<List<String>>> entry : tooltipBindings.entrySet()) {
            UiComponent component = entry.getKey();
            if (component.visible && component.contains(relMouseX, relMouseY)) {
                pendingTooltip = entry.getValue()
                    .get();
            }
        }
        org.lwjgl.opengl.GL11.glPopMatrix();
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
        if (onUnhandledClick(relMouseX, relMouseY, mouseButton)) {
            return;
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

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == 1 || keyCode == mc.gameSettings.keyBindInventory.getKeyCode()) {
            mc.thePlayer.closeScreen();
            return;
        }
        for (UiComponent widget : widgets) {
            widget.keyTyped(typedChar, keyCode);
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        if (mc != null && mc.thePlayer != null) {
            mc.thePlayer.inventoryContainer.windowId = 0;
            if (mc.thePlayer.openContainer == mc.thePlayer.inventoryContainer) {
                mc.thePlayer.openContainer.windowId = 0;
            }
        }
    }
}
