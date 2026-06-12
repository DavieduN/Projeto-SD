package com.daviedu.bridge.client;

import com.daviedu.bridge.client.network.TCPServer;
import com.daviedu.bridge.client.network.UDPSender;
import com.daviedu.bridge.client.state.events.EventDispatcher;
import com.daviedu.bridge.client.state.events.FabricEventHooks;
import com.daviedu.bridge.client.state.polling.PollingEngine;
import com.daviedu.bridge.client.state.polling.PollingRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BridgeClient implements ClientModInitializer {

	public static final Logger LOGGER = LoggerFactory.getLogger("Bridge");
	private TCPServer tcpServer;

	@Override
	public void onInitializeClient() {
		LOGGER.info("Initializing Sockets Client Bridge...");

		UDPSender.init();
		tcpServer = new TCPServer(8080);
		tcpServer.start();

		PollingRegistry.init();
		EventDispatcher.init(tcpServer);
		FabricEventHooks.register();

		ClientTickEvents.END_CLIENT_TICK.register(PollingEngine::tick);

		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			if (tcpServer != null) tcpServer.stopServer();
		}));
	}
}