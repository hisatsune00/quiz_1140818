package com.example.quiz_1140818.vo;

import java.time.LocalDate;
import java.util.List;

import com.example.quiz_1140818.entity.Quiz;
import com.example.quiz_1140818.entity.User;

public class FeedbackVo {

	private User user;
	
	private Quiz quiz;
	
	private List<QuestionAnswerVo> questionList;
	
	private LocalDate fillinDate;

	public FeedbackVo() {
		super();
	}

	public FeedbackVo(User user, Quiz quiz, List<QuestionAnswerVo> questionList, LocalDate fillinDate) {
		super();
		this.user = user;
		this.quiz = quiz;
		this.questionList = questionList;
		this.fillinDate = fillinDate;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public Quiz getQuiz() {
		return quiz;
	}

	public void setQuiz(Quiz quiz) {
		this.quiz = quiz;
	}

	public List<QuestionAnswerVo> getQuestionList() {
		return questionList;
	}

	public void setQuestionList(List<QuestionAnswerVo> questionList) {
		this.questionList = questionList;
	}

	public LocalDate getFillinDate() {
		return fillinDate;
	}

	public void setFillinDate(LocalDate fillinDate) {
		this.fillinDate = fillinDate;
	}
	
	

	
}
