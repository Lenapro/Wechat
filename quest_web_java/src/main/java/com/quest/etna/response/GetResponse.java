package com.quest.etna.response;

public class GetResponse {
	private int code_HTTP;
	private String text;
	
	public int getCode_HTTP() {
		return code_HTTP;
	}
	
	public void setCode_HTTP(int code_HTTP) {
		this.code_HTTP = code_HTTP;
	}
	
	public String getTexte() {
		return text;
	}
	
	public void setTexte(String texte) {
		this.text = texte;
	}
	
	public GetResponse(int code_HTTP, String texte) {
		super();
		this.code_HTTP = code_HTTP;
		this.text = texte;
	}
	
	
}
