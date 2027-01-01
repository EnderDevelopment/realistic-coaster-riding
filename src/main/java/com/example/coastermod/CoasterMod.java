package com.example.coastermod;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CoasterMod implements ModInitializer {
    public static final String MOD_ID = "coastermod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModEntities.init();
        LOGGER.info("Coaster mod initialized");
    }
}
