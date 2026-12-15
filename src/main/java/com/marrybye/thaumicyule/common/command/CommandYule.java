package com.marrybye.thaumicyule.common.command;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

/** Admin test helper: /yuletide tree <0-5|feed>, mailbox ready, table fill|clear. */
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
        return 2;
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
        if ("tree".equals(group) && args.length >= 2) {
            TileEntityYuleTree tree = findNearest(player, TileEntityYuleTree.class);
            if (tree == null) {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.notfound"));
                return;
            }
            if ("feed".equalsIgnoreCase(args[1])) {
                tree.completeCurrentStageForCommand();
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.tree.fed", tree.getStage()));
            } else {
                try {
                    int stage = Integer.parseInt(args[1]);
                    tree.setStageForCommand(stage);
                    sender.addChatMessage(
                        new ChatComponentTranslation("commands.thaumicyule.tree.stage", tree.getStage()));
                } catch (NumberFormatException e) {
                    sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
                }
            }
            return;
        }
        if ("mailbox".equals(group) && args.length >= 2 && "ready".equalsIgnoreCase(args[1])) {
            TileEntityYuleMailbox mailbox = findNearest(player, TileEntityYuleMailbox.class);
            if (mailbox == null) {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.notfound"));
                return;
            }
            mailbox.makeGiftReadyForCommand();
            sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.mailbox.ready"));
            return;
        }
        if ("table".equals(group) && args.length >= 2) {
            TileEntityYuleTable table = findNearest(player, TileEntityYuleTable.class);
            if (table == null) {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.notfound"));
                return;
            }
            if ("fill".equalsIgnoreCase(args[1])) {
                table.fillForCommand();
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.table.filled"));
            } else if ("clear".equalsIgnoreCase(args[1])) {
                table.clearForCommand();
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.table.cleared"));
            } else {
                sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
            }
            return;
        }
        sender.addChatMessage(new ChatComponentTranslation("commands.thaumicyule.usage"));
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
            options.add("mailbox");
            options.add("table");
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
            } else if ("mailbox".equalsIgnoreCase(args[0])) {
                options.add("ready");
            } else if ("table".equalsIgnoreCase(args[0])) {
                options.add("fill");
                options.add("clear");
            }
        }
        return options;
    }
}
