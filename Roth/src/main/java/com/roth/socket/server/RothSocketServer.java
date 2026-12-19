package com.roth.socket.server;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.google.javascript.jscomp.jarjar.com.google.common.collect.Maps;
import com.roth.base.log.Log;
import com.roth.realm.RothPrincipal;
import com.roth.socket.util.RothSocketConfigurator;
import com.roth.socket.util.RothSocketMessage;
import com.roth.socket.util.RothSocketMessageDecoder;
import com.roth.socket.util.RothSocketMessageEncoder;
import com.roth.socket.util.RothSocketMessageHandler;

import jakarta.websocket.EncodeException;
import jakarta.websocket.EndpointConfig;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

@ServerEndpoint(value = "/websocket", configurator = RothSocketConfigurator.class, encoders = { RothSocketMessageEncoder.class }, decoders = { RothSocketMessageDecoder.class })
public class RothSocketServer {
	
	// List of active sessions.
	private static Set<Session> sessions = Collections.synchronizedSet(new HashSet<>());
	
	private static Set<RothSocketMessageHandler> handlers = Collections.synchronizedSet(new HashSet<>());
	
	private static Map<String, Class<? extends RothSocketMessage>> messageFamilies = Maps.synchronizedNavigableMap(new TreeMap<>());
	
	public static void registerMessageType(String messageFamily, Class<? extends RothSocketMessage> messageClass) {
		Class<? extends RothSocketMessage> existing = messageFamilies.putIfAbsent(messageFamily, messageClass);
		if (existing != null && !existing.getCanonicalName().equals(messageClass.getCanonicalName()))
			throw new IllegalArgumentException("The message family is already associated with another message class.");
	}
	
	public static Class<? extends RothSocketMessage> getMessageClass(String messageFamily) {
		return messageFamilies.get(messageFamily);
	}
	
	/* 
	 
	  Messags:
	    - Message from user to user
	    - Message from user to group
	    - Message from user to all users
	    - Notification (i.e., message from system) to user
	    - Notification to group
	    - Notification to all users
	    - Request (message from user to system)
	      - This one MUST have role restriction due to how it could be used.
	   
	 */
	
	/**
	 * Add a newly opened session, and create the game for the session. 
	 * @param gameId
	 * @param gameType
	 * @param session
	 */
	private static void addSession(Session session, Map<String, Object> props) {
		sessions.add(session);
		RothPrincipal principal = (RothPrincipal)session.getUserPrincipal();
		String domainUsername = principal.getDomainUsername();
		/*
		String gameId = (String)props.get(GAME_ID);
	    GameType gameType = GameType.valueOf((String)props.get(GAME_TYPE));
	    boolean starting = START.equals(gameId);
		if (starting) {
			Game game = Game.startGame(gameType);
			game.join(domainUsername, principal.getFullName());
			gameId = game.getGameId();
		}
		gameFinder.put(session, gameId);
		WsGame game = games.computeIfAbsent(gameId, s -> new WsGame(Game.findGame(s), s));
		game.addSession(gameId, session);
		if (!starting)
			broadcastMessage(gameId, new WsMessage(Action.JOIN, gameType, gameId, domainUsername));
		else {
			WsMessage message = new WsMessage(Action.START, gameType, gameId, domainUsername);
			sendMessage(message, session);
		}
		*/
	}

	// Remove a closed session
	private static void removeSession(Session session) {
		/*
		String gameId = gameFinder.get(session);
		gameFinder.remove(session);
		WsGame game = games.get(gameId);
		if (game != null) {
			game.removeSession(session);
			if (game.getSessions().isEmpty())
				games.remove(gameId);
		}
		*/
		sessions.remove(session);
	}
	
	// Send a message to the user of the session.
	private static void sendMessage(RothSocketMessage message, Session session) {
		String username = session.getUserPrincipal().getName();
		try {
			session.getBasicRemote().sendObject(message);
		} catch (IOException | EncodeException e) {
			Log.logException(e, username);
		}
	}
	
	// Broadcast a message to all users associated with a recipient code (this could be a group, except the user of the session.
	public static void broadcastMessage(String gameId, RothSocketMessage message) {
		/*
		WsGame game = games.get(gameId);
		for (RothSocketMessage player : game.getSessions())
			if (!player.getUsername().equals(message.getUsername())) {
				sendMessage(message, player.getSession());
			}
			*/
    }
	
	
	@OnOpen
	public void onOpen(EndpointConfig endpointConfig, Session session) {
		String username = session.getUserPrincipal().getName();
	    Log.logInfo("Web Socket connection opened.", username);
		//addSession(session, endpointConfig.getUserProperties());
	}
	
	@OnClose
	public void onClose(Session session) {
		Log.logInfo("Web Socket connection closed.", session.getUserPrincipal().getName());
		//removeSession(session);
	}
	
	@OnMessage
	public RothSocketMessage onMessage(RothSocketMessage message, Session session) {
		/*
		String gameId = gameFinder.get(session);
		WsGame game = games.get(gameId);
		RothSocketMessage response = game.handleAction(message, session);
		
		if (message.getAction() == Action.EJECT) {
			RothSocketMessage removeSession= game.getSession(message.getMessage());
			if (removeSession != null) {
				sendMessage(response, removeSession.getSession());
				game.removeSession(removeSession.getSession());
			}
		}
		if (response != null)
			broadcastMessage(gameId, response);
	*/
	    return message;
	}
	
	@OnError
	public void onError(Throwable e) {
		Log.log("ERROR", e.getMessage(), "com.jp.cards.socket.WsServer.onError", null, true, e);
	}

}
