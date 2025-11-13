package com.example.quiz_1140818.dao;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.quiz_1140818.entity.Question;
import com.example.quiz_1140818.entity.QuestionId;

import jakarta.transaction.Transactional;

@Repository
public interface QuestionDao extends JpaRepository<Question, QuestionId>{

	@Modifying
	@Transactional
	@Query(value = "INSERT INTO question(quiz_id, question_id, name, options_str, type, is_required) "	//
			+ " VALUES (?1, ?2, ?3, ?4, ?5, ?6)", nativeQuery = true)
	public void createQuestion(int quizId, int questionId, String name, String optionsStr,	//
			 String type, boolean required);
	
	// TODO
	@Query(value = "SELECT * FROM question WHERE quiz_id = ?", nativeQuery = true)
	public List<Question> getByQuizId(int quizId);
	
	@Modifying
	@Transactional
	@Query(value = "DELETE FROM question WHERE quiz_id IN(?1)", nativeQuery = true)
	public void deleteByIdIn(List<Integer> quizidList);
	
	
}
