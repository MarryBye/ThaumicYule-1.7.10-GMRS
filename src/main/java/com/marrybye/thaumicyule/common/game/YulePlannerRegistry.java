package com.marrybye.thaumicyule.common.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.world.World;
import net.minecraftforge.event.world.WorldEvent;

import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Loaded planning tables per world, so region lookups never have to walk every loaded tile entity. Client and server
 * worlds register from different threads in singleplayer.
 */
public final class YulePlannerRegistry {

    private static final Map<World, Set<TileEntityYulePlanner>> PLANNERS = new HashMap<World, Set<TileEntityYulePlanner>>();

    public static synchronized void register(TileEntityYulePlanner planner) {
        World world = planner.getWorldObj();
        if (world == null) {
            return;
        }
        Set<TileEntityYulePlanner> set = PLANNERS.get(world);
        if (set == null) {
            set = new LinkedHashSet<TileEntityYulePlanner>();
            PLANNERS.put(world, set);
        }
        set.add(planner);
    }

    public static synchronized void unregister(TileEntityYulePlanner planner) {
        Set<TileEntityYulePlanner> set = PLANNERS.get(planner.getWorldObj());
        if (set != null) {
            set.remove(planner);
        }
    }

    /** Snapshot of the loaded planners of a world. */
    public static synchronized List<TileEntityYulePlanner> getPlanners(World world) {
        Set<TileEntityYulePlanner> set = world == null ? null : PLANNERS.get(world);
        if (set == null || set.isEmpty()) {
            return Collections.emptyList();
        }
        return new ArrayList<TileEntityYulePlanner>(set);
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        synchronized (YulePlannerRegistry.class) {
            PLANNERS.remove(event.world);
        }
    }
}
