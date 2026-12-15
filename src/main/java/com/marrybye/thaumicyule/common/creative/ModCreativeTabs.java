package com.marrybye.thaumicyule.common.creative;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import com.marrybye.thaumicyule.common.item.ModItems;

/** Creative tab shared by every Thaumic Yule block and item. */
public final class ModCreativeTabs {

    public static final CreativeTabs TAB = new CreativeTabs("thaumicyule") {

        @Override
        public Item getTabIconItem() {
            return ModItems.frozenStar;
        }
    };

    private ModCreativeTabs() {}
}
