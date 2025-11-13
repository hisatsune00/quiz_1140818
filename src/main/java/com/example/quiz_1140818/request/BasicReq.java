package com.example.quiz_1140818.request;

import com.example.quiz_1140818.constants.ConstantsMessage;
import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class BasicReq {

	/**
	 * 自動判斷參數
	 * @NotBlank(message = "Account format error!!")<br>
	 * @NotBlank 限制字串 account 不能是 null 或是空白字串<br>
	 * message 是當不符合格式時會拋出的文字訊息<br>
	 * @Pattern 限制字串 account 必須是正規表達式<br>
	 * regexp = "\\w(3,8)" regexp後方接的是正規表達式<br>
	 * message 後面的數只能是常數
	 */
	@NotBlank(message = ConstantsMessage.PARAM_ACCOUNT_ERROR)
	@Pattern(regexp = "\\w{3,8}", message = ConstantsMessage.PARAM_ACCOUNT_ERROR)
	private String account;

	@NotBlank(message = ConstantsMessage.PARAM_PASSWORD_ERROR)
	@Pattern(regexp = "\\w{6,12}", message = ConstantsMessage.PARAM_PASSWORD_ERROR)
	private String password;

	public String getAccount() {
		return account;
	}

	public void setAccount(String account) {
		this.account = account;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	
	
}
