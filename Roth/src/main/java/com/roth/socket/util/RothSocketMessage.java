package com.roth.socket.util;

import java.io.Serializable;

import com.roth.base.log.Log;

import jakarta.websocket.EncodeException;

public class RothSocketMessage implements Serializable {
	private static final long serialVersionUID = 1198519501402288152L;

	private String messageCode;
	private String messageFamily;
	private String recipient;
	private String sender;
	
	public RothSocketMessage(String messageFamily, String messageCode, String sender, String recipient) {
		this.messageCode = messageCode;
		this.sender = sender;
		this.recipient = recipient;
	}
	
	public String getMessageCode() { return messageCode; }
	public String getMessageFamily() { return messageFamily; }
	public String getRecipient() { return recipient; }
	public String getSender() { return sender; }
	
	public String toString() {
		try {
			return new RothSocketMessageEncoder().encode(this);
		} catch (EncodeException e) {
			Log.logException(e, null);
			return "{message:\"Unable to encode message.\"}";
		}
	}
}
