package com.shieldbreaker;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShieldBreakerMod implements ClientModInitializer {
    public static final String MOD_ID = "shieldbreaker";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("Shield Breaker mod loaded!");
    }
}
