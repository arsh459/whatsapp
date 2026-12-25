package com.arsh459.whatsapp.socket;

import com.arsh459.whatsapp.config.AppProperties;
import com.corundumstudio.socketio.SocketConfig;
import com.corundumstudio.socketio.SocketIOServer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SocketServerConfig {

    private static final int PING_TIMEOUT_MILLIS = 60_000;

    @Bean(initMethod = "start", destroyMethod = "stop")
    SocketIOServer socketServer(AppProperties properties, ChatSocketHandler handler) {
        SocketConfig socketConfig = new SocketConfig();
        socketConfig.setReuseAddress(true);

        var configuration = new com.corundumstudio.socketio.Configuration();
        configuration.setPort(properties.socketPort());
        configuration.setOrigin(properties.clientEndpoint());
        configuration.setPingTimeout(PING_TIMEOUT_MILLIS);
        configuration.setSocketConfig(socketConfig);

        SocketIOServer server = new SocketIOServer(configuration);
        handler.register(server);
        return server;
    }
}
