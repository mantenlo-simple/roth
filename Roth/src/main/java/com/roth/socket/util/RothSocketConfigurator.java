package com.roth.socket.util;

import java.util.List;
import java.util.Map;

import com.roth.base.util.Data;
import com.roth.export.util.CsvRecord;
import com.roth.realm.RothPrincipal;

import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpointConfig;
import jakarta.websocket.server.ServerEndpointConfig.Configurator;

public class RothSocketConfigurator extends Configurator {
	private static final String FULLNAME = "fullname";
	private static final String GAME_ID = "gameId";
	private static final String GAME_TYPE = "gameType";
	
	@Override
	public void modifyHandshake(ServerEndpointConfig sec, HandshakeRequest request, HandshakeResponse response) {
		Map<String, Object> props = sec.getUserProperties();
		props.put(GAME_ID, getParam(GAME_ID, request));
		props.put(GAME_TYPE, getParam(GAME_TYPE, request));
		props.put(FULLNAME, getUserFullName(request));
	}
	
	/**
	 * Get the value(s) from the request associated with the parameter name.
	 * If more than one exist, then a comma-delimited list is returned.
	 * @param paramName
	 * @param request
	 * @return
	 */
	private static String getParam(String paramName, HandshakeRequest request) {
		List<String> values = request.getParameterMap().get(paramName);
		CsvRecord csv = new CsvRecord();
		if (values != null)
			for (String value : values)
				csv.putString(value);
		return Data.envl(csv.toString());
	}
	
	/**
	 * Get the full name of the user.
	 * @param request
	 * @return
	 */
	private static String getUserFullName(HandshakeRequest request) {
		RothPrincipal principal = (RothPrincipal)request.getUserPrincipal();
		return principal.getFullName();
	}
}
