package com.daviedu.bridge.client.state.polling;

import com.daviedu.bridge.client.BridgeClient;
import com.daviedu.bridge.client.state.polling.extractors.*;

public class PollingRegistry {
    public static void init() {
        BridgeClient.LOGGER.info("Registering Telemetry Extractors...");

        PollingEngine.register(new PlayerExtractor());
        PollingEngine.register(new WorldExtractor());
    }
}