package com.marrybye.thaumicyule.common.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.block.BlockYulePlanner;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleDecor;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

/**
 * Resolves which holiday region owns a tree, gift, mailbox or planning table and checks the planner's optional private
 * access list. Public regions (the default) allow everyone; holiday buffs always affect every player in the region
 * regardless of privacy.
 */
public final class YuleAccess {

    private YuleAccess() {}

    /** Finds the planner covering a position, preferring the planner that selected this exact tree as its tree. */
    public static TileEntityYulePlanner findPlannerForTree(World world, TileEntityYuleTree tree) {
        if (world == null || tree == null) {
            return null;
        }
        double tx = tree.xCoord + 0.5D;
        double ty = tree.yCoord + 0.5D;
        double tz = tree.zCoord + 0.5D;
        TileEntityYulePlanner best = null;
        boolean bestMatchesTree = false;
        int bestLevel = -1;
        int bestPoints = -1;
        double bestDist = Double.MAX_VALUE;
        for (TileEntityYulePlanner planner : YulePlannerRegistry.getPlanners(world)) {
            if (!YuleFestival.isInsideRegion(planner, tx, ty, tz)) {
                continue;
            }
            boolean matchesTree = planner.hasTree() && planner.getTreeX() == tree.xCoord
                && planner.getTreeY() == tree.yCoord
                && planner.getTreeZ() == tree.zCoord;
            int level = planner.getMoodLevel();
            int points = planner.getMoodPoints();
            double dx = tx - (planner.xCoord + 0.5D);
            double dz = tz - (planner.zCoord + 0.5D);
            double dist = dx * dx + dz * dz;
            boolean better = best == null || (matchesTree && !bestMatchesTree)
                || (matchesTree == bestMatchesTree && (level > bestLevel
                    || (level == bestLevel && (points > bestPoints || (points == bestPoints && dist < bestDist)))));
            if (better) {
                best = planner;
                bestMatchesTree = matchesTree;
                bestLevel = level;
                bestPoints = points;
                bestDist = dist;
            }
        }
        if (best != null) {
            return best;
        }
        return YuleFestival.findPlannerAt(world, tx, ty, tz);
    }

    public static boolean canAccessPlanner(TileEntityYulePlanner planner, EntityPlayer player) {
        return planner == null || planner.canPlayerAccess(player);
    }

    /**
     * Region access at a position. Planners are asked in placement order and the first one with an opinion decides:
     * its owner and allowed players pass, a private one refuses everybody else. A planning table placed later next to
     * somebody's private region therefore cannot take that region over.
     */
    public static boolean canAccessAt(World world, double x, double y, double z, EntityPlayer player) {
        List<TileEntityYulePlanner> covering = coveringPlanners(world, x, y, z);
        for (int i = 0; i < covering.size(); i++) {
            TileEntityYulePlanner planner = covering.get(i);
            if (player != null && planner.isAllowedPlayerName(player.getCommandSenderName())) {
                return true;
            }
            if (!planner.canPlayerAccess(player)) {
                return false;
            }
        }
        return true;
    }

    /** Whether any private region covers the position; explosions and hoppers have no player to check. */
    public static boolean isPrivateAt(World world, double x, double y, double z) {
        for (TileEntityYulePlanner planner : coveringPlanners(world, x, y, z)) {
            if (planner.isEffectivelyPrivate()) {
                return true;
            }
        }
        return false;
    }

    /** Planners covering the position, oldest first. */
    private static List<TileEntityYulePlanner> coveringPlanners(World world, double x, double y, double z) {
        List<TileEntityYulePlanner> covering = new ArrayList<TileEntityYulePlanner>();
        for (TileEntityYulePlanner planner : YulePlannerRegistry.getPlanners(world)) {
            if (YuleFestival.isInsideRegion(planner, x, y, z)) {
                covering.add(planner);
            }
        }
        if (covering.size() > 1) {
            Collections.sort(covering, new Comparator<TileEntityYulePlanner>() {

                @Override
                public int compare(TileEntityYulePlanner a, TileEntityYulePlanner b) {
                    return Long.compare(a.getPlacedAt(), b.getPlacedAt());
                }
            });
        }
        return covering;
    }

    /** Whether the player may break or open the holiday block at the position; true for every other block. */
    public static boolean canAccessBlock(World world, int x, int y, int z, EntityPlayer player) {
        Block block = world.getBlock(x, y, z);
        if (block == ModBlocks.yulePlanner) {
            return canAccessPlanner(BlockYulePlanner.getMasterPlanner(world, x, y, z), player);
        }
        if (block == ModBlocks.yuleGift) {
            return canAccessGift(world, x, y, z, player);
        }
        if (isRegionBlock(block)) {
            return canAccessAt(world, x + 0.5D, y + 0.5D, z + 0.5D, player);
        }
        // Breaking the wall would drop the planning table hanging on it.
        return canAccessPlanner(BlockYulePlanner.getPlannerOnWall(world, x, y, z), player);
    }

    /** Whether explosions must leave the block alone because it belongs to a private region. */
    public static boolean isPrivateBlock(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (block == ModBlocks.yulePlanner) {
            TileEntityYulePlanner planner = BlockYulePlanner.getMasterPlanner(world, x, y, z);
            return planner != null && planner.isEffectivelyPrivate();
        }
        if (block == ModBlocks.yuleGift || isRegionBlock(block)) {
            return isPrivateAt(world, x + 0.5D, y + 0.5D, z + 0.5D);
        }
        TileEntityYulePlanner planner = BlockYulePlanner.getPlannerOnWall(world, x, y, z);
        return planner != null && planner.isEffectivelyPrivate();
    }

    private static boolean isRegionBlock(Block block) {
        return block == ModBlocks.yuleTree || block == ModBlocks.yuleMailbox
            || block == ModBlocks.yuleTable
            || block == ModBlocks.yuleWrappedGift
            || ModBlocks.isYuleDecoration(block);
    }

    public static boolean canAccessTree(World world, TileEntityYuleTree tree, EntityPlayer player) {
        return tree == null || canAccessAt(world, tree.xCoord + 0.5D, tree.yCoord + 0.5D, tree.zCoord + 0.5D, player);
    }

    /** Gifts remember the planner that spawned them so overlapping regions do not mix up privacy. */
    public static boolean canAccessGift(World world, int x, int y, int z, EntityPlayer player) {
        if (world == null) {
            return true;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityYuleDecor) {
            TileEntityYuleDecor decor = (TileEntityYuleDecor) tile;
            if (decor.hasGiftPlanner()) {
                TileEntity ownerTile = world
                    .getTileEntity(decor.getGiftPlannerX(), decor.getGiftPlannerY(), decor.getGiftPlannerZ());
                if (ownerTile instanceof TileEntityYulePlanner) {
                    return ((TileEntityYulePlanner) ownerTile).canPlayerAccess(player);
                }
            }
        }
        return canAccessAt(world, x + 0.5D, y + 0.5D, z + 0.5D, player);
    }

    public static void sendDisabled(EntityPlayer player) {
        player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.disabled"));
    }

    public static void sendDenied(EntityPlayer player) {
        if (player != null) {
            player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.access.denied"));
        }
    }
}
