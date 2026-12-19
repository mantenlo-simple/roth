package com.roth.socket.server;

import java.io.Serializable;

import com.roth.realm.RothPrincipal;

import jakarta.websocket.Session;

public class RothSocketSession implements Serializable {
	private static final long serialVersionUID = 3245975539062058172L;
	
	private Session session;
	
	public RothSocketSession(Session session) {
		this.session = session;
		RothPrincipal principal = (RothPrincipal)session.getUserPrincipal();
	}
	
	public Session getSession() { return session; }
}
