package com.marrybye.thaumicyule.common.game;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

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
        List<Object> tiles = loadedTiles(world);
        for (int i = 0; i < tiles.size(); i++) {
            Object entry = tiles.get(i);
            if (!(entry instanceof TileEntityYulePlanner)) {
                continue;
            }
            TileEntityYulePlanner planner = (TileEntityYulePlanner) entry;
            if (planner.getWorldObj() != world || !YuleFestival.isInsideRegion(planner, tx, ty, tz)) {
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

    public static boolean canAccessAt(World world, double x, double y, double z, EntityPlayer player) {
        TileEntityYulePlanner planner = YuleFestival.findPlannerAt(world, x, y, z);
        return canAccessPlanner(planner, player);
    }

    public static boolean canAccessTree(World world, TileEntityYuleTree tree, EntityPlayer player) {
        return canAccessPlanner(findPlannerForTree(world, tree), player);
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

    public static void sendDenied(EntityPlayer player) {
        if (player != null) {
            player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.access.denied"));
        }
    }

    private static List<Object> loadedTiles(World world) {
        try {
            return new ArrayList<Object>(world.loadedTileEntityList);
        } catch (RuntimeException e) {
            return new ArrayList<Object>();
        }
    }
}
