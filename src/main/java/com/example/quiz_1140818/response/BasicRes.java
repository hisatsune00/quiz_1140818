package com.example.quiz_1140818.response;

// 基本的回應(Response)物件
public class BasicRes {

	private int code;

	private String message;

	// 建構方法
	
	public BasicRes() {
		super();
	}

	public BasicRes(int code, String message) {
		super();
		this.code = code;
		this.message = message;
	}

	public int getCode() {
		return code;
	}

	public void setCode(int code) {
		this.code = code;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

}
