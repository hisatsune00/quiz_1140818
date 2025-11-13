package com.example.quiz_1140818.dao;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.quiz_1140818.entity.Question;
import com.example.quiz_1140818.entity.Quiz;

import jakarta.transaction.Transactional;

@Repository
public interface QuizDao extends JpaRepository<Quiz, Integer>{

	@Modifying
	@Transactional
	@Query(value = "INSERT INTO quiz(title, description, start_date, end_date, is_publish) "	//
			+ " VALUES (?1, ?2, ?3, ?4, ?5)", nativeQuery = true)
	public void createQuiz(String title, String description, LocalDate startDate, 	//
			LocalDate endDate, boolean publish);
	
	// 找尋 id 這個欄位最大值的那筆資料 就是最新被創建的資料
	@Query(value = "SELECT max(id) FROM quiz", nativeQuery = true)
	public int selectMaxId();
	
	@Query(value = "SELECT count(id) FROM quiz WHERE id = ?", nativeQuery = true)
	public int selectCountId(int id);
	
	@Modifying
	@Transactional
	@Query(value = "UPDATE quiz SET title = ?2, description = ?3, start_date = ?4, "	//
			+ " end_date = ?5, is_publish = ?6 WHERE id = ?1 ", nativeQuery = true)
	public void updateQuiz(int id, String title, String description, LocalDate startDate, 	//
			LocalDate endDate, boolean publish);
	

	@Query(value = "SELECT * FROM quiz WHERE title like %?1% AND start_date >= ?2 AND "	//
			+ " end_date <= ?3", nativeQuery = true)
	public List<Quiz> getSearch(String title, LocalDate startDate, LocalDate endDate);
	
	@Query(value = "SELECT * FROM quiz WHERE title like %?1% AND start_date >= ?2 AND "	//
			+ " end_date <= ?3 AND is_publish is true", nativeQuery = true)
	public List<Quiz> getPublishSearch(String title, LocalDate startDate, LocalDate endDate);

	@Query(value = "SELECT * FROM question WHERE quiz_id = ?1" , nativeQuery = true)
	public List<Question> getQuestionList(int quizId);
	
	@Modifying
	@Transactional
	@Query(value = "DELETE FROM quiz WHERE id IN(?1)", nativeQuery = true)
	public void deleteByIdIn(List<Integer> quizidList);
	
	@Modifying
	@Transactional
	@Query(value = "DELETE FROM quiz WHERE id IN(?1) AND ( is_publish is false OR is_publish is true AND end_date < ?2 )", nativeQuery = true)
	public void deleteByIdIn(List<Integer> quizidList, LocalDate now);
	

	@Query(value = "SELECT * FROM quiz WHERE id = ?1" , nativeQuery = true)
	public Quiz getById(int id);
}
