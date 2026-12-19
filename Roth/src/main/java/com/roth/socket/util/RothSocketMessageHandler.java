package com.roth.socket.util;

public interface RothSocketMessageHandler {
	void readMessage(RothSocketMessage message);
	void writeMessage(RothSocketMessage message);
}
