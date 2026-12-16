package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.client.ui.YuleUiButton;
import com.marrybye.thaumicyule.client.ui.YuleUiDraw;
import com.marrybye.thaumicyule.client.ui.YuleUiIconButton;
import com.marrybye.thaumicyule.client.ui.YuleUiItem;
import com.marrybye.thaumicyule.client.ui.YuleUiPanel;
import com.marrybye.thaumicyule.client.ui.YuleUiSection;
import com.marrybye.thaumicyule.client.ui.YuleUiTheme;
import com.marrybye.thaumicyule.client.ui.YuleUiTooltip;
import com.marrybye.thaumicyule.common.container.ContainerYuleTree;
import com.marrybye.thaumicyule.common.game.YuleHangingCategory;
import com.marrybye.thaumicyule.common.game.YuleTreatType;
import com.marrybye.thaumicyule.common.game.YuleTreats;
import com.marrybye.thaumicyule.common.game.YuleTreeSlots;
import com.marrybye.thaumicyule.common.item.ModItems;
import com.marrybye.thaumicyule.common.network.ThaumicYuleNetwork;
import com.marrybye.thaumicyule.common.network.YuleActionMessage;
import com.marrybye.thaumicyule.common.network.YuleActions;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

import thaumcraft.api.ThaumcraftApiHelper;
import thaumcraft.api.aspects.Aspect;

/**
 * Compact, near-square Thaum-Yolka screen: tree mood, three treat bars, evolve button, essence aspect rows, ten
 * ornament slots (3 bauble, 3 garland, 3 tinsel, 1 topper), cosmetic foliage paint/stand/trunk paint/trunk garland
 * slots and the player inventory. Long explanations live in hover tooltips and question-mark help badges.
 */
public class GuiYuleTree extends GuiContainer {

    private static final int LEFT_X = 8;
    private static final int LEFT_W = 146;
    private static final int RIGHT_X = 162;
    private static final int RIGHT_W = 170;
    private static final int EVOLVE_Y = 136;
    private static final int EVOLVE_H = 18;

    private final ContainerYuleTree container;
    private YuleUiButton evolveButton;
    private List<String> pendingTooltip;

    public GuiYuleTree(ContainerYuleTree container) {
        super(container);
        this.container = container;
        this.xSize = ContainerYuleTree.GUI_WIDTH;
        this.ySize = ContainerYuleTree.GUI_HEIGHT;
    }

    private TileEntityYuleTree getTree() {
        return container != null ? container.getTree() : null;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void initGui() {
        super.initGui();
        evolveButton = new YuleUiButton(1, LEFT_X, EVOLVE_Y, LEFT_W, EVOLVE_H, "gui.thaumicyule.tree.evolve");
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
        YuleUiPanel.drawInset(
            guiLeft + ContainerYuleTree.INV_INSET_X,
            guiTop + ContainerYuleTree.INV_INSET_Y,
            ContainerYuleTree.INV_INSET_W,
            ContainerYuleTree.INV_INSET_H);
        for (Object entry : container.inventorySlots) {
            if (!(entry instanceof Slot)) {
                continue;
            }
            Slot slot = (Slot) entry;
            int sx = guiLeft + slot.xDisplayPosition;
            int sy = guiTop + slot.yDisplayPosition;
            YuleUiItem.drawSlotWell(sx, sy);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        TileEntityYuleTree tree = getTree();
        if (tree == null) {
            return;
        }
        int relMouseX = mouseX - guiLeft;
        int relMouseY = mouseY - guiTop;
        int stage = Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, tree.getStage()));

        fontRendererObj.drawStringWithShadow(
            StatCollector.translateToLocal("gui.thaumicyule.tree.title"),
            10,
            9,
            YuleUiTheme.GOLD_LIGHT);
        String stageName = StatCollector.translateToLocal("gui.thaumicyule.tree.stage." + stage);
        fontRendererObj
            .drawString(stageName, xSize - 10 - fontRendererObj.getStringWidth(stageName), 9, YuleUiTheme.GOLD_LIGHT);

        drawLeftColumn(tree, stage, relMouseX, relMouseY);
        drawRightColumn(tree, stage, relMouseX, relMouseY);
        drawSlotOverlaysAndTooltips(tree, relMouseX, relMouseY);
    }

    private void drawLeftColumn(TileEntityYuleTree tree, int stage, int relMouseX, int relMouseY) {
        int x = LEFT_X;
        fontRendererObj.drawString(
            trf("gui.thaumicyule.tree.stageof", stage, TileEntityYuleTree.MAX_STAGE),
            x,
            34,
            YuleUiTheme.TEXT);
        fontRendererObj.drawString(
            trf("gui.thaumicyule.tree.height", (int) Math.ceil(TileEntityYuleTree.TREE_HEIGHTS[stage])),
            x,
            45,
            YuleUiTheme.MUTED);

        int totalMood = tree.getTreeMoodPoints() + tree.getOrnamentMoodPoints();
        fontRendererObj.drawString(trf("gui.thaumicyule.tree.mood.short", totalMood), x, 57, YuleUiTheme.GOLD_LIGHT);
        addHelp(relMouseX, relMouseY, x + LEFT_W - 11, 56, buildMoodTooltip(tree));

        YuleUiSection treatsSection = drawSection(
            tr("gui.thaumicyule.tree.treats"),
            x,
            73,
            LEFT_W,
            true,
            relMouseX,
            relMouseY);
        if (treatsSection.isHelpHovered(relMouseX, relMouseY)) {
            pendingTooltip = buildTreatsHelpTooltip(tree, stage);
        }

        YuleTreatType[] types = YuleTreatType.values();
        for (int i = 0; i < types.length; i++) {
            YuleTreatType type = types[i];
            int rowY = 87 + i * 14;
            int current = tree.getTreatProgress(type);
            int requirement = tree.getTreatRequirement(type);
            boolean hovered = YuleUiTooltip.isOver(relMouseX, relMouseY, x, rowY, LEFT_W, 13);
            YuleUiPanel.drawRow(x, rowY, LEFT_W, 13, requirement > 0 && current >= requirement, hovered);
            ItemStack representative = new ItemStack(ModItems.yuleTreat, 1, YuleTreats.getMeta(type, 0));
            YuleUiItem.drawItemScaled(fontRendererObj, mc, representative, x + 2, rowY + 1, 0.72F);
            int barWidth = 84;
            float progress = requirement <= 0 ? 0.0F : (float) current / (float) requirement;
            YuleUiDraw.bar(x + 18, rowY + 3, barWidth, 6, progress, YuleUiTheme.TREAT_BAR_COLORS[i]);
            String count = current + "/" + requirement;
            fontRendererObj.drawString(
                count,
                x + LEFT_W - 4 - fontRendererObj.getStringWidth(count),
                rowY + 2,
                current >= requirement && requirement > 0 ? YuleUiTheme.SUCCESS : YuleUiTheme.TEXT);
            if (hovered) {
                pendingTooltip = buildTreatRowTooltip(type, current, requirement);
            }
        }

        boolean maxLevel = stage >= TileEntityYuleTree.MAX_STAGE;
        boolean evolving = tree.isEvolving();
        boolean ready = tree.canEvolveNow();
        if (evolveButton != null) {
            evolveButton.setEnabled(ready);
            evolveButton.setLiteralText(
                tr(
                    maxLevel ? "gui.thaumicyule.tree.evolve.max"
                        : evolving ? "gui.thaumicyule.tree.evolve.evolving" : "gui.thaumicyule.tree.evolve"));
            evolveButton.draw(fontRendererObj, relMouseX, relMouseY);
        }
        if (YuleUiTooltip.isOver(relMouseX, relMouseY, LEFT_X, EVOLVE_Y, LEFT_W, EVOLVE_H)) {
            pendingTooltip = buildEvolveTooltip(tree, stage, maxLevel, evolving, ready);
        }

        String jarLine = trf("gui.thaumicyule.tree.jars.line", tree.getJarsFound(), tree.getVoidJarsFound());
        int jarColor = tree.getJarsFound() > 0 ? YuleUiTheme.JAR_READY : YuleUiTheme.MUTED;
        fontRendererObj.drawString(jarLine, x, 162, jarColor);
        if (YuleUiTooltip.isOver(relMouseX, relMouseY, x, 162, LEFT_W, 10)) {
            pendingTooltip = buildJarTooltip(tree);
        }

        YuleUiSection customizationSection = drawSection(
            tr("gui.thaumicyule.tree.customization"),
            x,
            175,
            LEFT_W,
            true,
            relMouseX,
            relMouseY);
        if (customizationSection.isHelpHovered(relMouseX, relMouseY)) {
            pendingTooltip = buildCustomizationHelpTooltip();
        }
        int[] utilitySlots = { YuleTreeSlots.PAINT_SLOT, YuleTreeSlots.STAND_SLOT, YuleTreeSlots.TRUNK_PAINT_SLOT,
            YuleTreeSlots.TRUNK_GARLAND_SLOT, YuleTreeSlots.AURA_SLOT };
        for (int slotIndex : utilitySlots) {
            int sx = ContainerYuleTree.ORNAMENT_SLOT_X[slotIndex];
            int sy = ContainerYuleTree.ORNAMENT_SLOT_Y[slotIndex];
            drawCenteredScaled(tr(YuleTreeSlots.getShortLabelKey(slotIndex)), sx + 8, sy + 20, 0.55F, YuleUiTheme.TEXT);
        }
    }

    /** Draws a tiny centered label under a cosmetic slot without expanding the GUI width. */
    private void drawCenteredScaled(String text, int centerX, int y, float scale, int color) {
        YuleUiDraw.centeredWithShadow(fontRendererObj, text, centerX, y, scale, color);
    }

    private void drawRightColumn(TileEntityYuleTree tree, int stage, int relMouseX, int relMouseY) {
        int x = RIGHT_X;
        YuleUiSection essenceSection = drawSection(
            tr("gui.thaumicyule.tree.essence.header"),
            x,
            34,
            RIGHT_W,
            true,
            relMouseX,
            relMouseY);
        if (essenceSection.isHelpHovered(relMouseX, relMouseY)) {
            pendingTooltip = buildEssenceHelpTooltip();
        }

        int count = TileEntityYuleTree.getRequiredAspectCount(stage);
        for (int i = 0; i < count && i < 3; i++) {
            Aspect aspect = TileEntityYuleTree.getRequiredAspect(stage, i);
            int need = TileEntityYuleTree.getRequiredAmount(stage, i);
            int available = tree.getAvailableAspect(i);
            int rowY = 48 + i * 18;
            boolean hovered = YuleUiTooltip.isOver(relMouseX, relMouseY, x, rowY, RIGHT_W, 16);
            YuleUiPanel.drawRow(x, rowY, RIGHT_W, 16, false, hovered);
            YuleUiItem.drawAspect(mc, aspect, x + 2, rowY);
            boolean known = isAspectKnown(aspect);
            String amount = available + "/" + need;
            int amountWidth = fontRendererObj.getStringWidth(amount);
            int nameWidth = Math.max(24, RIGHT_W - 21 - amountWidth - 8);
            String displayName = known ? aspectAttributeName(aspect) : tr("gui.thaumicyule.tree.aspect.unknown");
            fontRendererObj.drawString(
                fontRendererObj.trimStringToWidth(displayName, nameWidth),
                x + 21,
                rowY + 4,
                known ? YuleUiTheme.TEXT : YuleUiTheme.MUTED);
            fontRendererObj.drawString(
                amount,
                x + RIGHT_W - 4 - amountWidth,
                rowY + 4,
                available >= need ? YuleUiTheme.SUCCESS : YuleUiTheme.WARM);
            if (hovered) {
                pendingTooltip = buildAspectTooltip(aspect, available, need);
            }
        }

        int statusY = 48 + Math.max(1, count) * 18;
        String statusText;
        int statusColor;
        if (stage >= TileEntityYuleTree.MAX_STAGE) {
            statusText = tr("gui.thaumicyule.tree.status.done");
            statusColor = YuleUiTheme.GOLD_LIGHT;
        } else if (tree.isEvolving()) {
            statusText = tr("gui.thaumicyule.tree.status.evolving");
            statusColor = YuleUiTheme.GOLD_LIGHT;
        } else if (!tree.isTreatsComplete()) {
            statusText = tr("gui.thaumicyule.tree.status.filltreats");
            statusColor = YuleUiTheme.WARM;
        } else if (!tree.hasRequiredEssentia()) {
            statusText = tr("gui.thaumicyule.tree.status.essence");
            statusColor = YuleUiTheme.WARM;
        } else {
            statusText = tr("gui.thaumicyule.tree.status.ready");
            statusColor = YuleUiTheme.SUCCESS;
        }
        fontRendererObj.drawString(fontRendererObj.trimStringToWidth(statusText, RIGHT_W), x, statusY, statusColor);

        YuleUiSection hangingSection = drawSection(
            trf("gui.thaumicyule.tree.hanging", tree.getOrnamentMoodPoints()),
            x,
            116,
            RIGHT_W,
            true,
            relMouseX,
            relMouseY);
        if (hangingSection.isHelpHovered(relMouseX, relMouseY)) {
            pendingTooltip = buildOrnamentHelpTooltip(tree);
        }

        YuleHangingCategory[] categories = YuleHangingCategory.values();
        for (int i = 0; i < categories.length; i++) {
            int slotIndex = YuleTreeSlots.slotIndex(categories[i], 0);
            int rowY = ContainerYuleTree.ORNAMENT_SLOT_Y[slotIndex];
            String label = StatCollector.translateToLocal(categories[i].getLabelKey());
            boolean locked = container.isOrnamentSlotLocked(slotIndex);
            fontRendererObj.drawString(label, x, rowY + 4, locked ? YuleUiTheme.MUTED : YuleUiTheme.TEXT);
        }
    }

    private void drawSlotOverlaysAndTooltips(TileEntityYuleTree tree, int relMouseX, int relMouseY) {
        for (int slotIndex = 0; slotIndex < YuleTreeSlots.TOTAL_SLOTS; slotIndex++) {
            int sx = ContainerYuleTree.ORNAMENT_SLOT_X[slotIndex];
            int sy = ContainerYuleTree.ORNAMENT_SLOT_Y[slotIndex];
            boolean locked = container.isOrnamentSlotLocked(slotIndex);
            if (locked) {
                YuleUiTooltip.drawLock(sx, sy);
            }
            if (YuleUiTooltip.isOver(relMouseX, relMouseY, sx - 1, sy - 1, 18, 18)) {
                if (YuleTreeSlots.isUtilitySlot(slotIndex)) {
                    ItemStack stack = tree.getOrnamentStack(slotIndex);
                    if (stack != null) {
                        pendingTooltip = itemTooltip(stack);
                    } else {
                        List<String> lines = new ArrayList<String>();
                        lines.add("\u00A7e" + tr(YuleTreeSlots.getLabelKey(slotIndex)));
                        YuleUiTooltip.appendWrapped(
                            lines,
                            fontRendererObj,
                            tr(YuleTreeSlots.getUtilityEmptyKey(slotIndex)),
                            170);
                        pendingTooltip = lines;
                    }
                    continue;
                }
                YuleHangingCategory category = YuleTreeSlots.categoryForSlot(slotIndex);
                String label = category == null ? "" : StatCollector.translateToLocal(category.getLabelKey());
                if (locked) {
                    List<String> lines = new ArrayList<String>();
                    lines.add("\u00A7c" + tr("gui.thaumicyule.tree.slot.locked"));
                    YuleUiTooltip.appendWrapped(
                        lines,
                        fontRendererObj,
                        "\u00A77" + trf("gui.thaumicyule.tree.slot.locked.desc", YuleTreeSlots.unlockLevel(slotIndex)),
                        170);
                    pendingTooltip = lines;
                } else {
                    ItemStack stack = tree.getOrnamentStack(slotIndex);
                    if (stack != null) {
                        pendingTooltip = itemTooltip(stack);
                    } else {
                        List<String> lines = new ArrayList<String>();
                        lines.add("\u00A7e" + trf("gui.thaumicyule.tree.slot.empty", label));
                        YuleUiTooltip.appendWrapped(
                            lines,
                            fontRendererObj,
                            "\u00A77" + trf("gui.thaumicyule.tree.slot.empty.desc", tree.getStage()),
                            170);
                        pendingTooltip = lines;
                    }
                }
            }
        }
        // Inventory slots: standard item tooltips.
        for (int i = YuleTreeSlots.TOTAL_SLOTS; i < container.inventorySlots.size(); i++) {
            Object entry = container.inventorySlots.get(i);
            if (!(entry instanceof Slot)) {
                continue;
            }
            Slot slot = (Slot) entry;
            ItemStack stack = slot.getStack();
            if (stack == null) {
                continue;
            }
            if (YuleUiTooltip.isOver(relMouseX, relMouseY, slot.xDisplayPosition, slot.yDisplayPosition, 16, 16)) {
                pendingTooltip = itemTooltip(stack);
            }
        }
    }

    private List<String> buildMoodTooltip(TileEntityYuleTree tree) {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.tree.mood"));
        lines.add("\u00A77" + trf("gui.thaumicyule.tree.mood.tree", tree.getTreeMoodPoints()));
        lines.add("\u00A77" + trf("gui.thaumicyule.tree.mood.ornaments", tree.getOrnamentMoodPoints()));
        YuleUiTooltip.appendWrapped(lines, fontRendererObj, tr("gui.thaumicyule.tree.mood.region"), 220);
        return lines;
    }

    private List<String> buildTreatsHelpTooltip(TileEntityYuleTree tree, int stage) {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.tree.treats"));
        YuleUiTooltip.appendWrapped(lines, fontRendererObj, tr("gui.thaumicyule.tree.treats.help"), 220);
        if (stage < TileEntityYuleTree.MAX_STAGE) {
            StringBuilder requirements = new StringBuilder();
            YuleTreatType[] types = YuleTreatType.values();
            for (int i = 0; i < types.length; i++) {
                if (i > 0) {
                    requirements.append(", ");
                }
                requirements.append(StatCollector.translateToLocal(types[i].getNameKey()))
                    .append(" ")
                    .append(tree.getTreatRequirement(types[i]));
            }
            YuleUiTooltip.appendWrapped(
                lines,
                fontRendererObj,
                "\u00A7f" + trf("gui.thaumicyule.tree.treats.help.stage", requirements.toString()),
                220);
        }
        return lines;
    }

    private List<String> buildTreatRowTooltip(YuleTreatType type, int current, int requirement) {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + StatCollector.translateToLocal(type.getNameKey()));
        lines.add("\u00A7f" + trf("gui.thaumicyule.tree.treat.progress", current, requirement));
        YuleUiTooltip.appendWrapped(lines, fontRendererObj, tr("gui.thaumicyule.tree.treats.rowhelp"), 220);
        return lines;
    }

    private List<String> buildEvolveTooltip(TileEntityYuleTree tree, int stage, boolean maxLevel, boolean evolving,
        boolean ready) {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.tree.evolve"));
        String key;
        if (maxLevel) {
            key = "gui.thaumicyule.tree.evolve.tooltip.max";
        } else if (evolving) {
            key = "gui.thaumicyule.tree.evolve.tooltip.evolving";
        } else if (!tree.isTreatsComplete()) {
            key = "gui.thaumicyule.tree.evolve.tooltip.treats";
        } else if (!tree.hasRequiredEssentia()) {
            key = "gui.thaumicyule.tree.evolve.tooltip.essence";
        } else if (ready) {
            key = "gui.thaumicyule.tree.evolve.tooltip.ready";
        } else {
            key = "gui.thaumicyule.tree.evolve.tooltip.essence";
        }
        YuleUiTooltip.appendWrapped(lines, fontRendererObj, tr(key), 220);
        return lines;
    }

    private List<String> buildJarTooltip(TileEntityYuleTree tree) {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.tree.essence.header"));
        YuleUiTooltip
            .appendWrapped(lines, fontRendererObj, trf("gui.thaumicyule.tree.jarhint", Config.treeJarRadius), 220);
        lines.add("\u00A77" + trf("gui.thaumicyule.tree.jars", tree.getJarsFound()));
        if (tree.getVoidJarsFound() > 0) {
            lines.add("\u00A76" + trf("gui.thaumicyule.tree.voidjars", tree.getVoidJarsFound()));
        }
        return lines;
    }

    private List<String> buildEssenceHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.tree.essence.header"));
        YuleUiTooltip.appendWrapped(
            lines,
            fontRendererObj,
            trf("gui.thaumicyule.tree.essence.help.intro", Config.treeJarRadius),
            230);
        return lines;
    }

    private List<String> buildOrnamentHelpTooltip(TileEntityYuleTree tree) {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + trf("gui.thaumicyule.tree.hanging", tree.getOrnamentMoodPoints()));
        YuleUiTooltip.appendWrapped(lines, fontRendererObj, tr("gui.thaumicyule.tree.ornament.help"), 220);
        return lines;
    }

    private List<String> buildCustomizationHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.tree.customization"));
        YuleUiTooltip.appendWrapped(lines, fontRendererObj, tr("gui.thaumicyule.tree.customization.help"), 220);
        return lines;
    }

    private List<String> itemTooltip(ItemStack stack) {
        List<String> lines = new ArrayList<String>();
        if (stack == null || mc == null || mc.thePlayer == null) {
            return lines;
        }
        for (Object line : stack.getTooltip(mc.thePlayer, mc.gameSettings.advancedItemTooltips)) {
            String raw = String.valueOf(line);
            if (fontRendererObj == null) {
                lines.add(raw);
            } else {
                lines.addAll(fontRendererObj.listFormattedStringToWidth(raw, 190));
            }
        }
        return lines;
    }

    private YuleUiSection drawSection(String title, int x, int y, int width, boolean withHelp, int mouseX, int mouseY) {
        YuleUiSection section = new YuleUiSection(title, x, y, width, withHelp);
        section.draw(fontRendererObj, mouseX, mouseY);
        return section;
    }

    private void addHelp(int relMouseX, int relMouseY, int x, int y, List<String> lines) {
        YuleUiIconButton button = YuleUiIconButton.help(x, y);
        button.draw(fontRendererObj, relMouseX, relMouseY);
        if (button.isHovered(relMouseX, relMouseY)) {
            pendingTooltip = lines;
        }
    }

    private List<String> buildAspectTooltip(Aspect aspect, int available, int need) {
        List<String> lines = new ArrayList<String>();
        if (isAspectKnown(aspect)) {
            lines.add("\u00A7e" + aspectAttributeName(aspect));
            Aspect[] components = aspect.getComponents();
            if (components != null && components.length > 0) {
                StringBuilder parts = new StringBuilder();
                for (int i = 0; i < components.length; i++) {
                    if (i > 0) {
                        parts.append(" + ");
                    }
                    parts.append(
                        isAspectKnown(components[i]) ? aspectAttributeName(components[i])
                            : tr("gui.thaumicyule.tree.aspect.unknown"));
                }
                YuleUiTooltip.appendWrapped(
                    lines,
                    fontRendererObj,
                    "\u00A77" + trf("gui.thaumicyule.tree.aspect.components", parts.toString()),
                    220);
            }
        } else {
            lines.add("\u00A77" + tr("gui.thaumicyule.tree.aspect.unknown"));
            YuleUiTooltip.appendWrapped(lines, fontRendererObj, tr("gui.thaumicyule.tree.aspect.unknown.hint"), 220);
        }
        lines.add("\u00A77" + trf("gui.thaumicyule.tree.aspect.help", available, need));
        return lines;
    }

    private boolean isAspectKnown(Aspect aspect) {
        if (aspect == null || mc == null || mc.thePlayer == null) {
            return false;
        }
        try {
            return ThaumcraftApiHelper.hasDiscoveredAspect(mc.thePlayer.getCommandSenderName(), aspect);
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** Thaumcraft attribute name such as Lux, Gelum, Mortuus or Ordo instead of comma-separated synonyms. */
    private static String aspectAttributeName(Aspect aspect) {
        if (aspect == null) {
            return "?";
        }
        String name = aspect.getName();
        return name == null || name.isEmpty() ? aspect.getTag() : name;
    }

    private static String tr(String key) {
        return StatCollector.translateToLocal(key);
    }

    private static String trf(String key, Object... args) {
        return StatCollector.translateToLocalFormatted(key, args);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        int relX = mouseX - guiLeft;
        int relY = mouseY - guiTop;
        if (mouseButton == 0 && evolveButton != null && evolveButton.mouseClicked(relX, relY)) {
            if (mc != null && mc.thePlayer != null) {
                mc.thePlayer.playSound("gui.button.press", 1.0F, 1.0F);
            }
            TileEntityYuleTree tree = getTree();
            if (tree != null) {
                ThaumicYuleNetwork.INSTANCE.sendToServer(
                    new YuleActionMessage(tree.xCoord, tree.yCoord, tree.zCoord, YuleActions.TREE_EVOLVE, 0));
            }
            return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }
}
