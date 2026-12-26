package com.marrybye.thaumicyule.client;

import net.minecraft.client.gui.GuiScreen;

import com.marrybye.retromcrenewed.common.ui.screen.MbConfigScreen;

public class YuleConfigScreen extends MbConfigScreen {

    public YuleConfigScreen(GuiScreen parent) {
        super(parent, new YuleConfigProvider());
    }
}
