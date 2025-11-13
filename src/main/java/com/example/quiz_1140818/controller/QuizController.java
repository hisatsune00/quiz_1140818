package com.example.quiz_1140818.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.quiz_1140818.entity.Quiz;
import com.example.quiz_1140818.request.CreateUpdateReq;
import com.example.quiz_1140818.request.DeleteReq;
import com.example.quiz_1140818.request.QuizSearchReq;
import com.example.quiz_1140818.response.BasicRes;
import com.example.quiz_1140818.response.QuestionListRes;
import com.example.quiz_1140818.response.QuizListRes;
import com.example.quiz_1140818.service.QuizService;
import com.example.quiz_1140818.vo.QuestionVo;

import jakarta.validation.Valid;

@CrossOrigin
@RequestMapping(value = "api/v1/quiz/")
@RestController
public class QuizController {

	@Autowired
	private QuizService quizService;
	
	// 創建問卷
	@PostMapping(value = "create")
	public BasicRes create(@Valid @RequestBody CreateUpdateReq req) throws Exception {
		return quizService.create(req.getQuiz(), req.getQuestionVoList());
		
	}
	
	@PostMapping(value = "update")
	public BasicRes update(@Valid @RequestBody CreateUpdateReq req) throws Exception {
		return quizService.update(req.getQuiz(), req.getQuestionVoList());
		
	}

	// 問題清單
	@GetMapping(value = "question_list")
	public QuestionListRes getQuestionList(@RequestParam(value = "id") int quizId) throws Exception {
		return quizService.getQuestionList(quizId);
	}

	// 問卷清單 搜尋
	@PostMapping(value = "search")
	public QuizListRes getQuizList(@RequestBody QuizSearchReq req) {
		return quizService.getQuizList(req.getTitle(), req.getStartDate(), req.getEndDate(), req.isGetPublish());
	}
	

	@PostMapping(value = "delete")
	public BasicRes deleteBuQuizId(@Valid @RequestBody DeleteReq req) throws Exception{
		return quizService.deleteBuQuizId(req.getQuizIdList());
	}
	
}
