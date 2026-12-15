package com.marrybye.thaumicyule.common.tile;

/** Tile entities that push NBT snapshots to nearby clients when their state changes. */
public interface IYuleSyncable {

    void sync();
}
