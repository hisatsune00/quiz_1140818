package com.example.quiz_1140818.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.quiz_1140818.request.BasicReq;
import com.example.quiz_1140818.response.BasicRes;
import com.example.quiz_1140818.service.AccountService;

import jakarta.validation.Valid;

@CrossOrigin
@RequestMapping(value = "api/v1/account/")
@RestController
public class AccountController {

	@Autowired
	private AccountService accountService;

	
	// @Valid 連結到GlobalExceptionHandler裡面去做自動判斷參數
	@PostMapping(value = "create_account")
	public BasicRes addInfo(@Valid @RequestBody BasicReq req) {
		
		return accountService.addInfo(req.getAccount(), req.getPassword());
		
	}
	
	@PostMapping(value = "login")
	public BasicRes logIn(@Valid @RequestBody BasicReq req) {
		
		return accountService.logIn(req.getAccount(), req.getPassword());
		
	}

}
