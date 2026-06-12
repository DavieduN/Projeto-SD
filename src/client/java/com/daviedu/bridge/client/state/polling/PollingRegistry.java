package com.daviedu.bridge.client.state.polling;

import com.daviedu.bridge.client.BridgeClient;
import com.daviedu.bridge.client.state.polling.extractors.*;

public class PollingRegistry {
    public static void init() {
        BridgeClient.LOGGER.info("Registering Telemetry Extractors...");

        PollingEngine.register(new PlayerExtractor());
        // PollingEngine.register(new StatusEffectExtractor());
        // PollingEngine.register(new CrosshairExtractor());

        // PollingEngine.register(new InventoryExtractor());
        // PollingEngine.register(new GUIExtractor());

        // PollingEngine.register(new EntityExtractor());

        // PollingEngine.register(new HUDTextExtractor()); is deprecated
        // PollingEngine.register(new BossBarExtractor());
        // PollingEngine.register(new ScoreboardExtractor());
        // PollingEngine.register(new TabListExtractor());

        PollingEngine.register(new WorldExtractor());
        // PollingEngine.register(new BlockEntityExtractor());

        // PollingEngine.register(new ConfigExtractor());
        // PollingEngine.register(new ServerExtractor());
    }
}