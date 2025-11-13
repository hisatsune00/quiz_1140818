package com.example.quiz_1140818.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.example.quiz_1140818.constants.QuestionType;
import com.example.quiz_1140818.constants.ResCodeMessage;
import com.example.quiz_1140818.dao.FillinDao;
import com.example.quiz_1140818.dao.QuestionDao;
import com.example.quiz_1140818.dao.QuizDao;
import com.example.quiz_1140818.entity.Fillin;
import com.example.quiz_1140818.entity.Question;
import com.example.quiz_1140818.entity.Quiz;
import com.example.quiz_1140818.entity.User;
import com.example.quiz_1140818.response.BasicRes;
import com.example.quiz_1140818.response.FeedbackRes;
import com.example.quiz_1140818.response.QuestionListRes;
import com.example.quiz_1140818.response.QuizListRes;
import com.example.quiz_1140818.vo.Answer;
import com.example.quiz_1140818.vo.FeedbackVo;
import com.example.quiz_1140818.vo.Options;
import com.example.quiz_1140818.vo.QuestionAnswerVo;
import com.example.quiz_1140818.vo.QuestionVo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.transaction.Transactional;

//import org.springframework.transaction.annotation.Transactional;
@Service
public class QuizService {

	private ObjectMapper mapper = new ObjectMapper();

	@Autowired
	private QuizDao quizDao;

	@Autowired
	private QuestionDao questionDao;

	@Autowired
	private FillinDao fillinDao;

	/**
	 * @Transactional<br>
	 *                    1. 使用於修改資料時(INSERT/UPDATE/DELETE) 且有以下兩種情況:<br>
	 *                    1.1 同一個方法中使用多個Dao ，例如下面方法中同時使用QuizDao 與 QuestionDao 1.2
	 *                    同一個dao有修改多筆資料，例如下面使用迴圈新增多筆資料時多次使用了QuestionDao rollbackOn =
	 *                    Exception.class jakarta.transaction.Transactional<br>
	 *                    rollbackFor = Exception.class
	 *                    org.springframework.transaction.annotation.Transactional<br>
	 *                    2. 其預設有效作用是當程式發生RuntimeException(以及其子類別)時才會資料回朔，所以為了
	 *                    在其他Exception時也能回朔資料，就要把作用範圍提升至所有例外的父類別:Exception<br>
	 *                    3. 要讓@Transactional有效的另一個條件必須要把發生的 Exception 給它 throw 出去
	 */
	@Transactional(rollbackOn = Exception.class)
//	@Transactional(rollbackFor = Exception.class)
	public BasicRes create(Quiz quiz, List<QuestionVo> questionVoList) throws Exception {

		try {
			// 檢查question
			BasicRes checkRes = checkQuestion(questionVoList);

			if (checkRes != null) {
				return checkRes;
			}

			// 檢查問卷時間 開始時間不能比結束時間還要晚
//			if (quiz.getStartDate().isAfter(quiz.getEndDate())) {
//				return new BasicRes(ResCodeMessage.QUIZ_DATE_ERROR.getCode(),
//						ResCodeMessage.QUIZ_DATE_ERROR.getMessage());
//			}

			// 確認時間格式
			BasicRes dateRes = checkDate(quiz.getStartDate(), quiz.getEndDate());
			if (dateRes != null) {
				return dateRes;
			}

			// 新增quiz
			quizDao.createQuiz(quiz.getTitle(), quiz.getDescription(), quiz.getStartDate(), //
					quiz.getEndDate(), quiz.isPublish());

			// 抓取 quizId 因為quiz_id是流水號產生 要在問卷本體被創建後才會有這個欄位的值
			int quizId = quizDao.selectMaxId();

			for (QuestionVo vo : questionVoList) {
				// 判斷是否有option
				// 如果沒有，給個空List，才能操作
				// 不然如果沒有，該項會是null，使用方法會導致空指針例外
				List<Options> optionsList = vo.getOptionsList();
				if (optionsList == null) {
					optionsList = new ArrayList<>();
				}

				// 將questionVo中的List<Options> 轉成字串
				String optionsStr = mapper.writeValueAsString(vo.getOptionsList());

				// 執行 新增question
				questionDao.createQuestion(quizId, vo.getQuestionId(), vo.getName(), optionsStr, //
						vo.getType(), vo.isRequired());
			}

			System.out.println("成功新增了!!!!");
			return new BasicRes(ResCodeMessage.SUCCESS.getCode(), ResCodeMessage.SUCCESS.getMessage());

		} catch (Exception e) {
			throw e;
		}

	}

	// 更新問卷
	@Transactional(rollbackOn = Exception.class)
	public BasicRes update(Quiz quiz, List<QuestionVo> questionVoList) throws Exception {

		try {
			// 檢查問卷是否存在
			int quizId = quiz.getId();
			// 因為id 是 PK , 所以 count 指可能是 0 或 1
			int count = quizDao.selectCountId(quizId);
			if (count == 0) {
				return new BasicRes(ResCodeMessage.QUIZ_NOT_FOUND.getCode(),
						ResCodeMessage.QUIZ_NOT_FOUND.getMessage());
			}

			// 確認時間格式
			BasicRes dateRes = checkDate(quiz.getStartDate(), quiz.getEndDate());
			if (dateRes != null) {
				return dateRes;
			}
//			 //update 用 int 回傳值 , 會回傳更新筆數
//			 //因為 id 是 PK , 所以 res 指可能是 0 或 1
//			int res = quizDao.updateQuiz(quizId, quiz.getTitle(), quiz.getDescription(), quiz.getStartDate(),
//					quiz.getEndDate(), quiz.isPublish());
//			if (res == 0) {
//				return new BasicRes(ResCodeMessage.QUIZ_NOT_FOUND.getCode(),
//						ResCodeMessage.QUIZ_NOT_FOUND.getMessage());
//			}
			quizDao.updateQuiz(quizId, quiz.getTitle(), quiz.getDescription(), quiz.getStartDate(), quiz.getEndDate(),
					quiz.isPublish());

			return new BasicRes(ResCodeMessage.SUCCESS.getCode(), ResCodeMessage.SUCCESS.getMessage());

		} catch (Exception e) {
			throw e;
		}

	}

	// 問卷清單
	public QuizListRes getQuizList(String title, LocalDate startDate, LocalDate endDate, boolean getPublish) {

		// 如果搜尋時沒帶名字，就使用空字串做模糊搜尋
		if (!StringUtils.hasText(title)) {
			title = "";
		}

		// 如果沒帶開始時間，就選個很早的時間做為開始時間
		if (startDate == null) {
			startDate = LocalDate.of(1970, 1, 1);
		}

		// 如果沒帶結束時間，就選個很晚的時間做為結束時間
		if (endDate == null) {
			endDate = LocalDate.of(2999, 12, 31);
		}

		if (getPublish) { // 等同於 getPublish == true
			return new QuizListRes(ResCodeMessage.SUCCESS.getCode(), //
					ResCodeMessage.SUCCESS.getMessage(), //
					quizDao.getPublishSearch(title, startDate, endDate));
		}

		return new QuizListRes(ResCodeMessage.SUCCESS.getCode(), //
				ResCodeMessage.SUCCESS.getMessage(), //
				quizDao.getSearch(title, startDate, endDate));
	}

	// 取得該問卷所有問題
	public QuestionListRes getQuestionList(int quizId) throws Exception {
		// 檢查參數
		if (quizId <= 0) {
			return new QuestionListRes(ResCodeMessage.QUIZ_ID_ERROR.getCode(), //
					ResCodeMessage.QUIZ_ID_ERROR.getMessage());
		}

		// 檢查問卷是否存在
		// 因為id 是 PK , 所以 count 指可能是 0 或 1
		int count = quizDao.selectCountId(quizId);
		if (count == 0) {
			return new QuestionListRes(ResCodeMessage.QUIZ_NOT_FOUND.getCode(),
					ResCodeMessage.QUIZ_NOT_FOUND.getMessage());
		}

		// 用quizId 去取得該問卷的所有題目
		List<Question> questionList = quizDao.getQuestionList(quizId);
		List<QuestionVo> voList = new ArrayList<>();

		for (Question item : questionList) {
			// 將每個 optionStr 轉成 List<Question>
			try {
				List<Options> optionsList = mapper.readValue(item.getOptionsStr(), new TypeReference<>() {
				});

				// 將每個 Question 的屬性值塞到 QuestionVo
				QuestionVo vo = new QuestionVo(item.getQuizId(), item.getQuestionId(), item.getName(), optionsList,
						item.getType(), item.isRequired());
				voList.add(vo);

			} catch (Exception e) {

				throw e;
			}

		}

		return new QuestionListRes(ResCodeMessage.SUCCESS.getCode(), ResCodeMessage.SUCCESS.getMessage(), voList);
	}

	// 刪除問卷
	public BasicRes deleteBuQuizId(List<Integer> quizidList) throws Exception {

		// 因為刪除要麼同步進行，要麼啥都不做
		try {

			quizDao.deleteByIdIn(quizidList);

			questionDao.deleteByIdIn(quizidList);

		} catch (Exception e) {
			throw e;
		}

		return new BasicRes(ResCodeMessage.SUCCESS.getCode(), //
				ResCodeMessage.SUCCESS.getMessage());

	}

	

// ==========================================================================================================

	// 私有方法 檢查格式
	private BasicRes checkQuestion(List<QuestionVo> questionVoList) {

		for (QuestionVo item : questionVoList) {
			// 檢查 type 格式是否正確
			if (!QuestionType.checkAllType(item.getType())) {
				return new BasicRes(ResCodeMessage.QUESTION_TYPE_ERROR.getCode(), //
						ResCodeMessage.QUESTION_TYPE_ERROR.getMessage());
			}

			// 檢查選項
			// 簡答題，不能有選項
			// 單選或多選題，必須有選項
			// 當 item 是簡答題時 且 item 中的選項(optionsList)是有東西的，要拋出錯誤
			if (!QuestionType.checkChoiceType(item.getType()) && //
					!item.getOptionsList().isEmpty()) {
				return new BasicRes(ResCodeMessage.QUESTION_TYPE_OPTIONS_MISMATCH.getCode(), //
						ResCodeMessage.QUESTION_TYPE_OPTIONS_MISMATCH.getMessage());
			}

			// 當 item 是單選或多選時 且 item 中的選項(optionsList)沒有東西，要拋出錯誤
			if (QuestionType.checkChoiceType(item.getType()) && //
					item.getOptionsList().isEmpty()) {
				return new BasicRes(ResCodeMessage.QUESTION_TYPE_OPTIONS_MISMATCH.getCode(), //
						ResCodeMessage.QUESTION_TYPE_OPTIONS_MISMATCH.getMessage());

			}
		}

		return null;
	}

	/**
	 * 檢查問卷日期<br>
	 * 1. 開始日期不能比結束日期晚 或 結束日期不能比開始日期早<br>
	 * 2. 條件1 成立下，開始日期不能比當前日期早<br>
	 * 3. startDate.isAfter(endDate): <br>
	 * 3.1 startDate 早於 endDate --> false <br>
	 * 3.2 startDate 等於 endDate --> false <br>
	 * 3.3 startDate 晚於 endDate --> true
	 */
	private BasicRes checkDate(LocalDate startDate, LocalDate endDate) {
		// 正常來說，問卷的開始日期一定是等於或晚於結束日期，若 startDate.isAfter(endDate)
		// 的結果是 true，則表示問卷的兩個時間是錯的
		if (startDate.isAfter(endDate)) {
			return new BasicRes(ResCodeMessage.QUIZ_DATE_ERROR.getCode(), //
					ResCodeMessage.QUIZ_DATE_ERROR.getMessage());
		}
		// isBefore 也是不包含兩個日期相等
		if (startDate.isBefore(LocalDate.now())) {
			return new BasicRes(ResCodeMessage.QUIZ_DATE_ERROR.getCode(), //
					ResCodeMessage.QUIZ_DATE_ERROR.getMessage());
		}
		return null;
	}

}
