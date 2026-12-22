package com.marrybye.thaumicyule.common.tile;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.EnumSkyBlock;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.block.YuleTreeCollision;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.game.YuleAuraRegistry;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YuleHangingCategory;
import com.marrybye.thaumicyule.common.game.YuleHangingRegistry;
import com.marrybye.thaumicyule.common.game.YuleHangingVariant;
import com.marrybye.thaumicyule.common.game.YulePaintRegistry;
import com.marrybye.thaumicyule.common.game.YuleParticles;
import com.marrybye.thaumicyule.common.game.YuleSounds;
import com.marrybye.thaumicyule.common.game.YuleStandRegistry;
import com.marrybye.thaumicyule.common.game.YuleTreatType;
import com.marrybye.thaumicyule.common.game.YuleTreats;
import com.marrybye.thaumicyule.common.game.YuleTreeGlow;
import com.marrybye.thaumicyule.common.game.YuleTreeSlots;
import com.marrybye.thaumicyule.common.game.YuleTrunkPaintRegistry;
import com.marrybye.thaumicyule.common.item.ModItems;

import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.tiles.TileJarFillable;
import thaumcraft.common.tiles.TileJarFillableVoid;

/**
 * The Thaum-Yolka. Stage 0 is a frozen sapling. Each level needs two steps: feed it treats dropped by gifts (three
 * treat bars, right-click with a treat), then place ordinary warded jars with the listed essentia around it and press
 * Evolve in its screen. Evolution drains the jars during a visible suction animation and then grows the tree with
 * fireworks. The tree keeps ten hanging decoration slots (three bauble, three garland, three tinsel and one topper)
 * plus five cosmetic customization slots (foliage paint, stand, trunk paint, trunk garland and aura); hanging unlock
 * levels follow the tree stage and ornament tiers cannot exceed that stage.
 */
public class TileEntityYuleTree extends TileEntity implements ISidedInventory {

    public static final int MAX_STAGE = 8;
    public static final int EVOLUTION_DURATION_TICKS = 80;
    public static final float[] TREE_HEIGHTS = { 2.5F, 6.0F, 10.5F, 15.5F, 21.5F, 28.0F, 34.5F, 41.0F, 48.0F };

    private static final Aspect[][] STAGE_ASPECTS = { { Aspect.COLD, Aspect.LIGHT }, { Aspect.TREE, Aspect.PLANT },
        { Aspect.ORDER, Aspect.CRYSTAL }, { Aspect.FIRE, Aspect.ENERGY }, { Aspect.MAGIC, Aspect.AURA, Aspect.GREED },
        { Aspect.MAGIC, Aspect.AURA, Aspect.LIFE }, { Aspect.MAGIC, Aspect.AURA, Aspect.SOUL },
        { Aspect.MAGIC, Aspect.AURA, Aspect.FLIGHT } };

    private static final int[][] STAGE_AMOUNTS = { { 8, 8 }, { 12, 10 }, { 12, 10 }, { 12, 10 }, { 16, 12, 12 },
        { 24, 18, 16 }, { 32, 24, 24 }, { 48, 36, 32 } };

    private int stage;
    private final int[] treatProgress = new int[YuleTreatType.values().length];
    private int jarsFound;
    private int voidJarsFound;
    /** Essentia available in nearby normal warded jars for the required aspects of the current stage. */
    private final int[] availableAspects = new int[3];
    private int evolvingTicks;
    private int scanCooldown;
    private final YuleExtractionGuard extractionGuard = new YuleExtractionGuard();

    private static final int[] ALL_SLOTS = YuleExtractionGuard.allSlots(YuleTreeSlots.TOTAL_SLOTS);
    private final ItemStack[] ornaments = new ItemStack[YuleTreeSlots.TOTAL_SLOTS];

    public int getStage() {
        return stage;
    }

    /** Paint variant in the dedicated paint slot, or null for natural evergreen foliage. */
    public YulePaintRegistry.Variant getTreePaint() {
        if (ornaments.length <= YuleTreeSlots.PAINT_SLOT) {
            return null;
        }
        return YulePaintRegistry.byItemStack(ornaments[YuleTreeSlots.PAINT_SLOT]);
    }

    /** Stand variant in the dedicated stand slot, or null when the tree has no stand. */
    public YuleStandRegistry.Variant getStandVariant() {
        if (ornaments.length <= YuleTreeSlots.STAND_SLOT) {
            return null;
        }
        return YuleStandRegistry.byItemStack(ornaments[YuleTreeSlots.STAND_SLOT]);
    }

    /** Trunk paint variant in the dedicated trunk paint slot, or null for natural bark. */
    public YuleTrunkPaintRegistry.Variant getTrunkPaint() {
        if (ornaments.length <= YuleTreeSlots.TRUNK_PAINT_SLOT) {
            return null;
        }
        return YuleTrunkPaintRegistry.byItemStack(ornaments[YuleTreeSlots.TRUNK_PAINT_SLOT]);
    }

    /** Valid garland/tinsel variant in the dedicated trunk garland slot, or null when empty or locked by tier. */
    public YuleHangingVariant getTrunkGarlandVariant() {
        if (ornaments.length <= YuleTreeSlots.TRUNK_GARLAND_SLOT) {
            return null;
        }
        YuleHangingVariant variant = YuleHangingRegistry.byItemStack(ornaments[YuleTreeSlots.TRUNK_GARLAND_SLOT]);
        if (variant == null || stage < variant.getTier()) {
            return null;
        }
        YuleHangingCategory category = variant.getCategory();
        return category == YuleHangingCategory.GARLAND || category == YuleHangingCategory.TINSEL ? variant : null;
    }

    /** Valid tree aura variant in the dedicated aura slot, or null when empty. */
    public YuleAuraRegistry.Variant getAuraVariant() {
        if (ornaments.length <= YuleTreeSlots.AURA_SLOT) {
            return null;
        }
        return YuleAuraRegistry.byItemStack(ornaments[YuleTreeSlots.AURA_SLOT]);
    }

    public int getJarsFound() {
        return jarsFound;
    }

    /** Void jars found in range; they are ignored because they destroy essentia instead of storing it for draining. */
    public int getVoidJarsFound() {
        return voidJarsFound;
    }

    public int getAvailableAspect(int index) {
        if (index < 0 || index >= availableAspects.length) {
            return 0;
        }
        return availableAspects[index];
    }

    public int getTreatProgress(YuleTreatType type) {
        if (stage >= MAX_STAGE) {
            return 0;
        }
        return Math.min(treatProgress[type.ordinal()], getTreatRequirement(type));
    }

    public int getTreatProgress(int typeIndex) {
        return getTreatProgress(YuleTreatType.byIndex(typeIndex));
    }

    public int getTreatRequirement(YuleTreatType type) {
        if (stage >= MAX_STAGE) {
            return 0;
        }
        return YuleTreats.getRequirement(stage, type);
    }

    public int getTreatRequirement(int typeIndex) {
        return getTreatRequirement(YuleTreatType.byIndex(typeIndex));
    }

    public boolean isTreatsComplete() {
        if (stage >= MAX_STAGE) {
            return true;
        }
        for (YuleTreatType type : YuleTreatType.values()) {
            if (getTreatProgress(type) < getTreatRequirement(type)) {
                return false;
            }
        }
        return true;
    }

    public boolean isEvolving() {
        return evolvingTicks > 0;
    }

    public int getTreeMoodPoints() {
        return YuleFestival.getTreePoints(stage);
    }

    /** Mood points contributed by all valid ornaments in the unlocked slots. */
    public int getOrnamentMoodPoints() {
        int points = 0;
        for (int slot = 0; slot < ornaments.length; slot++) {
            YuleHangingVariant variant = getOrnamentVariant(slot);
            if (variant != null) {
                points += variant.getMoodPoints(stage);
            }
        }
        return points;
    }

    public ItemStack getOrnamentStack(int slotIndex) {
        return slotIndex >= 0 && slotIndex < ornaments.length ? ornaments[slotIndex] : null;
    }

    /** Returns the valid variant in a slot, or null when the slot is locked, empty or holds an invalid item. */
    public YuleHangingVariant getOrnamentVariant(int slotIndex) {
        if (slotIndex < 0 || slotIndex >= ornaments.length) {
            return null;
        }
        YuleHangingCategory category = YuleTreeSlots.categoryForSlot(slotIndex);
        if (category == null || stage < YuleTreeSlots.unlockLevel(slotIndex)) {
            return null;
        }
        YuleHangingVariant variant = YuleHangingRegistry.byItemStack(ornaments[slotIndex]);
        if (variant == null || variant.getCategory() != category || stage < variant.getTier()) {
            return null;
        }
        return variant;
    }

    public int getOrnamentCount() {
        int count = 0;
        for (int slot = 0; slot < ornaments.length; slot++) {
            if (getOrnamentVariant(slot) != null) {
                count++;
            }
        }
        return count;
    }

    public int getGlowingOrnamentCount() {
        int count = 0;
        for (int slot = 0; slot < ornaments.length; slot++) {
            YuleHangingVariant variant = getOrnamentVariant(slot);
            if (variant != null && variant.isEmissive()) {
                count++;
            }
        }
        return count;
    }

    /** Base block light plus the aura strength; more ornaments make the tree glow noticeably farther. */
    public int getDecorationLightLevel() {
        return YuleTreeGlow.computeLightLevel(stage, getOrnamentCount(), getGlowingOrnamentCount());
    }

    /** Refreshes the client glow registry and, when requested, rerenders chunks around the tree. */
    public void refreshGlowState(boolean markChunks) {
        if (worldObj == null || !worldObj.isRemote) {
            return;
        }
        YuleTreeGlow.update(worldObj, xCoord, yCoord, zCoord, stage, getOrnamentCount(), getGlowingOrnamentCount());
        if (markChunks) {
            int radius = YuleTreeGlow.getUpdateRadius(worldObj, xCoord, yCoord, zCoord);
            int height = (int) Math.ceil(TREE_HEIGHTS[Math.max(0, Math.min(MAX_STAGE, stage))]) + 2;
            worldObj.markBlockRangeForRenderUpdate(
                xCoord - radius,
                yCoord - 2,
                zCoord - radius,
                xCoord + radius,
                yCoord + height,
                zCoord + radius);
        }
    }

    public static int getRequiredAspectCount(int stage) {
        if (stage < 0 || stage >= MAX_STAGE) {
            return 0;
        }
        return STAGE_ASPECTS[stage].length;
    }

    public static Aspect getRequiredAspect(int stage, int index) {
        return STAGE_ASPECTS[stage][index];
    }

    public static int getRequiredAmount(int stage, int index) {
        return STAGE_AMOUNTS[stage][index];
    }

    public boolean hasRequiredEssentia() {
        if (stage >= MAX_STAGE) {
            return true;
        }
        int count = getRequiredAspectCount(stage);
        for (int i = 0; i < count; i++) {
            if (availableAspects[i] < getRequiredAmount(stage, i)) {
                return false;
            }
        }
        return true;
    }

    public boolean canEvolveNow() {
        return stage < MAX_STAGE && evolvingTicks <= 0 && isTreatsComplete() && hasRequiredEssentia();
    }

    @Override
    public boolean canUpdate() {
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj == null) {
            return;
        }
        // Register on both sides as soon as the tile ticks; keeps the whole-tree hitbox registry populated even if
        // Forge's validate hook is skipped during chunk loading.
        YuleTreeCollision.register(worldObj, xCoord, yCoord, zCoord);
        if (worldObj.isRemote) {
            refreshGlowState(false);
            return;
        }
        if (!Config.enabled) {
            return;
        }
        if (evolvingTicks > 0) {
            evolvingTicks--;
            spawnEvolutionParticles();
            if (evolvingTicks % 10 == 0) {
                worldObj.playSoundEffect(
                    xCoord + 0.5D,
                    yCoord + 1.0D,
                    zCoord + 0.5D,
                    "random.orb",
                    0.7F,
                    0.6F + (EVOLUTION_DURATION_TICKS - evolvingTicks) * 0.005F);
            }
            if (evolvingTicks <= 0) {
                evolvingTicks = 0;
                advanceStage();
            }
            return;
        }
        if (scanCooldown > 0) {
            scanCooldown--;
        } else {
            scanCooldown = Math.max(5, Config.treeFeedIntervalTicks);
            scanJarsNow();
        }
    }

    private List<TileJarFillable> collectNormalJars(int[] voidCounter) {
        int radius = Math.max(2, Config.treeJarRadius);
        List<TileJarFillable> jars = new ArrayList<TileJarFillable>();
        int voidCount = 0;
        if (worldObj != null) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    for (int dy = -1; dy <= radius; dy++) {
                        int tx = xCoord + dx;
                        int ty = yCoord + dy;
                        int tz = zCoord + dz;
                        if (!worldObj.blockExists(tx, ty, tz)) {
                            continue;
                        }
                        TileEntity tile = worldObj.getTileEntity(tx, ty, tz);
                        if (tile instanceof TileJarFillable && !(tile instanceof TileJarFillableVoid)) {
                            jars.add((TileJarFillable) tile);
                        } else if (tile instanceof TileJarFillableVoid) {
                            voidCount++;
                        }
                    }
                }
            }
        }
        if (voidCounter != null && voidCounter.length > 0) {
            voidCounter[0] = voidCount;
        }
        return jars;
    }

    /** Refreshes jar counts and the essentia available for the current stage's evolution aspects. */
    public void scanJarsNow() {
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        int oldJars = jarsFound;
        int oldVoid = voidJarsFound;
        int[] oldAvail = availableAspects.clone();
        int[] voidCounter = new int[1];
        List<TileJarFillable> jars = collectNormalJars(voidCounter);
        jarsFound = jars.size();
        voidJarsFound = voidCounter[0];
        for (int i = 0; i < availableAspects.length; i++) {
            availableAspects[i] = 0;
        }
        if (stage < MAX_STAGE) {
            int count = getRequiredAspectCount(stage);
            for (int i = 0; i < count && i < availableAspects.length; i++) {
                Aspect aspect = getRequiredAspect(stage, i);
                int total = 0;
                for (TileJarFillable jar : jars) {
                    if (jar.aspect == aspect && jar.amount > 0) {
                        total += jar.amount;
                    }
                }
                availableAspects[i] = total;
            }
        }
        boolean changed = oldJars != jarsFound || oldVoid != voidJarsFound;
        for (int i = 0; i < availableAspects.length; i++) {
            if (oldAvail[i] != availableAspects[i]) {
                changed = true;
            }
        }
        if (changed) {
            sync();
        }
    }

    /** Right-clicking the tree with a treat feeds the matching treat bar or the rare all-bars Winter Star. */
    public boolean addTreat(ItemStack stack, EntityPlayer player) {
        if (worldObj == null || worldObj.isRemote || stack == null || stack.getItem() == null) {
            return false;
        }
        if (!Config.enabled) {
            YuleAccess.sendDisabled(player);
            return false;
        }
        if (!YuleAccess.canAccessTree(worldObj, this, player)) {
            return false;
        }
        if (stage >= MAX_STAGE) {
            sendChat(player, "chat.thaumicyule.tree.awakened");
            return false;
        }
        if (evolvingTicks > 0) {
            sendChat(player, "chat.thaumicyule.tree.evolve.already");
            return false;
        }
        if (stack.getItem() == ModItems.yuleTreat) {
            int maxMeta = YuleTreatType.values().length * YuleTreats.TIER_COUNT - 1;
            int meta = Math.max(0, Math.min(maxMeta, stack.getItemDamage()));
            YuleTreatType type = YuleTreats.getType(meta);
            int value = YuleTreats.getTierValue(YuleTreats.getTier(meta));
            return addTreatValue(type, value, player);
        }
        if (stack.getItem() == ModItems.yuleStarTreat) {
            return addStarTreat(player);
        }
        return false;
    }

    private boolean addTreatValue(YuleTreatType type, int value, EntityPlayer player) {
        int requirement = getTreatRequirement(type);
        int current = getTreatProgress(type);
        if (requirement <= 0 || current >= requirement) {
            sendChat(player, "chat.thaumicyule.tree.treat.full", new ChatComponentTranslation(type.getNameKey()));
            return false;
        }
        int added = Math.min(requirement - current, Math.max(1, value));
        treatProgress[type.ordinal()] = current + added;
        playTreatFeedback();
        sendChat(
            player,
            "chat.thaumicyule.tree.treat.added",
            new ChatComponentTranslation(type.getNameKey()),
            String.valueOf(getTreatProgress(type)),
            String.valueOf(requirement));
        sync();
        return true;
    }

    private boolean addStarTreat(EntityPlayer player) {
        boolean addedAny = false;
        for (YuleTreatType type : YuleTreatType.values()) {
            int requirement = getTreatRequirement(type);
            int current = getTreatProgress(type);
            if (requirement <= 0 || current >= requirement) {
                continue;
            }
            int added = Math.min(requirement - current, YuleTreats.STAR_VALUE);
            treatProgress[type.ordinal()] = current + added;
            addedAny = true;
        }
        if (!addedAny) {
            sendChat(player, "chat.thaumicyule.tree.treat.fullall");
            return false;
        }
        playTreatFeedback();
        sendChat(player, "chat.thaumicyule.tree.treat.star");
        sync();
        return true;
    }

    private void playTreatFeedback() {
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, "random.orb", 0.7F, 1.4F);
    }

    /**
     * Called when the player presses Evolve. Validates the full treat bars and required essentia, drains the matching
     * aspects from normal warded jars once, then starts the suction animation; the tree grows when it finishes.
     */
    public boolean requestEvolution(EntityPlayer player) {
        if (worldObj == null || worldObj.isRemote) {
            return false;
        }
        if (!YuleAccess.canAccessTree(worldObj, this, player)) {
            return false;
        }
        if (stage >= MAX_STAGE) {
            sendChat(player, "chat.thaumicyule.tree.awakened");
            return false;
        }
        if (evolvingTicks > 0) {
            sendChat(player, "chat.thaumicyule.tree.evolve.already");
            return false;
        }
        if (!isTreatsComplete()) {
            sendChat(player, "chat.thaumicyule.tree.evolve.notreats");
            return false;
        }
        scanJarsNow();
        if (!hasRequiredEssentia()) {
            sendChat(player, "chat.thaumicyule.tree.evolve.noessence");
            return false;
        }
        int[] voidCounter = new int[1];
        List<TileJarFillable> jars = collectNormalJars(voidCounter);
        if (!consumeRequiredEssentia(jars)) {
            scanJarsNow();
            sendChat(player, "chat.thaumicyule.tree.evolve.noessence");
            return false;
        }
        for (int i = 0; i < treatProgress.length; i++) {
            treatProgress[i] = 0;
        }
        evolvingTicks = EVOLUTION_DURATION_TICKS;
        scanJarsNow();
        com.marrybye.thaumicyule.ThaumicYule
            .debug("Tree at {}, {}, {} started evolution from stage {}", xCoord, yCoord, zCoord, stage);
        worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, "random.orb", 0.8F, 0.6F);
        YuleSounds
            .playAt(worldObj, xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, YuleSounds.ORNAMENT_CHIME, 0.8F, 0.85F);
        sendChat(player, "chat.thaumicyule.tree.evolve.start");
        sync();
        return true;
    }

    private boolean consumeRequiredEssentia(List<TileJarFillable> jars) {
        int count = getRequiredAspectCount(stage);
        for (int i = 0; i < count; i++) {
            Aspect aspect = getRequiredAspect(stage, i);
            int need = getRequiredAmount(stage, i);
            for (TileJarFillable jar : jars) {
                if (need <= 0) {
                    break;
                }
                if (jar.aspect != aspect || jar.amount <= 0) {
                    continue;
                }
                int take = Math.min(need, jar.amount);
                if (jar.takeFromContainer(aspect, take)) {
                    need -= take;
                    jar.markDirty();
                    worldObj.markBlockForUpdate(jar.xCoord, jar.yCoord, jar.zCoord);
                }
            }
            if (need > 0) {
                return false;
            }
        }
        return true;
    }

    private void spawnEvolutionParticles() {
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        int[] voidCounter = new int[1];
        List<TileJarFillable> jars = collectNormalJars(voidCounter);
        double height = TREE_HEIGHTS[Math.max(0, Math.min(MAX_STAGE, stage))];
        for (int n = 0; n < 2; n++) {
            double sx;
            double sy;
            double sz;
            if (!jars.isEmpty()) {
                TileJarFillable jar = jars.get(worldObj.rand.nextInt(jars.size()));
                sx = jar.xCoord + 0.5D + (worldObj.rand.nextDouble() - 0.5D) * 0.55D;
                sy = jar.yCoord + 0.7D + worldObj.rand.nextDouble() * 0.35D;
                sz = jar.zCoord + 0.5D + (worldObj.rand.nextDouble() - 0.5D) * 0.55D;
            } else {
                double angle = worldObj.rand.nextDouble() * Math.PI * 2.0D;
                double radius = 2.0D + worldObj.rand.nextDouble() * 1.5D;
                sx = xCoord + 0.5D + Math.cos(angle) * radius;
                sy = yCoord + 0.4D + worldObj.rand.nextDouble();
                sz = zCoord + 0.5D + Math.sin(angle) * radius;
            }
            double tx = xCoord + 0.5D + (worldObj.rand.nextDouble() - 0.5D) * 0.3D;
            double ty = yCoord + 1.0D + worldObj.rand.nextDouble() * Math.min(4.0D, height * 0.5D);
            double tz = zCoord + 0.5D + (worldObj.rand.nextDouble() - 0.5D) * 0.3D;
            double dx = tx - sx;
            double dy = ty - sy;
            double dz = tz - sz;
            YuleParticles.spawn(worldObj, "portal", sx, sy, sz, dx * 0.045D, dy * 0.045D, dz * 0.045D);
            if (n == 0) {
                YuleParticles.spawn(worldObj, "enchantmenttable", sx, sy, sz, dx * 0.035D, dy * 0.035D, dz * 0.035D);
            }
        }
        if (worldObj.rand.nextInt(4) == 0) {
            YuleParticles.spawn(
                worldObj,
                "happyVillager",
                xCoord + 0.5D,
                yCoord + 1.0D + worldObj.rand.nextDouble() * height * 0.5D,
                zCoord + 0.5D,
                0.0D,
                0.04D,
                0.0D);
        }
    }

    private void advanceStage() {
        int oldStage = stage;
        stage = Math.min(MAX_STAGE, stage + 1);
        for (int i = 0; i < treatProgress.length; i++) {
            treatProgress[i] = 0;
        }
        for (int i = 0; i < availableAspects.length; i++) {
            availableAspects[i] = 0;
        }
        evolvingTicks = 0;
        scanCooldown = 0;
        if (oldStage != stage) {
            com.marrybye.thaumicyule.ThaumicYule
                .debug("Tree at {}, {}, {} advanced from stage {} to {}", xCoord, yCoord, zCoord, oldStage, stage);
            celebrateStageUp();
        }
        sync();
    }

    private void celebrateStageUp() {
        worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, "random.levelup", 1.0F, 0.8F);
        YuleSounds.playAt(worldObj, xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, YuleSounds.TREE_LEVELUP, 1.1F, 1.0F);
        worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, "fireworks.launch", 1.0F, 1.0F);
        float height = TREE_HEIGHTS[stage];
        for (int i = 0; i < 48; i++) {
            double angle = (Math.PI * 2.0D * i) / 48.0D;
            double radius = 0.6D + Math.random() * Math.max(1.0D, height * 0.18D);
            double px = xCoord + 0.5D + Math.cos(angle) * radius;
            double pz = zCoord + 0.5D + Math.sin(angle) * radius;
            double py = yCoord + 0.8D + Math.random() * height;
            YuleParticles.spawn(worldObj, "fireworksSpark", px, py, pz, 0.0D, 0.04D, 0.0D);
            if (i % 3 == 0) {
                YuleParticles.spawn(worldObj, "snowshovel", px, py, pz, 0.0D, 0.02D, 0.0D);
            }
        }
        ChatComponentTranslation stageName = new ChatComponentTranslation("gui.thaumicyule.tree.stage." + stage);
        for (Object entry : worldObj.playerEntities) {
            if (!(entry instanceof EntityPlayer)) {
                continue;
            }
            EntityPlayer player = (EntityPlayer) entry;
            if (player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 40.0D * 40.0D) {
                player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.tree.stageup", stageName));
            }
        }
    }

    /** True once the tree has a level or treats worth storing; fresh trees drop as plain stackable items. */
    public boolean hasProgress() {
        if (stage > 0) {
            return true;
        }
        for (int progress : treatProgress) {
            if (progress > 0) {
                return true;
            }
        }
        return false;
    }

    /** Serialises tree level/progress into a dropped tree item tag (ornaments still drop separately). */
    public void writeItemTag(NBTTagCompound tag) {
        tag.setInteger("TreeStage", stage);
        for (int i = 0; i < treatProgress.length; i++) {
            tag.setInteger("TreeTreat" + i, treatProgress[i]);
        }
    }

    /** Restores stored tree level/progress when a dropped tree item is placed back into the world. */
    public void applyItemTag(NBTTagCompound tag) {
        if (tag == null) {
            return;
        }
        if (tag.hasKey("TreeStage")) {
            stage = Math.max(0, Math.min(MAX_STAGE, tag.getInteger("TreeStage")));
        }
        for (int i = 0; i < treatProgress.length; i++) {
            int stored = tag.getInteger("TreeTreat" + i);
            treatProgress[i] = stage >= MAX_STAGE ? 0 : Math.max(0, Math.min(stored, getTreatRequirement(i)));
        }
        evolvingTicks = 0;
        scanCooldown = 0;
        sync();
    }

    /** Admin command helper: jump to a stage and refresh visuals and progression state. */
    public void setStageForCommand(int newStage) {
        int clamped = Math.max(0, Math.min(MAX_STAGE, newStage));
        stage = clamped;
        for (int i = 0; i < treatProgress.length; i++) {
            treatProgress[i] = 0;
        }
        for (int i = 0; i < availableAspects.length; i++) {
            availableAspects[i] = 0;
        }
        evolvingTicks = 0;
        scanCooldown = 0;
        sync();
    }

    /** Admin command helper: complete the current stage immediately (treats and evolution) for testing. */
    public void completeCurrentStageForCommand() {
        if (stage >= MAX_STAGE) {
            return;
        }
        for (YuleTreatType type : YuleTreatType.values()) {
            treatProgress[type.ordinal()] = getTreatRequirement(type);
        }
        evolvingTicks = 0;
        advanceStage();
    }

    private void sendChat(EntityPlayer player, String key, Object... args) {
        if (player != null) {
            player.addChatMessage(new ChatComponentTranslation(key, args));
        }
    }

    public void sync() {
        if (worldObj != null && !worldObj.isRemote) {
            YuleSyncHelper.sync(this);
            worldObj.updateLightByType(EnumSkyBlock.Block, xCoord, yCoord, zCoord);
        }
    }

    // ---- IInventory: hanging decoration and cosmetic customization slots ----

    @Override
    public int getSizeInventory() {
        return ornaments.length;
    }

    @Override
    public ItemStack getStackInSlot(int index) {
        return index >= 0 && index < ornaments.length ? ornaments[index] : null;
    }

    @Override
    public ItemStack decrStackSize(int index, int amount) {
        if (index < 0 || index >= ornaments.length || ornaments[index] == null) {
            return null;
        }
        ItemStack stack = ornaments[index];
        if (stack.stackSize <= amount) {
            ornaments[index] = null;
        } else {
            ItemStack split = stack.splitStack(amount);
            if (split.stackSize <= 0) {
                split = null;
            }
            stack = split;
        }
        onOrnamentChanged();
        return stack;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int index) {
        if (index < 0 || index >= ornaments.length) {
            return null;
        }
        ItemStack stack = ornaments[index];
        ornaments[index] = null;
        return stack;
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        if (index < 0 || index >= ornaments.length) {
            return;
        }
        if (stack != null && stack.stackSize > getInventoryStackLimit()) {
            stack.stackSize = getInventoryStackLimit();
        }
        ornaments[index] = stack;
        onOrnamentChanged();
        if (worldObj != null && !worldObj.isRemote) {
            YuleHangingVariant variant = getOrnamentVariant(index);
            if (variant != null) {
                YuleHangingCategory category = variant.getCategory();
                float pitch = 0.9F + (variant.getTier() - 1) * 0.08F + category.ordinal() * 0.035F;
                YuleSounds.playAt(
                    worldObj,
                    xCoord + 0.5D,
                    yCoord + Math.min(6.0D, TREE_HEIGHTS[stage] * 0.45D),
                    zCoord + 0.5D,
                    YuleSounds.ORNAMENT_CHIME,
                    0.85F,
                    pitch);
            } else if (index == YuleTreeSlots.TRUNK_GARLAND_SLOT) {
                YuleHangingVariant trunkVariant = getTrunkGarlandVariant();
                if (trunkVariant != null) {
                    float pitch = 1.05F + (trunkVariant.getTier() - 1) * 0.08F
                        + trunkVariant.getCategory()
                            .ordinal() * 0.035F;
                    YuleSounds.playAt(
                        worldObj,
                        xCoord + 0.5D,
                        yCoord + Math.min(5.0D, TREE_HEIGHTS[stage] * 0.35D),
                        zCoord + 0.5D,
                        YuleSounds.ORNAMENT_CHIME,
                        0.85F,
                        pitch);
                }
            } else if (index == YuleTreeSlots.PAINT_SLOT && stack != null
                && YulePaintRegistry.byItemStack(stack) != null) {
                    YuleSounds.playAt(
                        worldObj,
                        xCoord + 0.5D,
                        yCoord + Math.min(5.0D, TREE_HEIGHTS[stage] * 0.4D),
                        zCoord + 0.5D,
                        YuleSounds.SPARKLE,
                        0.75F,
                        1.1F);
                } else if (index == YuleTreeSlots.TRUNK_PAINT_SLOT && stack != null
                    && YuleTrunkPaintRegistry.byItemStack(stack) != null) {
                        YuleSounds.playAt(
                            worldObj,
                            xCoord + 0.5D,
                            yCoord + Math.min(4.0D, TREE_HEIGHTS[stage] * 0.25D),
                            zCoord + 0.5D,
                            YuleSounds.SPARKLE,
                            0.75F,
                            0.95F);
                    } else if (index == YuleTreeSlots.STAND_SLOT && stack != null
                        && YuleStandRegistry.byItemStack(stack) != null) {
                            worldObj
                                .playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, "step.wood", 0.8F, 1.0F);
                        } else if (index == YuleTreeSlots.AURA_SLOT && stack != null
                            && YuleAuraRegistry.byItemStack(stack) != null) {
                                YuleSounds.playAt(
                                    worldObj,
                                    xCoord + 0.5D,
                                    yCoord + Math.min(6.0D, TREE_HEIGHTS[stage] * 0.5D),
                                    zCoord + 0.5D,
                                    YuleSounds.SPARKLE,
                                    0.8F,
                                    1.0F);
                            }
        }
    }

    private void onOrnamentChanged() {
        if (worldObj != null && !worldObj.isRemote) {
            sync();
        }
    }

    @Override
    public String getInventoryName() {
        return "container.thaumicyule.yule_tree";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return YuleTreeSlots.isValidForSlot(stage, index, stack);
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        if (worldObj == null || worldObj.getTileEntity(xCoord, yCoord, zCoord) != this) {
            return false;
        }
        if (!YuleAccess.canAccessTree(worldObj, this, player)) {
            return false;
        }
        return player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 144.0D;
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        return ALL_SLOTS;
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        return isItemValidForSlot(slot, stack);
    }

    /** Hoppers and pipes cannot strip a tree in a private region. */
    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return extractionGuard.canExtract(this);
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        stage = Math.max(0, Math.min(MAX_STAGE, tag.getInteger("Stage")));
        for (int i = 0; i < treatProgress.length; i++) {
            int stored = tag.getInteger("Treat" + i);
            treatProgress[i] = stage >= MAX_STAGE ? 0 : Math.max(0, Math.min(stored, getTreatRequirement(i)));
        }
        jarsFound = tag.getInteger("Jars");
        voidJarsFound = tag.getInteger("VoidJars");
        for (int i = 0; i < availableAspects.length; i++) {
            availableAspects[i] = Math.max(0, tag.getInteger("Avail" + i));
        }
        evolvingTicks = Math.max(0, Math.min(EVOLUTION_DURATION_TICKS, tag.getInteger("EvolvingTicks")));
        for (int i = 0; i < ornaments.length; i++) {
            String key = "Ornament" + i;
            ornaments[i] = tag.hasKey(key) ? ItemStack.loadItemStackFromNBT(tag.getCompoundTag(key)) : null;
        }
        scanCooldown = 0;
        if (worldObj != null) {
            YuleTreeCollision.register(worldObj, xCoord, yCoord, zCoord);
            if (worldObj.isRemote) {
                refreshGlowState(true);
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("Stage", stage);
        for (int i = 0; i < treatProgress.length; i++) {
            tag.setInteger("Treat" + i, treatProgress[i]);
        }
        tag.setInteger("Jars", jarsFound);
        tag.setInteger("VoidJars", voidJarsFound);
        for (int i = 0; i < availableAspects.length; i++) {
            tag.setInteger("Avail" + i, availableAspects[i]);
        }
        tag.setInteger("EvolvingTicks", evolvingTicks);
        for (int i = 0; i < ornaments.length; i++) {
            if (ornaments[i] != null) {
                NBTTagCompound itemTag = new NBTTagCompound();
                ornaments[i].writeToNBT(itemTag);
                tag.setTag("Ornament" + i, itemTag);
            }
        }
    }

    @Override
    public void validate() {
        super.validate();
        if (worldObj != null) {
            YuleTreeCollision.register(worldObj, xCoord, yCoord, zCoord);
            if (worldObj.isRemote) {
                refreshGlowState(false);
            }
        }
    }

    @Override
    public void invalidate() {
        if (worldObj != null) {
            YuleTreeCollision.unregister(worldObj, xCoord, yCoord, zCoord);
            YuleTreeGlow.remove(worldObj, xCoord, yCoord, zCoord);
        }
        super.invalidate();
    }

    @Override
    public void onChunkUnload() {
        if (worldObj != null) {
            YuleTreeCollision.unregister(worldObj, xCoord, yCoord, zCoord);
            YuleTreeGlow.remove(worldObj, xCoord, yCoord, zCoord);
        }
        super.onChunkUnload();
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        int clamped = Math.max(0, Math.min(MAX_STAGE, stage));
        double height = TREE_HEIGHTS[clamped];
        // Wide enough for the largest aura patterns (galaxy/meteor rings extend well outside the canopy).
        double radius = Math.max(5.0D, height * 0.6D + 3.0D);
        return AxisAlignedBB.getBoundingBox(
            xCoord - radius,
            yCoord - 1.0D,
            zCoord - radius,
            xCoord + 1.0D + radius,
            yCoord + height + 6.0D,
            zCoord + 1.0D + radius);
    }
}
