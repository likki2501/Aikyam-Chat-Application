package com.aikyam.app.matrix;

public final class MatrixEndpoints {
	private MatrixEndpoints() {}
	
	public static final String LOGIN = "/_matrix/client/v3/login";
	public static final String REGISTER = "/_matrix/client/v3/register";
	public static final String WHOAMI = "/_matrix/client/v3/account/whoami";
	public static final String LOGOUT = "/_matrix/client/v3/logout";
	
	public static final String SYNC = "/_matrix/client/v3/sync";
	
	public static final String CREATE_ROOM = "/_matrix/client/v3/createRoom";
	public static final String JOIN_ROOM = "/_matrix/client/v3/rooms/%s/join";
	public static final String INVITE = "/_matrix/client/v3/rooms/%s/invite";
	public static final String LEAVE_ROOM = "/_matrix/client/v3/rooms/%s/leave";
	
	public static final String SEND_MESSAGE = "/_matrix/client/v3/rooms/%s/send/m.room.message/%s";
	public static final String PROFILE = "/_matrix/client/v3/profile/%s";
	public static final String SET_DISPLAY_NAME ="/_matrix/client/v3/profile/%s/displayname";
}
