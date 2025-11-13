package com.example.quiz_1140818.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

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
import com.example.quiz_1140818.response.StatisticRes;
import com.example.quiz_1140818.vo.Answer;
import com.example.quiz_1140818.vo.FeedbackVo;
import com.example.quiz_1140818.vo.Options;
import com.example.quiz_1140818.vo.OptionsCount;
import com.example.quiz_1140818.vo.QuestionAnswerVo;
import com.example.quiz_1140818.vo.QuestionCountVo;
import com.example.quiz_1140818.vo.StatisticVo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.transaction.Transactional;

@Service
public class FillinService {

	private ObjectMapper mapper = new ObjectMapper();

	@Autowired
	private QuizDao quizDao;

	@Autowired
	private FillinDao fillinDao;

	@Autowired
	private QuestionDao questionDao;

	@Transactional(rollbackOn = Exception.class)
	public BasicRes fillin(User user, int quizId, List<Answer> answerList) throws Exception {
		// 要檢查答案，檢查的基準是存在於DB中的問題
		// 1. 取出同一張問卷的所有問題
		List<Question> questionList = questionDao.getByQuizId(quizId);

		// 2. 檢查必填是否都有答案
		for (Question question : questionList) {
			if (question.isRequired()) {

				BasicRes res = checkRequiredAnswer(question.getQuestionId(), answerList, question.getType());

				if (res != null) { // 如果有回傳結果 表示有錯誤
					return res;
				}
			}
			// 3. 相同編號下，檢查答案中的選項是否跟問卷的選項一樣
			List<Options> reqOptionList = new ArrayList<>();
			for (Answer answer : answerList) {
				if (question.getQuestionId() == answer.getQuestionId()) {
					reqOptionList = answer.getOptionsList();
					break;
				}
			}

			try {
				BasicRes res = checkOptions(question.getOptionsStr(), reqOptionList);
				if (res != null) {
					return res;
				}
			} catch (Exception e) {

				throw e;
			}
		}
		// 4. 寫答案(可能會有多筆)，要加上@Transactional
		try {
			for (Answer item : answerList) {
				fillinDao.fillin(quizId, item.getQuestionId(), user.getEmail(), //
						user.getName(), user.getPhone(), user.getAge(), //
						user.getGender(), mapper.writeValueAsString(item), LocalDate.now());
			}
		} catch (Exception e) {
			throw e;
		}

		return new BasicRes(ResCodeMessage.SUCCESS.getCode(), ResCodeMessage.SUCCESS.getMessage());
	}

	//
	public FeedbackRes feedback(int quizId) throws Exception {
		// 檢查參數
		if (quizId <= 0) {
			return new FeedbackRes(ResCodeMessage.QUIZ_ID_ERROR.getCode(), //
					ResCodeMessage.QUIZ_ID_ERROR.getMessage());
		}

		List<Question> questionList = questionDao.getByQuizId(quizId);
		// 將 Question 轉成 QuestionVo
		Map<Integer, QuestionAnswerVo> map = new HashMap<>();
		for (Question question : questionList) {

			QuestionAnswerVo vo = new QuestionAnswerVo(question.getQuizId(), question.getQuestionId(), //
					question.getName(), question.getType(), question.isRequired());

			// 將每題放入map中
			// 每題，所以是( 題號(questionId) , 題目內容(vo) )
			map.put(question.getQuestionId(), vo);

		}
		
		

		Quiz quiz = quizDao.getById(quizId);

		List<Fillin> fillinList = fillinDao.getByQuizId(quizId);
		// ====================================
		// 一個 email 表示一位使用者的 FeedbackVo
		Map<String, FeedbackVo> emailFeedbackVoMap = new HashMap<>();
		for (Fillin item : fillinList) {
			FeedbackVo feedbackVo = new FeedbackVo();
			List<QuestionAnswerVo> questionAnswerVoList = new ArrayList<>();
			String email = item.getEmail();
			if (!emailFeedbackVoMap.containsKey(email)) { // 表示尚未記錄到該 user 的答案
				User user = new User(item.getName(), item.getPhone(), item.getEmail(), //
						item.getAge(), item.getGender());
				// 將 User、Quiz、QuestionVoList、FillinDate 設定到 feedbackVo
				feedbackVo.setUser(user);
				feedbackVo.setQuiz(quiz);
				feedbackVo.setFillinDate(item.getFillinDate());
				feedbackVo.setQuestionList(questionAnswerVoList);
				emailFeedbackVoMap.put(email, feedbackVo);
			} else {
				feedbackVo = emailFeedbackVoMap.get(email);
				questionAnswerVoList = feedbackVo.getQuestionList();
			}

			try {
				Answer ans = mapper.readValue(item.getAnswerStr(), Answer.class);
				// 透過 questionId 當作 key 從 map 中取得對應的 QuestionAnswerVo
				QuestionAnswerVo vo = map.get(item.getQuestionId());
				vo.setOptionsList(ans.getOptionsList());
				vo.setTextAnswer(ans.getTextAnswer());
				vo.setRadioAnswer(ans.getRadioAnswer());
				questionAnswerVoList.add(vo);
			} catch (Exception e) {
				throw e;
			}

		}
		// 將 emailFeedbackVoMap 的 FeedbackVo 增加到 feedbackVoList
		List<FeedbackVo> feedbackVoList = new ArrayList<>();
		for (Entry<String, FeedbackVo> mapItem : emailFeedbackVoMap.entrySet()) {
			feedbackVoList.add(mapItem.getValue());
		}

		return new FeedbackRes(ResCodeMessage.SUCCESS.getCode(), //
				ResCodeMessage.SUCCESS.getMessage(), feedbackVoList);
	}
	
	
	// 統計
		public StatisticRes statistic(int quizId) throws Exception {
			// 檢查參數
			if (quizId <= 0) {
				return new StatisticRes(ResCodeMessage.QUIZ_ID_ERROR.getCode(), //
						ResCodeMessage.QUIZ_ID_ERROR.getMessage());
			}
			// 將問題相關資訊設定給 QuestionAnswerVo
			Map<Integer, QuestionCountVo> voMap = setQuestionAnswerVo(quizId);
			// 用quizId去取資料
			List<Fillin> fillinList = fillinDao.getByQuizId(quizId);
			// 問題編號		選項編號			選項		次數
			Map<Integer, Map<Integer, Map<String, Integer>>> map = new HashMap<>();

			// ====================================
			for (Fillin fillin : fillinList) {
				try {
					//1. 把 answerStr 轉成 Answer
					Answer ans = mapper.readValue(fillin.getAnswerStr(), Answer.class);
					//2. 蒐集每個有被選取的選項次數
					//2.1 先判斷這個Answer的問題類型
					if(StringUtils.hasText(ans.getTextAnswer())) {
						// 這是簡答題，不統計，所以跳過
						continue;
					}
					// 選項編號			選項		次數
					Map<Integer, Map<String, Integer>> codeOpCountmap = new HashMap<>();
					
					if(map.containsKey(ans.getQuestionId())) {
						// 如果問題編號存在 把對應的 選項編號、選項、次數 的 Map 取出
						codeOpCountmap = map.get(ans.getQuestionId());
					}
					
					// 2.2 先做多選題 因為要先取出List<Options> 而多選的答案剛好就在這裡 就順便先做了
					// 定義一 tag 如果有執行多選後 就不執行單選(不會有題目同時是多選又是單選)
					boolean tag = false;
					
					for(Options op : ans.getOptionsList()) {
//						System.out.println(codeOpCountmap.containsKey(op.getCode()));
//						Map<String, Integer> opCountMap = new HashMap<>();
						// 先判斷 codeOpCountMap 中是否已有該編號
						System.out.println("新一輪 op.getCode() : " + op.getCode());
						System.out.println(codeOpCountmap);
						if(codeOpCountmap.containsKey(op.getCode()) == true) {
							// 已有資料
							System.out.println("已有資料 + " + codeOpCountmap.get(op.getCode()));
							// 判斷checkBoolean 是否為 true
							if(op.isCheckBoolean()) {
								// 取出對應的 選項次數map (Map<String, Integer>)
								Map<String, Integer> opCountMap = codeOpCountmap.get(op.getCode());
								// 取出選項對應的數字 然後+1
								int count = opCountMap.get(op.getOptionName()) + 1;
								//將更新的次數放回 opCountMap
								opCountMap.put(op.getOptionName(), count);
								// 不需要手動塞回去codeOpCountmap，因為其記憶體位置已更新
								tag = true;
							}
						} else {
							// 還沒有資料 建立新資料，次數為0
							Map<String, Integer> opCountMap = new HashMap<>();
							int count = 0;
							// 判斷checkBoolean 是否為 true
							if(op.isCheckBoolean()) {
								// 有的話，次數為1
								count = 1;
								tag = true;
							}

//							System.out.println(op.getOptionName());
							opCountMap.put(op.getOptionName(), count);
							// 將結果更新回 codeOpCountmap
							codeOpCountmap.put(op.getCode(), opCountMap);
							System.out.println("新資料 + " + codeOpCountmap.get(op.getCode()));
						}
					}
					// 選項 編號 都蒐集完畢了
					
					// 2.3 單選題
					if(ans.getRadioAnswer() > 0 && !tag) {
						// 取出對應的 選項次數map (Map<String, Integer>)
//						System.out.println(ans.getRadioAnswer());
//						System.out.println(codeOpCountmap.get(ans.getRadioAnswer()));
						Map<String, Integer> opCountMap = codeOpCountmap.get(ans.getRadioAnswer());
						// 更新次數
						for(String optionName : opCountMap.keySet()) {
							//這裡 opCountMap 只有一筆資料 因為一個選項下，只會有一個選項和一個次數
							int count = opCountMap.get(optionName) + 1;
							opCountMap.put(optionName, count);
						}
					}
					
					map.put(ans.getQuestionId(), codeOpCountmap);
					
					
				} catch (Exception e) {
					throw e;
				}
			}
			// 將每一題中的選項次數都設定回 QuestionCountVo
			List<QuestionCountVo> voList = setAndGetQuestionCountVoList(map, voMap);
			System.out.println(voList);
			Quiz quiz = quizDao.getById(quizId);
			StatisticVo statisticVo = new StatisticVo(quiz, voList);
			
			return new StatisticRes(ResCodeMessage.SUCCESS.getCode(), //
					ResCodeMessage.SUCCESS.getMessage(), statisticVo);
		}

	
	// 私有方法 必填選項
	private BasicRes checkRequiredAnswer(int questionId, List<Answer> answerList, String type) {

		for (Answer answer : answerList) {
			if (answer.getQuestionId() == questionId) {

				if (type.equalsIgnoreCase(QuestionType.SINGLE.getType())) { // 單選題
					if (answer.getRadioAnswer() <= 0) {
						return new BasicRes(ResCodeMessage.RADIO_ANSWER_IS_REQUIRED.getCode(), //
								ResCodeMessage.RADIO_ANSWER_IS_REQUIRED.getMessage());
					}
				} else if (type.equalsIgnoreCase(QuestionType.TEXT.getType())) { // 填空題
					if (!StringUtils.hasText(answer.getTextAnswer())) {
						return new BasicRes(ResCodeMessage.TEXT_ANSWER_IS_REQUIRED.getCode(), //
								ResCodeMessage.TEXT_ANSWER_IS_REQUIRED.getMessage());
					}
				} else { // 多選題
					for (Options item : answer.getOptionsList()) {
						// 至少要有一個有選
						if (item.isCheckBoolean()) {
							return null;
						}
					}
					return new BasicRes(ResCodeMessage.CHECKBOX_ANSWER_IS_REQUIRED.getCode(), //
							ResCodeMessage.CHECKBOX_ANSWER_IS_REQUIRED.getMessage());
				}

			}
		}

		return null;
	}

	private BasicRes checkOptions(String optionsStr, List<Options> reqOptionsList) throws Exception {
		// 轉換 optionsStr 成物件 List<Options>
		try {
			List<Options> optionsList = mapper.readValue(optionsStr, new TypeReference<>() {
			});
			for (Options item : optionsList) {
				// 取 code 和 optionName 來比對
				int code = item.getCode();
				String optionName = item.getOptionName();
				for (Options reqItem : reqOptionsList) {
					// 相同選項下，如果選項名稱不一樣，就回報錯誤
					if (code == reqItem.getCode() && !optionName.equalsIgnoreCase(reqItem.getOptionName())) {
						return new BasicRes(ResCodeMessage.QUESTION_OPTION_MISMATCH.getCode(), //
								ResCodeMessage.QUESTION_OPTION_MISMATCH.getMessage());
					}
				}
			}

		} catch (Exception e) {

			throw e;
		}

		return null;
	}
	
	
	// 將所有選擇題的基本資訊(不包含選項和次數) 設定到QuestionCountVo
	private Map<Integer, QuestionCountVo> setQuestionAnswerVo(int quizId) {
		// 將問題資訊設定給 QuestionAnswerVo
		List<Question> questionList = questionDao.getByQuizId(quizId);
		// 將 Question 轉成 QuestionVo
		Map<Integer, QuestionCountVo> map = new HashMap<>();
		for (Question question : questionList) {
			// 跳過填空題
			if(QuestionType.checkTextType(question.getType())) {
				continue;
			}

			QuestionCountVo vo = new QuestionCountVo(question.getQuestionId(), //
					question.getName(), question.getType(), question.isRequired());

			// 將每題放入map中
			map.put(question.getQuestionId(), vo);

		}
		
		return map;
		
	}
	
	private List<QuestionCountVo> setAndGetQuestionCountVoList(Map<Integer, Map<Integer, Map<String, Integer>>> map,
			Map<Integer, QuestionCountVo> voMap) {
		
		List<QuestionCountVo> voList = new ArrayList<>();
		for(int questionId : map.keySet()) {
			List<OptionsCount> opCountList = new ArrayList<>();
			// 取出對應的 Map<選項編號, Map<選項, 次數>>
			Map<Integer, Map<String, Integer>> codeOpCountmap = map.get(questionId);
			// lambda 寫法
			for(int code : codeOpCountmap.keySet()) {
				Map<String, Integer> opCountMap = codeOpCountmap.get(code);
				for(String opName : opCountMap.keySet()) {
					int count = opCountMap.get(opName);
					OptionsCount opCount = new OptionsCount(code, opName, count);
					opCountList.add(opCount);
				}
			}
			
			// voMap 是之前整理過的 Map<問題編號, QuestionCountVo>，所有選擇題都會有
			QuestionCountVo vo = voMap.get(questionId);
			vo.setOptionsList(opCountList);
			voList.add(vo);
			System.out.println("every voList : " + voList);
		}
		System.out.println(voList);
		return voList;
	}

}
