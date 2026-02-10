package com.aikyam.app.matrix.request.payloads;

public class MatrixLoginPayload {
	private String type = "m.login.password";
	private Identifier identifier;
	private String password;
	public MatrixLoginPayload(String username,String password) {
		this.identifier = new Identifier(username);
		this.password = password;
	}
	public static class Identifier{
		private String type = "m.id.user";
		private String user;
		public Identifier(String user) {
			this.user = user;
		}
		public String getType() {return type;}
		public String getUser() {return user;}
	}
	public String getType() {return type;}
	public Identifier getIdentifier() {return identifier;}
	public String getPassword() {return password;}

}
