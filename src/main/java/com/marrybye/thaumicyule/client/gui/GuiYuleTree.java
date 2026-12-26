package com.marrybye.thaumicyule.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.ui.widget.UiButton;
import com.marrybye.retromcrenewed.common.ui.widget.UiListItem;
import com.marrybye.retromcrenewed.common.ui.widget.UiPanel;
import com.marrybye.retromcrenewed.common.ui.widget.UiText;
import com.marrybye.retromcrenewed.common.ui.widget.UiTheme;
import com.marrybye.thaumicyule.Config;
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

import thaumcraft.api.aspects.Aspect;

/**
 * Compact, near-square Thaum-Yolka screen: tree mood, three treat bars, evolve button, essence aspect rows, ten
 * ornament slots, cosmetic slots and the player inventory, built from RetroMC Renewed components.
 */
public class GuiYuleTree extends GuiYuleContainerBase {

    private static final int LEFT_X = UI_PADDING;
    private static final int LEFT_W = 140;
    private static final int RIGHT_X = LEFT_X + LEFT_W + UI_PADDING;
    private static final int RIGHT_W = 164;
    private static final int EVOLVE_Y = 132;
    private static final int EVOLVE_H = 20;

    private final ContainerYuleTree container;
    private UiButton evolveButton;
    private UiText stageNameText;
    private UiText stageText;
    private UiText heightText;
    private UiText moodText;
    private final UiListItem[] treatRows = new UiListItem[YuleTreatType.values().length];
    private UiText jarsText;
    private final UiListItem[] aspectRows = new UiListItem[3];
    private UiText statusText;
    private UiText hangingHeading;
    private final UiText[] categoryLabels = new UiText[YuleHangingCategory.values().length];
    private final UiPanel[] lockOverlays = new UiPanel[YuleTreeSlots.TOPPER_SLOT + 1];

    public GuiYuleTree(ContainerYuleTree container) {
        super(container);
        this.container = container;
        this.xSize = ContainerYuleTree.GUI_WIDTH;
        this.ySize = ContainerYuleTree.GUI_HEIGHT;
    }

    @Override
    protected String getTitleKey() {
        return "gui.thaumicyule.tree.title";
    }

    private TileEntityYuleTree getTree() {
        return container != null ? container.getTree() : null;
    }

    @Override
    protected void buildUi() {
        addBackgroundPanel(
            ContainerYuleTree.INV_INSET_X,
            ContainerYuleTree.INV_INSET_Y,
            ContainerYuleTree.INV_INSET_W,
            ContainerYuleTree.INV_INSET_H);

        stageNameText = addText("", RIGHT_X + RIGHT_W - 120, UI_TITLE_Y, 120, UiTheme.TEXT_SELECTED);
        stageNameText.setTrimWidth(120);
        stageNameText.setCentered(true);

        stageText = addText("", LEFT_X, UI_CONTENT_Y, LEFT_W, UiTheme.TEXT);
        stageText.setTrimWidth(LEFT_W);
        heightText = addText("", LEFT_X, 43, LEFT_W, UiTheme.TEXT_MUTED);
        heightText.setTrimWidth(LEFT_W);
        moodText = addText("", LEFT_X, 54, LEFT_W - 10, UiTheme.TEXT_SELECTED);
        moodText.setTrimWidth(LEFT_W - 10);
        UiText moodHelp = addText("?", LEFT_X + LEFT_W - 7, 54, 8, UiTheme.TEXT_SELECTED);
        moodHelp.width = 8;
        moodHelp.height = 8;
        bindTooltip(moodHelp, this::buildMoodTooltip);

        addSectionHeader(tr("gui.thaumicyule.tree.treats"), LEFT_X, 70, LEFT_W, this::buildTreatsHelpTooltip);
        YuleTreatType[] types = YuleTreatType.values();
        for (int i = 0; i < types.length; i++) {
            final int index = i;
            UiListItem row = add(new UiListItem(tr(types[i].getNameKey())));
            row.x = LEFT_X;
            row.y = 84 + i * 14;
            row.width = LEFT_W;
            row.height = 13;
            row.setIcon(YuleGuiUtil.iconFor(new ItemStack(ModItems.yuleTreat, 1, YuleTreats.getMeta(types[i], 0))));
            treatRows[i] = row;
            bindTooltip(row, () -> buildTreatRowTooltip(index));
        }

        evolveButton = add(new UiButton(tr("gui.thaumicyule.tree.evolve")));
        evolveButton.x = LEFT_X;
        evolveButton.y = EVOLVE_Y;
        evolveButton.width = LEFT_W;
        evolveButton.height = EVOLVE_H;
        evolveButton.setOnPress(() -> {
            TileEntityYuleTree tree = getTree();
            if (tree != null) {
                ThaumicYuleNetwork.INSTANCE.sendToServer(
                    new YuleActionMessage(tree.xCoord, tree.yCoord, tree.zCoord, YuleActions.TREE_EVOLVE, 0));
            }
        });
        bindTooltip(evolveButton, this::buildEvolveTooltip);

        jarsText = addText("", LEFT_X, 158, LEFT_W, UiTheme.TEXT_MUTED);
        jarsText.setTrimWidth(LEFT_W);
        bindTooltip(jarsText, this::buildJarTooltip);

        addSectionHeader(
            tr("gui.thaumicyule.tree.customization"),
            LEFT_X,
            172,
            LEFT_W,
            this::buildCustomizationHelpTooltip);
        int[] utilitySlots = { YuleTreeSlots.PAINT_SLOT, YuleTreeSlots.STAND_SLOT, YuleTreeSlots.TRUNK_PAINT_SLOT,
            YuleTreeSlots.TRUNK_GARLAND_SLOT, YuleTreeSlots.AURA_SLOT };
        for (int i = 0; i < utilitySlots.length; i++) {
            int slotIndex = utilitySlots[i];
            int sx = ContainerYuleTree.ORNAMENT_SLOT_X[slotIndex];
            int sy = ContainerYuleTree.ORNAMENT_SLOT_Y[slotIndex];
            UiText label = add(
                new UiText(tr(YuleTreeSlots.getShortLabelKey(slotIndex))).setCentered(true)
                    .setShadow(true)
                    .setColor(UiTheme.TEXT_MUTED));
            label.x = sx - 6;
            label.y = sy + 18;
            label.width = 28;
            label.height = 10;
            label.setTrimWidth(28);
        }

        addSectionHeader(
            tr("gui.thaumicyule.tree.essence.header"),
            RIGHT_X,
            UI_CONTENT_Y,
            RIGHT_W,
            this::buildEssenceHelpTooltip);
        for (int i = 0; i < aspectRows.length; i++) {
            final int index = i;
            UiListItem row = add(new UiListItem(""));
            row.x = RIGHT_X;
            row.y = 44 + i * 18;
            row.width = RIGHT_W;
            row.height = 16;
            aspectRows[i] = row;
            bindTooltip(row, () -> buildAspectTooltip(index));
        }
        statusText = addText("", RIGHT_X, 98, RIGHT_W, UiTheme.TEXT);
        statusText.setTrimWidth(RIGHT_W);

        hangingHeading = addSectionHeader("", RIGHT_X, 114, RIGHT_W, this::buildOrnamentHelpTooltip);

        YuleHangingCategory[] categories = YuleHangingCategory.values();
        for (int i = 0; i < categories.length; i++) {
            int slotIndex = YuleTreeSlots.slotIndex(categories[i], 0);
            UiText label = addText(
                tr(categories[i].getLabelKey()),
                RIGHT_X,
                ContainerYuleTree.ORNAMENT_SLOT_Y[slotIndex] + 4,
                54,
                UiTheme.TEXT);
            label.setTrimWidth(54);
            categoryLabels[i] = label;
        }

        for (int slotIndex = 0; slotIndex <= YuleTreeSlots.TOPPER_SLOT; slotIndex++) {
            int sx = ContainerYuleTree.ORNAMENT_SLOT_X[slotIndex];
            int sy = ContainerYuleTree.ORNAMENT_SLOT_Y[slotIndex];
            UiPanel overlay = new UiPanel().setPadding(0)
                .setClip(false)
                .setFill(UiTheme.OVERLAY)
                .setBorder(UiTheme.TEXT_DISABLED);
            overlay.x = sx;
            overlay.y = sy;
            overlay.width = 16;
            overlay.height = 16;
            overlay.enabled = false;
            overlay.visible = false;
            add(overlay);
            lockOverlays[slotIndex] = overlay;
        }
        for (int slotIndex = 0; slotIndex < YuleTreeSlots.TOTAL_SLOTS; slotIndex++) {
            final int index = slotIndex;
            int sx = ContainerYuleTree.ORNAMENT_SLOT_X[slotIndex];
            int sy = ContainerYuleTree.ORNAMENT_SLOT_Y[slotIndex];
            UiText hover = add(new UiText(""));
            hover.x = sx - 1;
            hover.y = sy - 1;
            hover.width = 18;
            hover.height = 18;
            bindTooltip(hover, () -> buildSlotTooltip(index));
        }
    }

    @Override
    protected void updateUi(int mouseX, int mouseY) {
        TileEntityYuleTree tree = getTree();
        if (tree == null) {
            return;
        }
        int stage = Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, tree.getStage()));
        stageNameText.setText(tr("gui.thaumicyule.tree.stage." + stage));
        stageText.setText(trf("gui.thaumicyule.tree.stageof", stage, TileEntityYuleTree.MAX_STAGE));
        heightText.setText(trf("gui.thaumicyule.tree.height", (int) Math.ceil(TileEntityYuleTree.TREE_HEIGHTS[stage])));
        int totalMood = tree.getTreeMoodPoints() + tree.getOrnamentMoodPoints();
        moodText.setText(trf("gui.thaumicyule.tree.mood.short", totalMood));

        YuleTreatType[] types = YuleTreatType.values();
        for (int i = 0; i < types.length; i++) {
            YuleTreatType type = types[i];
            int current = tree.getTreatProgress(type);
            int requirement = tree.getTreatRequirement(type);
            UiListItem row = treatRows[i];
            row.setLabel(tr(type.getNameKey()));
            row.setDescription(current + "/" + requirement);
            row.setSelected(requirement > 0 && current >= requirement);
        }

        boolean maxLevel = stage >= TileEntityYuleTree.MAX_STAGE;
        boolean evolving = tree.isEvolving();
        boolean ready = tree.canEvolveNow();
        evolveButton.enabled = ready;
        evolveButton.setLabel(
            tr(
                maxLevel ? "gui.thaumicyule.tree.evolve.max"
                    : evolving ? "gui.thaumicyule.tree.evolve.evolving" : "gui.thaumicyule.tree.evolve"));

        jarsText.setText(trf("gui.thaumicyule.tree.jars.line", tree.getJarsFound(), tree.getVoidJarsFound()));
        jarsText.setColor(tree.getJarsFound() > 0 ? UiTheme.METRIC_INFO : UiTheme.TEXT_MUTED);

        int count = TileEntityYuleTree.getRequiredAspectCount(stage);
        for (int i = 0; i < aspectRows.length; i++) {
            UiListItem row = aspectRows[i];
            if (i >= count) {
                row.visible = false;
                continue;
            }
            row.visible = true;
            Aspect aspect = TileEntityYuleTree.getRequiredAspect(stage, i);
            int need = TileEntityYuleTree.getRequiredAmount(stage, i);
            int available = tree.getAvailableAspect(i);
            boolean known = YuleGuiUtil.isAspectKnown(mc, aspect);
            String displayName = known ? YuleGuiUtil.aspectName(aspect) : tr("gui.thaumicyule.tree.aspect.unknown");
            row.setIcon(YuleGuiUtil.aspectIcon(aspect));
            row.setLabel((known ? "" : "\u00A77") + displayName);
            row.setDescription(available + "/" + need);
        }

        int statusY = 44 + Math.max(1, count) * 18;
        statusText.y = statusY;
        String statusKey;
        int statusColor;
        if (stage >= TileEntityYuleTree.MAX_STAGE) {
            statusKey = "gui.thaumicyule.tree.status.done";
            statusColor = UiTheme.TEXT_SELECTED;
        } else if (tree.isEvolving()) {
            statusKey = "gui.thaumicyule.tree.status.evolving";
            statusColor = UiTheme.TEXT_SELECTED;
        } else if (!tree.isTreatsComplete()) {
            statusKey = "gui.thaumicyule.tree.status.filltreats";
            statusColor = UiTheme.METRIC_WARN;
        } else if (!tree.hasRequiredEssentia()) {
            statusKey = "gui.thaumicyule.tree.status.essence";
            statusColor = UiTheme.METRIC_WARN;
        } else {
            statusKey = "gui.thaumicyule.tree.status.ready";
            statusColor = UiTheme.METRIC_OK;
        }
        statusText.setText(tr(statusKey));
        statusText.setColor(statusColor);
        hangingHeading.setText(trf("gui.thaumicyule.tree.hanging", tree.getOrnamentMoodPoints()));

        YuleHangingCategory[] categories = YuleHangingCategory.values();
        for (int i = 0; i < categories.length; i++) {
            int slotIndex = YuleTreeSlots.slotIndex(categories[i], 0);
            boolean locked = container.isOrnamentSlotLocked(slotIndex);
            categoryLabels[i].setColor(locked ? UiTheme.TEXT_MUTED : UiTheme.TEXT);
            categoryLabels[i].setText(tr(categories[i].getLabelKey()));
        }
        for (int slotIndex = 0; slotIndex < lockOverlays.length; slotIndex++) {
            lockOverlays[slotIndex].visible = container.isOrnamentSlotLocked(slotIndex);
        }
    }

    private List<String> buildMoodTooltip() {
        List<String> lines = new ArrayList<String>();
        TileEntityYuleTree tree = getTree();
        if (tree == null) {
            return lines;
        }
        lines.add("\u00A7e" + tr("gui.thaumicyule.tree.mood"));
        lines.add("\u00A77" + trf("gui.thaumicyule.tree.mood.tree", tree.getTreeMoodPoints()));
        lines.add("\u00A77" + trf("gui.thaumicyule.tree.mood.ornaments", tree.getOrnamentMoodPoints()));
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.tree.mood.region"), 220);
        return lines;
    }

    private List<String> buildTreatsHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.tree.treats"));
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.tree.treats.help"), 220);
        TileEntityYuleTree tree = getTree();
        if (tree == null) {
            return lines;
        }
        int stage = Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, tree.getStage()));
        if (stage < TileEntityYuleTree.MAX_STAGE) {
            StringBuilder requirements = new StringBuilder();
            YuleTreatType[] types = YuleTreatType.values();
            for (int i = 0; i < types.length; i++) {
                if (i > 0) {
                    requirements.append(", ");
                }
                requirements.append(tr(types[i].getNameKey()))
                    .append(' ')
                    .append(tree.getTreatRequirement(types[i]));
            }
            YuleGuiUtil.addWrapped(
                lines,
                fontRendererObj,
                "\u00A7f" + trf("gui.thaumicyule.tree.treats.help.stage", requirements.toString()),
                220);
        }
        return lines;
    }

    private List<String> buildTreatRowTooltip(int index) {
        List<String> lines = new ArrayList<String>();
        TileEntityYuleTree tree = getTree();
        YuleTreatType[] types = YuleTreatType.values();
        YuleTreatType type = types[Math.max(0, Math.min(types.length - 1, index))];
        lines.add("\u00A7e" + tr(type.getNameKey()));
        if (tree != null) {
            lines.add(
                "\u00A7f" + trf(
                    "gui.thaumicyule.tree.treat.progress",
                    tree.getTreatProgress(type),
                    tree.getTreatRequirement(type)));
        }
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.tree.treats.rowhelp"), 220);
        return lines;
    }

    private List<String> buildEvolveTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.tree.evolve"));
        TileEntityYuleTree tree = getTree();
        if (tree == null) {
            return lines;
        }
        int stage = Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, tree.getStage()));
        boolean maxLevel = stage >= TileEntityYuleTree.MAX_STAGE;
        boolean evolving = tree.isEvolving();
        boolean ready = tree.canEvolveNow();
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
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr(key), 220);
        return lines;
    }

    private List<String> buildJarTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.tree.essence.header"));
        YuleGuiUtil.addWrapped(lines, fontRendererObj, trf("gui.thaumicyule.tree.jarhint", Config.treeJarRadius), 220);
        TileEntityYuleTree tree = getTree();
        if (tree != null) {
            lines.add("\u00A77" + trf("gui.thaumicyule.tree.jars", tree.getJarsFound()));
            if (tree.getVoidJarsFound() > 0) {
                lines.add("\u00A76" + trf("gui.thaumicyule.tree.voidjars", tree.getVoidJarsFound()));
            }
        }
        return lines;
    }

    private List<String> buildEssenceHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.tree.essence.header"));
        YuleGuiUtil.addWrapped(
            lines,
            fontRendererObj,
            trf("gui.thaumicyule.tree.essence.help.intro", Config.treeJarRadius),
            230);
        return lines;
    }

    private List<String> buildOrnamentHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        TileEntityYuleTree tree = getTree();
        int points = tree == null ? 0 : tree.getOrnamentMoodPoints();
        lines.add("\u00A7e" + trf("gui.thaumicyule.tree.hanging", points));
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.tree.ornament.help"), 220);
        return lines;
    }

    private List<String> buildCustomizationHelpTooltip() {
        List<String> lines = new ArrayList<String>();
        lines.add("\u00A7e" + tr("gui.thaumicyule.tree.customization"));
        YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.tree.customization.help"), 220);
        return lines;
    }

    private List<String> buildAspectTooltip(int index) {
        List<String> lines = new ArrayList<String>();
        TileEntityYuleTree tree = getTree();
        if (tree == null) {
            return lines;
        }
        int stage = Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, tree.getStage()));
        int count = TileEntityYuleTree.getRequiredAspectCount(stage);
        if (index >= count) {
            return lines;
        }
        Aspect aspect = TileEntityYuleTree.getRequiredAspect(stage, index);
        int need = TileEntityYuleTree.getRequiredAmount(stage, index);
        int available = tree.getAvailableAspect(index);
        if (YuleGuiUtil.isAspectKnown(mc, aspect)) {
            lines.add("\u00A7e" + YuleGuiUtil.aspectName(aspect));
            Aspect[] components = aspect.getComponents();
            if (components != null && components.length > 0) {
                StringBuilder parts = new StringBuilder();
                for (int i = 0; i < components.length; i++) {
                    if (i > 0) {
                        parts.append(" + ");
                    }
                    parts.append(
                        YuleGuiUtil.isAspectKnown(mc, components[i]) ? YuleGuiUtil.aspectName(components[i])
                            : tr("gui.thaumicyule.tree.aspect.unknown"));
                }
                YuleGuiUtil.addWrapped(
                    lines,
                    fontRendererObj,
                    "\u00A77" + trf("gui.thaumicyule.tree.aspect.components", parts.toString()),
                    220);
            }
        } else {
            lines.add("\u00A77" + tr("gui.thaumicyule.tree.aspect.unknown"));
            YuleGuiUtil.addWrapped(lines, fontRendererObj, tr("gui.thaumicyule.tree.aspect.unknown.hint"), 220);
        }
        lines.add("\u00A77" + trf("gui.thaumicyule.tree.aspect.help", available, need));
        return lines;
    }

    private List<String> buildSlotTooltip(int slotIndex) {
        List<String> lines = new ArrayList<String>();
        TileEntityYuleTree tree = getTree();
        if (tree == null || slotIndex < 0 || slotIndex >= YuleTreeSlots.TOTAL_SLOTS) {
            return lines;
        }
        if (YuleTreeSlots.isUtilitySlot(slotIndex)) {
            ItemStack stack = tree.getOrnamentStack(slotIndex);
            if (stack != null) {
                return YuleGuiUtil.itemTooltip(stack, mc, fontRendererObj);
            }
            lines.add("\u00A7e" + tr(YuleTreeSlots.getLabelKey(slotIndex)));
            YuleGuiUtil.addWrapped(lines, fontRendererObj, tr(YuleTreeSlots.getUtilityEmptyKey(slotIndex)), 170);
            return lines;
        }
        boolean locked = container.isOrnamentSlotLocked(slotIndex);
        YuleHangingCategory category = YuleTreeSlots.categoryForSlot(slotIndex);
        String label = category == null ? "" : tr(category.getLabelKey());
        if (locked) {
            lines.add("\u00A7c" + tr("gui.thaumicyule.tree.slot.locked"));
            YuleGuiUtil.addWrapped(
                lines,
                fontRendererObj,
                "\u00A77" + trf("gui.thaumicyule.tree.slot.locked.desc", YuleTreeSlots.unlockLevel(slotIndex)),
                170);
            return lines;
        }
        ItemStack stack = tree.getOrnamentStack(slotIndex);
        if (stack != null) {
            return YuleGuiUtil.itemTooltip(stack, mc, fontRendererObj);
        }
        lines.add("\u00A7e" + trf("gui.thaumicyule.tree.slot.empty", label));
        YuleGuiUtil.addWrapped(
            lines,
            fontRendererObj,
            "\u00A77" + trf("gui.thaumicyule.tree.slot.empty.desc", tree.getStage()),
            170);
        return lines;
    }
}
