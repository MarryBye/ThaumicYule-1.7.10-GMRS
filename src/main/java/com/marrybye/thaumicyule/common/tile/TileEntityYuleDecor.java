package com.marrybye.thaumicyule.common.tile;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;

/** Marker tile entity for decoration blocks and gift boxes. Gift blocks store the rolled rarity from their tree. */
public class TileEntityYuleDecor extends TileEntity {

    private int giftRarity = -1;

    public void setGiftRarity(YuleMailboxRarity rarity) {
        giftRarity = rarity == null ? -1 : rarity.ordinal();
    }

    public int getGiftRarityIndex() {
        return giftRarity;
    }

    public YuleMailboxRarity getGiftRarity() {
        return giftRarity < 0 ? null : YuleMailboxRarity.byIndex(giftRarity);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        giftRarity = tag.hasKey("GiftRarity") ? tag.getInteger("GiftRarity") : -1;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (giftRarity >= 0) {
            tag.setInteger("GiftRarity", giftRarity);
        }
    }
}
