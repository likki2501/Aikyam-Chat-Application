package com.aikyam.app.matrix.request.payloads;

public class MatrixSendMessagePayload {
	private String msgtype = "m.text";
	private String body;
	public MatrixSendMessagePayload(String message) {
		this.body = message;
	}
	public String getMsgtype() {return msgtype;}
	public String getBody() {return body;}
	
	@Override
	public String toString() {
		return "msgType : " + getMsgtype() + " body : " + getBody();
	}
}
