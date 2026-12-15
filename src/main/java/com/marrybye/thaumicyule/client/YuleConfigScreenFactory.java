package com.marrybye.thaumicyule.client;

import com.marrybye.configui.client.ConfigUiFactory;
import com.marrybye.thaumicyule.ThaumicYule;

public class YuleConfigScreenFactory extends ConfigUiFactory {

    public YuleConfigScreenFactory() {
        super(ThaumicYule.MODID, YuleConfigScreen.class);
    }
}
