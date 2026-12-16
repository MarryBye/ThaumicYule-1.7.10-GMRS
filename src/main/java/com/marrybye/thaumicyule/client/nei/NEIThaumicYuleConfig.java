package com.marrybye.thaumicyule.client.nei;

import com.marrybye.thaumicyule.Tags;
import com.marrybye.thaumicyule.ThaumicYule;

import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional;

/** Optional NotEnoughItems integration; loaded by NEI only when it is installed. */
@Optional.Interface(iface = "codechicken.nei.api.IConfigureNEI", modid = "NotEnoughItems")
public class NEIThaumicYuleConfig implements IConfigureNEI {

    @Override
    public void loadConfig() {
        if (!Loader.isModLoaded("NotEnoughItems")) {
            return;
        }
        try {
            YuleOrnamentRecipeHandler handler = new YuleOrnamentRecipeHandler();
            API.registerRecipeHandler(handler);
            API.registerUsageHandler(handler);
        } catch (Throwable t) {
            ThaumicYule.LOG.warn("Could not register Thaumic Yule NEI recipe handler", t);
        }
    }

    @Override
    public String getName() {
        return "Thaumic Yule NEI Integration";
    }

    @Override
    public String getVersion() {
        return Tags.VERSION;
    }
}
