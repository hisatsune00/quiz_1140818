package com.example.quiz_1140818.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.quiz_1140818.constants.ResCodeMessage;
import com.example.quiz_1140818.dao.AccountDao;
import com.example.quiz_1140818.entity.Account;
import com.example.quiz_1140818.response.BasicRes;

// 後臺管理者的帳號

@Service
public class AccountService {

	private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

	@Autowired
	private AccountDao dao;

	public BasicRes addInfo(String account, String password) {

		try {

			// 驗證帳號是否存在
			int count = dao.selectCountByAccount(account);

			// count 等於1 代表有找到 也就是已經存在這個帳號
			if (count == 1) {
				return new BasicRes(ResCodeMessage.ACCOUNT_EXIST.getCode(), ResCodeMessage.ACCOUNT_EXIST.getMessage());
			}

			dao.addInfo(account, encoder.encode(password));
			return new BasicRes(ResCodeMessage.SUCCESS.getCode(), ResCodeMessage.SUCCESS.getMessage());
		} catch (Exception e) {
			// 若是 id(PK) 已存在 新增資料會失敗 拋出Exception
			// 處理方法1: 固定的回覆訊息 但真正的錯誤無法顯示
//			return new BasicRes(ResCodeMessage.ADD_INFO_FAILED.getCode(),
//					ResCodeMessage.ADD_INFO_FAILED.getMessage());

			// 處理方式2: 將 Exception 拋出(throw) 交由自定義類別
			// GlobalExceptionHandler 去處理例外
			throw e;

		}

	}

	public BasicRes logIn(String account, String password) {

		try {

			// 藉由帳號取得資料
			Account data = dao.selectByAccount(account);

			// 判斷資料是否存在
			if (data == null) {
				return new BasicRes(ResCodeMessage.NOT_FOUND.getCode(), ResCodeMessage.NOT_FOUND.getMessage());
			}

			// 比對密碼
			// 解密比對
			if (!encoder.matches(password, data.getPassword())) {
				return new BasicRes(ResCodeMessage.PARAM_PASSWORD_ERROR.getCode(),
						ResCodeMessage.PARAM_PASSWORD_ERROR.getMessage());
			}
			
			return new BasicRes(ResCodeMessage.SUCCESS.getCode(), ResCodeMessage.SUCCESS.getMessage());

		} catch (Exception e) {
			throw e;
		}

	}

}
