package com.example.quiz_1140818.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.quiz_1140818.entity.Account;

import jakarta.transaction.Transactional;

@Repository
public interface AccountDao extends JpaRepository<Account, String>{

	@Modifying
	@Transactional
	@Query(value = "INSERT INTO account(account, password) VALUES ( ?1, ?2)", nativeQuery = true)
	public void addInfo(String account, String password);
	

	// SELECT count(account) FROM account acc WHERE acc.account = ?
	// 回傳int 用來判斷資料庫中是否有該筆資料
	//有就回傳 1 ; 沒有就會回傳 0
	@Query(value = "SELECT count(account) FROM account WHERE account = ?", nativeQuery = true)
	public int selectCountByAccount(String account);
	

	@Query(value = "SELECT * FROM account WHERE account = ?", nativeQuery = true)
	public Account selectByAccount(String account);
	
	
}
