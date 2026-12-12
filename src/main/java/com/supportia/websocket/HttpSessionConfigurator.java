package com.supportia.websocket;

import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpointConfig;

/** Garde la session HTTP de l'utilisateur pour savoir qui se connecte au WebSocket. */
public class HttpSessionConfigurator extends ServerEndpointConfig.Configurator {

    public static final String CLE_SESSION_HTTP = "sessionHttp";

    @Override
    public void modifyHandshake(ServerEndpointConfig config, HandshakeRequest requete,
                                HandshakeResponse reponse) {
        config.getUserProperties().put(CLE_SESSION_HTTP, requete.getHttpSession());
    }
}