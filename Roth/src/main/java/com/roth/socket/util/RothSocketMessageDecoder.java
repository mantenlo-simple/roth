package com.roth.socket.util;

import java.io.StringReader;
import java.lang.reflect.InvocationTargetException;

import com.roth.base.log.Log;
import com.roth.export.util.JsonUtil;
import com.roth.socket.server.RothSocketServer;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.websocket.DecodeException;
import jakarta.websocket.Decoder;
import jakarta.websocket.EndpointConfig;

public class RothSocketMessageDecoder implements Decoder.Text<RothSocketMessage> {
	
	private JsonObject getJsonObject(String jsonMessage) {
		try(JsonReader reader = Json.createReader(new StringReader(jsonMessage))) {
			return reader.readObject();
		} catch (Exception e) {
			return null;
		}
	}
	
	@Override
	public RothSocketMessage decode(String jsonMessage) throws DecodeException {
		if (jsonMessage == null)
			return null;
		JsonObject json = getJsonObject(jsonMessage);
		if (json == null)
			throw new DecodeException(jsonMessage, "Message not valid JSON.");
		String messageFamily = json.getString("messageFamily");
		Class<? extends RothSocketMessage> messageClass = RothSocketServer.getMessageClass(messageFamily);
		if (messageClass == null)
			throw new DecodeException(jsonMessage, "Message family not found.");
		try {
			RothSocketMessage message = JsonUtil.jsonToObj(jsonMessage, messageClass);
			return message;
		} catch (InstantiationException | IllegalAccessException | InvocationTargetException
				| NoSuchMethodException e) {
			throw new DecodeException(jsonMessage, "Message failed to decode.");
		}
	}
	
	@Override
	public boolean willDecode(String jsonMessage) {
		JsonObject json = getJsonObject(jsonMessage);
		boolean result = json != null;
		Log.logInfo("RothSocketMessageDecoder.willDecode: " + result + " - message: " + jsonMessage, null);
		return result;
	}
	
	@Override
	public void init(EndpointConfig ec) {
		Log.logInfo("Initializing message decoder", null);
	}
	
	@Override
	public void destroy() {
		Log.logInfo("Destroying message decoder", null);
	}
}
