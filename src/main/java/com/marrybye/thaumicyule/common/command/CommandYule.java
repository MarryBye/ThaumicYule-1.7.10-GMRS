package com.marrybye.thaumicyule.common.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.block.BlockYuleDecor;
import com.marrybye.thaumicyule.common.block.BlockYuleDecorFestive;
import com.marrybye.thaumicyule.common.block.BlockYulePlanner;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.game.YuleDishes;
import com.marrybye.thaumicyule.common.game.YuleEffect;
import com.marrybye.thaumicyule.common.game.YuleHangingCategory;
import com.marrybye.thaumicyule.common.game.YuleHangingRegistry;
import com.marrybye.thaumicyule.common.game.YuleLoot;
import com.marrybye.thaumicyule.common.game.YulePassive;
import com.marrybye.thaumicyule.common.item.ItemYuleTreat;
import com.marrybye.thaumicyule.common.item.ModItems;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

import thaumcraft.api.aspects.Aspect;

/**
 * Testing/debug helper: /yuletide kit, tree, planner, mailbox, table and regions subcommands. Every target command
 * works on the nearest matching object OR on optional trailing coordinates x y z, and access checks apply to private
 * regions just like normal interaction.
 */
public class CommandYule extends CommandBase {

    private static final double NEAREST_RANGE = 64.0D;

    @Override
    public String getCommandName() {
        return "yuletide";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "commands.thaumicyule.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    /** Operators only; the owner of a singleplayer world may also use it without enabling cheats. */
    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        MinecraftServer server = MinecraftServer.getServer();
        if (server != null && server.isSinglePlayer()
            && sender instanceof EntityPlayer
            && sender.getCommandSenderName()
                .equalsIgnoreCase(server.getServerOwner())) {
            return true;
        }
        return super.canCommandSenderUseCommand(sender);
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (!(sender instanceof EntityPlayer)) {
            sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.playeronly"));
            return;
        }
        EntityPlayer player = (EntityPlayer) sender;
        if (!Config.enabled) {
            YuleAccess.sendDisabled(player);
            return;
        }
        if (args.length == 0 || "help".equalsIgnoreCase(args[0])) {
            sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
            return;
        }
        String group = args[0].toLowerCase();
        if ("kit".equals(group)) {
            giveKit(player);
            sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.kit"));
            return;
        }
        if ("regions".equals(group)) {
            listRegions(sender, player);
            return;
        }
        if ("tree".equals(group) && args.length >= 2) {
            String sub = args[1].toLowerCase();
            int required = 2;
            int[] coords = trailingCoords(args, required);
            if (args.length != required && coords == null) {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
                return;
            }
            TileEntityYuleTree tree = resolveTarget(player, TileEntityYuleTree.class, coords);
            if (tree == null) {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.notfound"));
                return;
            }
            if (!YuleAccess.canAccessTree(player.worldObj, tree, player)) {
                YuleAccess.sendDenied(player);
                return;
            }
            if ("feed".equalsIgnoreCase(sub)) {
                if (tree.getStage() >= TileEntityYuleTree.MAX_STAGE) {
                    sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.tree.max"));
                    return;
                }
                tree.completeCurrentStageForCommand();
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.tree.fed", tree.getStage()));
            } else if ("info".equalsIgnoreCase(sub)) {
                sendTreeInfo(sender, tree);
            } else if ("gift".equalsIgnoreCase(sub)) {
                TileEntityYulePlanner planner = YuleAccess.findPlannerForTree(player.worldObj, tree);
                if (planner == null) {
                    sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.planner.notfound"));
                    return;
                }
                planner.refreshRegionNow();
                int spawned = planner.spawnGiftBlocks(1);
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.planner.gift", spawned));
            } else if ("reset".equalsIgnoreCase(sub)) {
                tree.setStageForCommand(0);
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.tree.stage", tree.getStage()));
            } else {
                try {
                    int stage = Integer.parseInt(sub);
                    tree.setStageForCommand(stage);
                    sender.addChatMessage(
                        new ChatComponentTranslation("commands.thaumicyule.tree.stage", tree.getStage()));
                } catch (NumberFormatException e) {
                    sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
                }
            }
            return;
        }
        if ("planner".equals(group) && args.length >= 2) {
            String sub = args[1].toLowerCase();
            int required;
            if ("level".equals(sub)) {
                required = 4;
            } else if ("effect".equals(sub) || "passive".equals(sub)) {
                required = 3;
            } else if ("private".equals(sub)) {
                required = 3;
            } else if ("access".equals(sub)) {
                if (args.length >= 3 && ("add".equalsIgnoreCase(args[2]) || "remove".equalsIgnoreCase(args[2]))) {
                    required = 4;
                } else {
                    required = 3;
                }
            } else {
                required = 2;
            }
            int[] coords = trailingCoords(args, required);
            if (args.length != required && coords == null) {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
                return;
            }
            TileEntityYulePlanner planner = resolveTarget(player, TileEntityYulePlanner.class, coords);
            if (planner == null) {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.notfound"));
                return;
            }
            planner.ensureOwner(player);
            if (!YuleAccess.canAccessPlanner(planner, player)) {
                YuleAccess.sendDenied(player);
                return;
            }
            if ("info".equalsIgnoreCase(sub)) {
                sendPlannerInfo(sender, planner);
            } else if ("gift".equalsIgnoreCase(sub)) {
                planner.refreshRegionNow();
                int spawned = planner.spawnGiftBlocks(1);
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.planner.gift", spawned));
            } else if ("effect".equalsIgnoreCase(sub)) {
                try {
                    int index = Integer.parseInt(args[2]);
                    YuleEffect effect = YuleEffect.byIndex(index);
                    if (effect == null) {
                        sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
                        return;
                    }
                    planner.toggleEffect(index);
                    sender.addChatMessage(
                        new ChatComponentTranslation(
                            "commands.thaumicyule.planner.effect",
                            new ChatComponentTranslation(effect.getNameKey()),
                            planner.isEffectSelected(effect) ? "+" : "-"));
                } catch (NumberFormatException e) {
                    sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
                }
            } else if ("level".equalsIgnoreCase(sub)) {
                try {
                    int index = Integer.parseInt(args[2]);
                    YuleEffect effect = YuleEffect.byIndex(index);
                    if (effect == null) {
                        sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
                        return;
                    }
                    int delta = ("up".equalsIgnoreCase(args[3]) || "+".equals(args[3])) ? 1
                        : ("down".equalsIgnoreCase(args[3]) || "-".equals(args[3])) ? -1 : 0;
                    if (delta == 0) {
                        sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
                        return;
                    }
                    planner.changeEffectLevel(index, delta);
                    sender.addChatMessage(
                        new ChatComponentTranslation(
                            "commands.thaumicyule.planner.effect.level",
                            new ChatComponentTranslation(effect.getNameKey()),
                            planner.getEffectDisplayLevel(effect)));
                } catch (NumberFormatException e) {
                    sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
                }
            } else if ("passive".equalsIgnoreCase(sub)) {
                try {
                    int index = Integer.parseInt(args[2]);
                    YulePassive passive = YulePassive.byIndex(index);
                    if (passive == null) {
                        sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
                        return;
                    }
                    planner.togglePassive(index);
                    sender.addChatMessage(
                        new ChatComponentTranslation(
                            "commands.thaumicyule.planner.passive",
                            new ChatComponentTranslation(passive.getNameKey()),
                            planner.isPassiveEnabled(passive) ? "+" : "-"));
                } catch (NumberFormatException e) {
                    sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
                }
            } else if ("private".equalsIgnoreCase(sub)) {
                if (!planner.canManageAccess(player)) {
                    YuleAccess.sendDenied(player);
                    return;
                }
                String mode = args[2].toLowerCase();
                boolean value;
                if ("on".equals(mode) || "true".equals(mode)) {
                    value = true;
                } else if ("off".equals(mode) || "false".equals(mode)) {
                    value = false;
                } else if ("toggle".equals(mode)) {
                    value = !planner.isPrivateAccess();
                } else {
                    sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
                    return;
                }
                planner.setPrivateAccessForCommand(value);
                sender.addChatMessage(
                    new ChatComponentTranslation(
                        "commands.thaumicyule.planner.private",
                        new ChatComponentTranslation(
                            planner.isPrivateAccess() ? "gui.thaumicyule.planner.access.private"
                                : "gui.thaumicyule.planner.access.public")));
            } else if ("access".equalsIgnoreCase(sub)) {
                String action = args[2].toLowerCase();
                if ("list".equalsIgnoreCase(action)) {
                    sendAccessInfo(sender, planner);
                } else if ("add".equalsIgnoreCase(action) || "remove".equalsIgnoreCase(action)) {
                    if (!planner.canManageAccess(player)) {
                        YuleAccess.sendDenied(player);
                        return;
                    }
                    String name = args[3];
                    if ("add".equalsIgnoreCase(action)) {
                        boolean added = planner.addAllowedPlayerForCommand(name);
                        sender.addChatMessage(
                            new ChatComponentTranslation(
                                added ? "commands.thaumicyule.planner.access.added"
                                    : "commands.thaumicyule.planner.access.failed",
                                name));
                    } else {
                        boolean removed = planner.removeAllowedPlayerForCommand(name);
                        sender.addChatMessage(
                            new ChatComponentTranslation(
                                removed ? "commands.thaumicyule.planner.access.removed"
                                    : "commands.thaumicyule.planner.access.failed",
                                name));
                    }
                } else if ("clear".equalsIgnoreCase(action)) {
                    if (!planner.canManageAccess(player)) {
                        YuleAccess.sendDenied(player);
                        return;
                    }
                    planner.clearAllowedPlayersForCommand();
                    sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.planner.access.cleared"));
                } else {
                    sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
                }
            } else {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
            }
            return;
        }
        if ("mailbox".equals(group) && args.length >= 2) {
            int required = 2;
            int[] coords = trailingCoords(args, required);
            if (args.length != required && coords == null) {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
                return;
            }
            TileEntityYuleMailbox mailbox = resolveTarget(player, TileEntityYuleMailbox.class, coords);
            if (mailbox == null) {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.notfound"));
                return;
            }
            if (!YuleAccess.canAccessAt(
                player.worldObj,
                mailbox.xCoord + 0.5D,
                mailbox.yCoord + 0.5D,
                mailbox.zCoord + 0.5D,
                player)) {
                YuleAccess.sendDenied(player);
                return;
            }
            mailbox.syncFromShared();
            String sub = args[1].toLowerCase();
            if ("ready".equalsIgnoreCase(sub)) {
                mailbox.makeGiftReadyForCommand();
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.mailbox.ready"));
            } else if ("info".equalsIgnoreCase(sub)) {
                sendMailboxInfo(sender, mailbox);
            } else if ("reset".equalsIgnoreCase(sub)) {
                mailbox.resetForCommand();
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.mailbox.reset"));
            } else {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
            }
            return;
        }
        if ("table".equals(group) && args.length >= 2) {
            int required = 2;
            int[] coords = trailingCoords(args, required);
            if (args.length != required && coords == null) {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
                return;
            }
            TileEntityYuleTable table = resolveTarget(player, TileEntityYuleTable.class, coords);
            if (table == null) {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.notfound"));
                return;
            }
            if (!YuleAccess
                .canAccessAt(player.worldObj, table.xCoord + 0.5D, table.yCoord + 0.5D, table.zCoord + 0.5D, player)) {
                YuleAccess.sendDenied(player);
                return;
            }
            String sub = args[1].toLowerCase();
            if ("fill".equalsIgnoreCase(sub)) {
                if (table.fillForCommand()) {
                    sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.table.filled"));
                } else {
                    sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.table.needstructure"));
                }
            } else if ("clear".equalsIgnoreCase(sub)) {
                if (table.clearForCommand()) {
                    sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.table.cleared"));
                } else {
                    sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.table.needstructure"));
                }
            } else if ("info".equalsIgnoreCase(sub)) {
                if (!table.isStructureComplete()) {
                    sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.table.needstructure"));
                } else {
                    TileEntityYuleTable origin = table.resolveOriginTile();
                    int delivered = 0;
                    int needed = 0;
                    for (int i = 0; i < YuleDishes.COUNT; i++) {
                        needed += YuleDishes.getRequirement(i);
                        if (origin != null) {
                            delivered += Math.min(origin.getDelivered(i), YuleDishes.getRequirement(i));
                        }
                    }
                    boolean active = origin != null && origin.isActiveState();
                    sender.addChatMessage(
                        new ChatComponentTranslation(
                            "commands.thaumicyule.table.info",
                            delivered,
                            needed,
                            new ChatComponentTranslation(
                                active ? "commands.thaumicyule.active" : "commands.thaumicyule.inactive")));
                }
            } else {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
            }
            return;
        }
        sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
    }

    /** Returns trailing x y z only when the argument length matches required + 3 and all three parse as ints. */
    private static int[] trailingCoords(String[] args, int required) {
        if (args.length != required + 3) {
            return null;
        }
        try {
            return new int[] { Integer.parseInt(args[required]), Integer.parseInt(args[required + 1]),
                Integer.parseInt(args[required + 2]) };
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static <T extends TileEntity> T resolveTarget(EntityPlayer player, Class<T> type, int[] coords) {
        if (coords != null) {
            // Never load or generate chunks for coordinates typed into the command.
            if (!player.worldObj.blockExists(coords[0], coords[1], coords[2])) {
                return null;
            }
            TileEntity tile = player.worldObj.getTileEntity(coords[0], coords[1], coords[2]);
            if (type.isInstance(tile)) {
                return type.cast(tile);
            }
            if (type == TileEntityYulePlanner.class) {
                TileEntityYulePlanner planner = BlockYulePlanner
                    .getMasterPlanner(player.worldObj, coords[0], coords[1], coords[2]);
                if (planner != null) {
                    return type.cast(planner);
                }
            }
            return null;
        }
        return findNearest(player, type);
    }

    private static void listRegions(ICommandSender sender, EntityPlayer player) {
        final World world = player.worldObj;
        List<TileEntityYulePlanner> planners = new ArrayList<TileEntityYulePlanner>();
        List<Object> tiles;
        try {
            tiles = new ArrayList<Object>(world.loadedTileEntityList);
        } catch (RuntimeException e) {
            tiles = new ArrayList<Object>();
        }
        for (int i = 0; i < tiles.size(); i++) {
            Object entry = tiles.get(i);
            if (!(entry instanceof TileEntityYulePlanner)) {
                continue;
            }
            TileEntityYulePlanner planner = (TileEntityYulePlanner) entry;
            if (planner.getWorldObj() == world) {
                planners.add(planner);
            }
        }
        Collections.sort(planners, new Comparator<TileEntityYulePlanner>() {

            @Override
            public int compare(TileEntityYulePlanner a, TileEntityYulePlanner b) {
                double da = a.getDistanceFrom(player.posX, player.posY, player.posZ);
                double db = b.getDistanceFrom(player.posX, player.posY, player.posZ);
                return Double.compare(da, db);
            }
        });
        sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.regions.header", planners.size()));
        for (int i = 0; i < planners.size(); i++) {
            TileEntityYulePlanner planner = planners.get(i);
            String owner = planner.getOwner()
                .isEmpty() ? "-" : planner.getOwner();
            String tree = planner.hasTree() ? planner.getTreeX() + "," + planner.getTreeY() + "," + planner.getTreeZ()
                : "-";
            sender.addChatMessage(
                new ChatComponentTranslation(
                    "commands.thaumicyule.regions.entry",
                    i + 1,
                    planner.xCoord,
                    planner.yCoord,
                    planner.zCoord,
                    planner.isRegionActive() ? planner.getMoodLevel() : 0,
                    owner,
                    new ChatComponentTranslation(
                        planner.isPrivateAccess() ? "gui.thaumicyule.planner.access.private"
                            : "gui.thaumicyule.planner.access.public"),
                    tree));
        }
    }

    private static void sendTreeInfo(ICommandSender sender, TileEntityYuleTree tree) {
        int stage = tree.getStage();
        sender.addChatMessage(
            new ChatComponentTranslation(
                "commands.thaumicyule.tree.info",
                stage,
                new ChatComponentTranslation("gui.thaumicyule.tree.stage." + stage),
                tree.getJarsFound(),
                tree.getTreeMoodPoints(),
                tree.getOrnamentMoodPoints()));
        if (stage >= TileEntityYuleTree.MAX_STAGE) {
            sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.tree.awakened"));
            return;
        }
        sender.addChatMessage(
            new ChatComponentTranslation(
                "commands.thaumicyule.tree.treats",
                tree.getTreatProgress(0),
                tree.getTreatRequirement(0),
                tree.getTreatProgress(1),
                tree.getTreatRequirement(1),
                tree.getTreatProgress(2),
                tree.getTreatRequirement(2)));
        int count = TileEntityYuleTree.getRequiredAspectCount(stage);
        for (int i = 0; i < count; i++) {
            Aspect aspect = TileEntityYuleTree.getRequiredAspect(stage, i);
            String name = aspect.getName();
            if (name == null || name.isEmpty()) {
                name = aspect.getTag();
            }
            sender.addChatMessage(
                new ChatComponentTranslation(
                    "commands.thaumicyule.tree.aspect",
                    name,
                    tree.getAvailableAspect(i),
                    TileEntityYuleTree.getRequiredAmount(stage, i)));
        }
    }

    private static void sendPlannerInfo(ICommandSender sender, TileEntityYulePlanner planner) {
        sender.addChatMessage(
            new ChatComponentTranslation(
                "commands.thaumicyule.planner.info",
                planner.isRegionActive() ? planner.getMoodLevel() : 0,
                planner.getMoodPoints(),
                planner.getPointsToNext(),
                planner.getRegionHalfExtent() * 2 + 1,
                planner.getGiftsCount(),
                planner.getGiftsMax()));
        sender.addChatMessage(
            new ChatComponentTranslation(
                "commands.thaumicyule.planner.breakdown",
                planner.getTreeStage(),
                planner.getTreePoints(),
                planner.getOrnamentPoints(),
                planner.getTableCount(),
                planner.getTablePoints(),
                planner.getDecorationCount(),
                planner.getDecorationPoints(),
                planner.getSnowCount(),
                planner.getSnowPoints()));
        sender.addChatMessage(
            new ChatComponentTranslation(
                "commands.thaumicyule.planner.effects",
                planner.getSelectedEffectCount(),
                planner.getMaxSelectedEffects(),
                planner.getSpentEffectPoints(),
                planner.getTotalEffectPoints()));
        sender.addChatMessage(
            new ChatComponentTranslation(
                "commands.thaumicyule.planner.info.access",
                planner.getOwner()
                    .isEmpty() ? "-" : planner.getOwner(),
                new ChatComponentTranslation(
                    planner.isPrivateAccess() ? "gui.thaumicyule.planner.access.private"
                        : "gui.thaumicyule.planner.access.public"),
                planner.getAllowedPlayers()
                    .size()));
    }

    private static void sendAccessInfo(ICommandSender sender, TileEntityYulePlanner planner) {
        StringBuilder allowed = new StringBuilder();
        List<String> names = planner.getAllowedPlayers();
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) {
                allowed.append(", ");
            }
            allowed.append(names.get(i));
        }
        sender.addChatMessage(
            new ChatComponentTranslation(
                "commands.thaumicyule.planner.access.list",
                planner.getOwner()
                    .isEmpty() ? "-" : planner.getOwner(),
                new ChatComponentTranslation(
                    planner.isPrivateAccess() ? "gui.thaumicyule.planner.access.private"
                        : "gui.thaumicyule.planner.access.public"),
                allowed.length() == 0 ? "-" : allowed.toString()));
    }

    private static void sendMailboxInfo(ICommandSender sender, TileEntityYuleMailbox mailbox) {
        sender.addChatMessage(
            new ChatComponentTranslation(
                "commands.thaumicyule.mailbox.info",
                mailbox.getFestivalLevel(),
                mailbox.getIntervalMillis() / 60000L));
        sender.addChatMessage(
            new ChatComponentTranslation(
                "commands.thaumicyule.mailbox.shared",
                describeMailGroup(mailbox.getSharedGroupKey())));
        if (mailbox.hasPendingGift()) {
            sender.addChatMessage(
                new ChatComponentTranslation(
                    "commands.thaumicyule.mailbox.info.pending",
                    new ChatComponentTranslation(
                        mailbox.getPendingRarity()
                            .getNameKey()),
                    YuleLoot.displayNameWithCount(mailbox.getPendingGift())));
            return;
        }
        long remaining = Math.max(0L, mailbox.getNextGiftAt() - System.currentTimeMillis());
        sender.addChatMessage(
            new ChatComponentTranslation("commands.thaumicyule.mailbox.info.next", formatTime(remaining)));
    }

    private static ChatComponentTranslation describeMailGroup(String key) {
        if (key == null || "G".equals(key)) {
            return new ChatComponentTranslation("commands.thaumicyule.mailbox.shared.global");
        }
        String[] parts = key.split(":");
        if (parts.length == 4) {
            return new ChatComponentTranslation(
                "commands.thaumicyule.mailbox.shared.planner",
                parts[1],
                parts[2],
                parts[3]);
        }
        return new ChatComponentTranslation(key);
    }

    private static String formatTime(long millis) {
        long totalSeconds = Math.max(0L, millis / 1000L);
        long hours = totalSeconds / 3600L;
        long minutes = (totalSeconds % 3600L) / 60L;
        long seconds = totalSeconds % 60L;
        if (hours > 0L) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%02d:%02d", minutes, seconds);
    }

    private static void giveKit(EntityPlayer player) {
        List<ItemStack> kit = new ArrayList<ItemStack>();
        kit.add(new ItemStack(ModBlocks.yuleTree));
        kit.add(new ItemStack(ModBlocks.yuleMailbox));
        kit.add(new ItemStack(ModBlocks.yulePlanner));
        kit.add(new ItemStack(ModBlocks.yuleTable, 4));
        kit.add(new ItemStack(ModBlocks.yuleGift));
        for (int i = 0; i < BlockYuleDecor.NAMES.length; i++) {
            kit.add(new ItemStack(ModBlocks.yuleDecor, 1, i));
        }
        for (int i = 0; i < BlockYuleDecorFestive.NAMES.length; i++) {
            kit.add(new ItemStack(ModBlocks.yuleDecorFestive, 1, i));
        }
        for (int i = 0; i < com.marrybye.thaumicyule.common.block.BlockYuleDecorCozy.NAMES.length; i++) {
            kit.add(new ItemStack(ModBlocks.yuleDecorCozy, 1, i));
        }
        for (int i = 0; i < com.marrybye.thaumicyule.common.block.BlockYuleDecorExtra.NAMES.length; i++) {
            kit.add(new ItemStack(ModBlocks.yuleDecorExtra, 4, i));
        }
        for (int i = 0; i < com.marrybye.thaumicyule.common.block.BlockYuleFurniture.NAMES.length; i++) {
            kit.add(new ItemStack(ModBlocks.yuleFurniture, 2, i));
        }
        for (int i = 0; i < com.marrybye.thaumicyule.common.block.BlockYuleCrate.NAMES.length; i++) {
            kit.add(new ItemStack(ModBlocks.yuleCrate, 2, i));
        }
        for (int i = 0; i < com.marrybye.thaumicyule.common.block.BlockYuleKitchen.NAMES.length; i++) {
            kit.add(new ItemStack(ModBlocks.yuleKitchen, 2, i));
        }
        for (int i = 0; i < com.marrybye.thaumicyule.common.block.BlockYuleWallCabinet.NAMES.length; i++) {
            kit.add(new ItemStack(ModBlocks.yuleWallCabinet, 2, i));
        }
        kit.add(new ItemStack(ModItems.frozenStar, 64));
        kit.add(new ItemStack(ModItems.naughtyCoal, 4));
        kit.add(new ItemStack(ModItems.magicMandarin, 16));
        kit.add(new ItemStack(ModItems.mulledWine, 16));
        kit.add(new ItemStack(ModItems.mageOlivier, 16));
        kit.add(new ItemStack(ModItems.iceGingerbread, 16));
        kit.add(new ItemStack(ModItems.yuleCake, 16));
        kit.add(new ItemStack(ModItems.yuleGoose, 16));
        kit.add(new ItemStack(ModItems.glazedHam, 16));
        kit.add(new ItemStack(ModItems.starCookies, 16));
        kit.add(new ItemStack(ModItems.snowberryPunch, 16));
        for (int i = 0; i < ItemYuleTreat.getVariantCount(); i++) {
            kit.add(new ItemStack(ModItems.yuleTreat, 6, i));
        }
        kit.add(new ItemStack(ModItems.yuleStarTreat, 4));
        kit.add(new ItemStack(ModItems.giftFinder));
        for (YuleHangingCategory category : YuleHangingCategory.values()) {
            int count = YuleHangingRegistry.getVariantCount(category);
            for (int i = 0; i < count; i++) {
                kit.add(new ItemStack(YuleHangingRegistry.getItem(category), 1, i));
            }
        }
        for (int i = 0; i < com.marrybye.thaumicyule.common.game.YulePaintRegistry.getCount(); i++) {
            kit.add(new ItemStack(ModItems.yulePaint, 1, i));
        }
        for (int i = 0; i < com.marrybye.thaumicyule.common.game.YuleStandRegistry.getCount(); i++) {
            kit.add(new ItemStack(ModItems.yuleStand, 1, i));
        }
        for (int i = 0; i < com.marrybye.thaumicyule.common.game.YuleTrunkPaintRegistry.getCount(); i++) {
            kit.add(new ItemStack(ModItems.yuleTrunkPaint, 1, i));
        }
        for (int i = 0; i < com.marrybye.thaumicyule.common.game.YuleAuraRegistry.getCount(); i++) {
            kit.add(new ItemStack(ModItems.yuleAura, 1, i));
        }
        for (ItemStack stack : kit) {
            if (!player.inventory.addItemStackToInventory(stack) && stack.stackSize > 0) {
                player.entityDropItem(stack, 0.5F);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends TileEntity> T findNearest(EntityPlayer player, Class<T> type) {
        World world = player.worldObj;
        T best = null;
        double bestDistance = NEAREST_RANGE * NEAREST_RANGE;
        List<Object> tiles;
        try {
            tiles = new ArrayList<Object>(world.loadedTileEntityList);
        } catch (RuntimeException e) {
            tiles = new ArrayList<Object>();
        }
        for (int i = 0; i < tiles.size(); i++) {
            Object entry = tiles.get(i);
            if (!type.isInstance(entry)) {
                continue;
            }
            TileEntity tile = (TileEntity) entry;
            if (tile.getWorldObj() != world) {
                continue;
            }
            double distance = player.getDistanceSq(tile.xCoord + 0.5D, tile.yCoord + 0.5D, tile.zCoord + 0.5D);
            if (distance <= bestDistance) {
                bestDistance = distance;
                best = type.cast(tile);
            }
        }
        return best;
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        List<String> options = new ArrayList<String>();
        if (args.length == 1) {
            options.add("tree");
            options.add("planner");
            options.add("mailbox");
            options.add("table");
            options.add("regions");
            options.add("kit");
            options.add("help");
        } else if (args.length == 2) {
            if ("tree".equalsIgnoreCase(args[0])) {
                for (int stage = 0; stage <= TileEntityYuleTree.MAX_STAGE; stage++) {
                    options.add(String.valueOf(stage));
                }
                options.add("feed");
                options.add("info");
                options.add("gift");
                options.add("reset");
            } else if ("planner".equalsIgnoreCase(args[0])) {
                options.add("info");
                options.add("gift");
                options.add("effect");
                options.add("level");
                options.add("passive");
                options.add("private");
                options.add("access");
            } else if ("mailbox".equalsIgnoreCase(args[0])) {
                options.add("ready");
                options.add("info");
                options.add("reset");
            } else if ("table".equalsIgnoreCase(args[0])) {
                options.add("fill");
                options.add("clear");
                options.add("info");
            }
        } else if (args.length == 3 && "planner".equalsIgnoreCase(args[0])) {
            if ("effect".equalsIgnoreCase(args[1]) || "level".equalsIgnoreCase(args[1])) {
                for (int i = 0; i < YuleEffect.values().length; i++) {
                    options.add(String.valueOf(i));
                }
            } else if ("passive".equalsIgnoreCase(args[1])) {
                for (int i = 0; i < YulePassive.values().length; i++) {
                    options.add(String.valueOf(i));
                }
            } else if ("private".equalsIgnoreCase(args[1])) {
                options.add("on");
                options.add("off");
                options.add("toggle");
            } else if ("access".equalsIgnoreCase(args[1])) {
                options.add("list");
                options.add("add");
                options.add("remove");
                options.add("clear");
            }
        } else if (args.length == 4 && "planner".equalsIgnoreCase(args[0]) && "level".equalsIgnoreCase(args[1])) {
            options.add("up");
            options.add("down");
        }
        return options;
    }
}
