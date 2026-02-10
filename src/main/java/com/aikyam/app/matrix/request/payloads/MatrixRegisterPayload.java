package com.aikyam.app.matrix.request.payloads;

public class MatrixRegisterPayload {
	private String username;
	private String password;
	private Auth auth = new Auth();
	public MatrixRegisterPayload(String username,String password) {
		this.username = username;
		this.password = password;
	}
	public static class Auth{
		private String type = "m.login.dummy";
		public String getType() {return type;}
		@Override
		public String toString() {
			return "type : "+type;
		}
	}
	public String getUsername() {return username;}
	public  String getPassword() {return password;}
	public Auth getAuth() {return auth;}
	
	@Override
	public String toString() {
		return "username :"+username+" password : "+password+" Auth : "+getAuth().toString();
	}
}
