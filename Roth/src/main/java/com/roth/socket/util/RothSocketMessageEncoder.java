package com.roth.socket.util;

import java.lang.reflect.InvocationTargetException;

import com.roth.base.log.Log;
import com.roth.export.util.JsonUtil;

import jakarta.websocket.EncodeException;
import jakarta.websocket.Encoder;
import jakarta.websocket.EndpointConfig;

public class RothSocketMessageEncoder implements Encoder.Text<RothSocketMessage> {

	@Override
	public String encode(RothSocketMessage message) throws EncodeException {
		String result;
		try {
			result = JsonUtil.objToJson(message);
		}
		catch (InvocationTargetException | IllegalAccessException e) {
			throw new EncodeException(e, "Message failed to encode.");
		}
		Log.logInfo("WsMessageEncoder.encode: " + result, null);
		return result;
	}

	@Override
	public void init(EndpointConfig ec) {
		Log.logInfo("Initializing message encoder", null);
	}

	@Override
	public void destroy() {
		Log.logInfo("Destroying message encoder", null);
	}
}
