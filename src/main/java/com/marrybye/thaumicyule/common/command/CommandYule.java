package com.marrybye.thaumicyule.common.command;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.block.BlockYuleDecor;
import com.marrybye.thaumicyule.common.block.BlockYuleDecorFestive;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleDishes;
import com.marrybye.thaumicyule.common.game.YuleEffect;
import com.marrybye.thaumicyule.common.game.YuleHangingCategory;
import com.marrybye.thaumicyule.common.game.YuleHangingRegistry;
import com.marrybye.thaumicyule.common.game.YulePassive;
import com.marrybye.thaumicyule.common.item.ItemYuleTreat;
import com.marrybye.thaumicyule.common.item.ModItems;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

import thaumcraft.api.aspects.Aspect;

/** Testing/debug helper: /yuletide kit, tree, mailbox and table subcommands. */
public class CommandYule extends CommandBase {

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
        // Deliberately open: the command exists to test the mod in creative/singleplayer worlds without cheats.
        return 0;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (!(sender instanceof EntityPlayer)) {
            sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.playeronly"));
            return;
        }
        EntityPlayer player = (EntityPlayer) sender;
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
        if ("tree".equals(group) && args.length >= 2) {
            TileEntityYuleTree tree = findNearest(player, TileEntityYuleTree.class);
            if (tree == null) {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.notfound"));
                return;
            }
            String sub = args[1].toLowerCase();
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
                TileEntityYulePlanner planner = findNearest(player, TileEntityYulePlanner.class);
                if (planner == null) {
                    sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.notfound"));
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
            TileEntityYulePlanner planner = findNearest(player, TileEntityYulePlanner.class);
            if (planner == null) {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.notfound"));
                return;
            }
            String sub = args[1].toLowerCase();
            if ("info".equalsIgnoreCase(sub)) {
                sendPlannerInfo(sender, planner);
            } else if ("gift".equalsIgnoreCase(sub)) {
                planner.refreshRegionNow();
                int spawned = planner.spawnGiftBlocks(1);
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.planner.gift", spawned));
            } else if ("effect".equalsIgnoreCase(sub) && args.length >= 3) {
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
            } else if ("level".equalsIgnoreCase(sub) && args.length >= 4) {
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
            } else if ("passive".equalsIgnoreCase(sub) && args.length >= 3) {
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
            } else {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
            }
            return;
        }
        if ("mailbox".equals(group) && args.length >= 2) {
            TileEntityYuleMailbox mailbox = findNearest(player, TileEntityYuleMailbox.class);
            if (mailbox == null) {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.notfound"));
                return;
            }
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
            TileEntityYuleTable table = findNearest(player, TileEntityYuleTable.class);
            if (table == null) {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.notfound"));
                return;
            }
            String sub = args[1].toLowerCase();
            if ("fill".equalsIgnoreCase(sub)) {
                table.fillForCommand();
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.table.filled"));
            } else if ("clear".equalsIgnoreCase(sub)) {
                table.clearForCommand();
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.table.cleared"));
            } else if ("info".equalsIgnoreCase(sub)) {
                int placed = 0;
                for (int i = 0; i < YuleDishes.COUNT; i++) {
                    if (table.hasDish(i)) {
                        placed++;
                    }
                }
                sender.addChatMessage(
                    new ChatComponentTranslation(
                        "commands.thaumicyule.table.info",
                        placed,
                        YuleDishes.COUNT,
                        table.getServings()));
            } else {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
            }
            return;
        }
        sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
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
            String name = aspect.getLocalizedDescription();
            if (name == null || name.isEmpty()) {
                name = aspect.getName();
            }
            name = EnumChatFormatting.getTextWithoutFormattingCodes(name);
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
                planner.getSetTableCount(),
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
    }

    private static void sendMailboxInfo(ICommandSender sender, TileEntityYuleMailbox mailbox) {
        sender.addChatMessage(
            new ChatComponentTranslation(
                "commands.thaumicyule.mailbox.info",
                mailbox.getFestivalLevel(),
                mailbox.getIntervalMillis() / 60000L));
        if (mailbox.hasPendingGift()) {
            sender.addChatMessage(
                new ChatComponentTranslation(
                    "commands.thaumicyule.mailbox.info.pending",
                    new ChatComponentTranslation(
                        mailbox.getPendingRarity()
                            .getNameKey()),
                    mailbox.getPendingGift()
                        .getDisplayName()));
            return;
        }
        long remaining = Math.max(0L, mailbox.getNextGiftAt() - System.currentTimeMillis());
        sender.addChatMessage(
            new ChatComponentTranslation("commands.thaumicyule.mailbox.info.next", formatTime(remaining)));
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
        kit.add(new ItemStack(ModBlocks.yuleTable));
        kit.add(new ItemStack(ModBlocks.yuleGift));
        for (int i = 0; i < BlockYuleDecor.NAMES.length; i++) {
            kit.add(new ItemStack(ModBlocks.yuleDecor, 1, i));
        }
        for (int i = 0; i < BlockYuleDecorFestive.NAMES.length; i++) {
            kit.add(new ItemStack(ModBlocks.yuleDecorFestive, 1, i));
        }
        kit.add(new ItemStack(ModItems.frozenStar, 64));
        kit.add(new ItemStack(ModItems.naughtyCoal, 4));
        kit.add(new ItemStack(ModItems.magicMandarin, 16));
        kit.add(new ItemStack(ModItems.mulledWine, 8));
        kit.add(new ItemStack(ModItems.mageOlivier, 8));
        kit.add(new ItemStack(ModItems.iceGingerbread, 8));
        kit.add(new ItemStack(ModItems.yuleCake, 8));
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
        for (ItemStack stack : kit) {
            if (!player.inventory.addItemStackToInventory(stack) && stack.stackSize > 0) {
                player.entityDropItem(stack, 0.5F);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends TileEntity> T findNearest(EntityPlayer player, Class<T> type) {
        World world = player.worldObj;
        int px = (int) Math.floor(player.posX);
        int py = (int) Math.floor(player.posY);
        int pz = (int) Math.floor(player.posZ);
        T best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int dx = -16; dx <= 16; dx++) {
            for (int dy = -8; dy <= 8; dy++) {
                for (int dz = -16; dz <= 16; dz++) {
                    int x = px + dx;
                    int y = py + dy;
                    int z = pz + dz;
                    if (!world.blockExists(x, y, z)) {
                        continue;
                    }
                    TileEntity tile = world.getTileEntity(x, y, z);
                    if (type.isInstance(tile)) {
                        double distance = player.getDistanceSq(x + 0.5D, y + 0.5D, z + 0.5D);
                        if (distance < bestDistance) {
                            best = type.cast(tile);
                            bestDistance = distance;
                        }
                    }
                }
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
            options.add("kit");
            options.add("help");
        } else if (args.length == 2) {
            if ("tree".equalsIgnoreCase(args[0])) {
                options.add("0");
                options.add("1");
                options.add("2");
                options.add("3");
                options.add("4");
                options.add("5");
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
            } else if ("mailbox".equalsIgnoreCase(args[0])) {
                options.add("ready");
                options.add("info");
                options.add("reset");
            } else if ("table".equalsIgnoreCase(args[0])) {
                options.add("fill");
                options.add("clear");
                options.add("info");
            }
        } else if (args.length == 3 && "planner".equalsIgnoreCase(args[0])
            && ("effect".equalsIgnoreCase(args[1]) || "level".equalsIgnoreCase(args[1]))) {
                for (int i = 0; i < YuleEffect.values().length; i++) {
                    options.add(String.valueOf(i));
                }
            } else if (args.length == 3 && "planner".equalsIgnoreCase(args[0]) && "passive".equalsIgnoreCase(args[1])) {
                for (int i = 0; i < YulePassive.values().length; i++) {
                    options.add(String.valueOf(i));
                }
            } else if (args.length == 4 && "planner".equalsIgnoreCase(args[0]) && "level".equalsIgnoreCase(args[1])) {
                options.add("up");
                options.add("down");
            }
        return options;
    }
}
