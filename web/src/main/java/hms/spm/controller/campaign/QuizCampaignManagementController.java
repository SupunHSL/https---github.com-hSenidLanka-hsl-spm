/*
 * (C) Copyright 2016 hSenid Mobile Solutions (Pvt) Limited.
 * All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 * @Author Yasitha Thilakaratne
 * @Since 10/14/16 5:12 PM
 */

package hms.spm.controller.campaign;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import hms.spm.core.service.CampaignManagementException;
import hms.spm.core.service.QuestionService;
import hms.spm.orm.dto.*;
import hms.spm.orm.factory.QuestionFactory;
import hms.spm.orm.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
@RequestMapping("campaign-manager/quiz-campaign")
public class QuizCampaignManagementController extends CampaignManagementController {

    private static final Logger logger = LoggerFactory.getLogger(QuizCampaignManagementController.class);

    @Autowired
    private QuestionService questionService;

    @RequestMapping(value = "/admin/save", method = RequestMethod.POST)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    public String createCampaignByAdmin(@ModelAttribute QuizCampaign currentCampaign,
                                        @RequestParam("daterange") String dateRange,
                                        ModelMap modelMap,
                                        RedirectAttributes redirectAttributes) {
        try {
            if (!isAdmin()) {
                return "redirect:/403";
            }
            return saveCampaignByAdmin(currentCampaign, dateRange, modelMap, redirectAttributes);
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "/user/save", method = RequestMethod.POST)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    public String createCampaignByUser(@ModelAttribute("currentCampaign") QuizCampaign currentCampaign,
                                       @RequestParam("daterange") String dateRange,
                                       @RequestParam("activeQuestionId") String activeQId,
                                       RedirectAttributes redirectAttributes) {
        try {
            if (activeQId != null && !activeQId.isEmpty()) {
                Question activeQuestion = questionService.getQuestionById(Long.parseLong(activeQId));
                currentCampaign.setActiveQuestion(activeQuestion);
            }
            return saveCampaignByUser(currentCampaign, dateRange, redirectAttributes, CampaignType.QUIZ);
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "/questions/json-data/{campId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto getAllQuestionsOfCamp(@PathVariable("campId") long campaignId,
                                        @RequestParam(value = "offset", required = false) Integer offset,
                                        @RequestParam(value = "limit", required = false) Integer limit,
                                        @RequestParam(required = false, value = "search") String searchKey) {
        try {
            QuizCampaign campaign = (QuizCampaign) campaignService.getCampaignById(campaignId);

            User campaignUser = campaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            List<Question> questions =
                    questionService.getNonDeletedQuestionsByCampaign(campaign, searchKey, limit, offset, null, null);

            List<QuestionDto> questionDtos = new ArrayList<>();
            for (Question question : questions) {
                questionDtos.add(new QuestionDto(question.getId(), question.getQuestion(),
                        question.getQuestionType().name(), question.getQuestionType().getDisplayName(),
                        question.getStatus().name(), question.getQuizCampaign().getId(),
                        prepareDateRangeString(question.getStartTime(), question.getEndTime())));
            }

            return new ObjectListWrapperDto(questionService.getNonDeletedQuestionCountByCampaign(campaign,
                    searchKey), questionDtos);
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/question-answers/json-data/{questionId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<Object> getAnswersOfQuestion(@PathVariable("questionId") long questionId) {

        try {
            Question question = questionService.getQuestionById(questionId);

            User campaignUser = question.getQuizCampaign().getUser();

            if (!isAuthorizedUser(campaignUser))
                return Collections.emptyList();

            List<Object> answers = new ArrayList<>();
            if (question instanceof TrueFalseQuestion) {
                TrueFalseQuestion tfQuestion = (TrueFalseQuestion) question;
                answers.add(new TFAnswerDto(questionId, tfQuestion.isAnswer(), tfQuestion.getCorrectResponse(),
                        tfQuestion.getIncorrectResponse()));
            } else if (question instanceof MultiChoiceQuestion) {
                Set<MCQAnswer> mcqAnswers = ((MultiChoiceQuestion) question).getMCQAnswers();
                for (MCQAnswer mcqAnswer : mcqAnswers) {
                    answers.add(new MCQAnswerDto(mcqAnswer.getId(), mcqAnswer.getChoiceCode(), mcqAnswer.getChoice(),
                            mcqAnswer.isCorrect(), mcqAnswer.getStatus().name()));
                }
            } else if (question instanceof OpenEndedQuestion) {
                Set<OEAnswer> oeAnswers = ((OpenEndedQuestion) question).getAnswers();
                for (OEAnswer oeAnswer : oeAnswers) {
                    answers.add(new OEAnswerDto(oeAnswer.getId(), oeAnswer.getAnswer(), oeAnswer.getStatus().name()));
                }
            }
            return answers;

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return Collections.emptyList();
        }
    }

    @RequestMapping(value = "/questions/add", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto addQuestion(@RequestParam("question") String questionText,
                              @RequestParam("quizCampaign") Campaign campaign,
                              @RequestParam("questionType") Question.QuestionType questionType,
                              @RequestParam Map<String, String> request) {

        try {
            User campaignUser = campaign.getUser();
            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            Question question = QuestionFactory.createQuestion(questionType, questionText, (QuizCampaign) campaign);
            setQuestionDuration(question, request);
            extractAndSetAnswersForQuestion(question, request);

            ResponseEntityDto responseEntityDto;
            try {
                questionService.createQuestion(question);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS, readResourceBundle(
                        "campaign.controller.question.add.success"));
            } catch (CampaignManagementException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }
            return responseEntityDto;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/questions/update", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto editQuestion(@RequestParam("id") long questionId,
                               @RequestParam("question") String questionText,
                               @RequestParam Map<String, String> request) {
        try {
            Question question = questionService.getQuestionById(questionId);

            QuizCampaign campaign = question.getQuizCampaign();
            User campaignUser = campaign.getUser();
            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            question.setQuestion(questionText);
            setQuestionDuration(question, request);
            extractAndSetAnswersForQuestion(question, request);

            ResponseEntityDto responseEntityDto;
            try {
                questionService.updateQuestion(question);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS, readResourceBundle(
                        "campaign.controller.question.update.success"));
            } catch (CampaignManagementException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }
            return responseEntityDto;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/set-active-question/{campaignId}/{questionId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto setActiveQuestion(@PathVariable("campaignId") long campaignId,
                                    @PathVariable("questionId") long questionId) {
        try {
            QuizCampaign campaign = (QuizCampaign) campaignService.getCampaignById(campaignId);
            User campaignUser = campaign.getUser();
            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            ResponseEntityDto responseEntityDto;
            try {
                Question question = questionService.getQuestionById(questionId);
                campaignService.setActiveQuestion(campaign, question,
                        QuizCampaign.ActiveQuestionSetting.SELECT_MANUALLY);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS, readResourceBundle(
                        "campaign.controller.question.set.active.success"));
            } catch (CampaignManagementException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }
            return responseEntityDto;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/questions/delete/{campaignId}/{questionId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto deleteQuestion(@PathVariable("campaignId") long campaignId,
                                 @PathVariable("questionId") long questionId) {
        try {
            QuizCampaign campaign = (QuizCampaign) campaignService.getCampaignById(campaignId);
            User campaignUser = campaign.getUser();
            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);
            ResponseEntityDto responseEntityDto;
            try {
                questionService.deleteQuestion(questionId);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS, readResourceBundle(
                        "campaign.controller.question.set.active.success"));
            } catch (CampaignManagementException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }
            return responseEntityDto;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/question/duration/check", method = RequestMethod.POST)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public String checkQuestionActiveDuration(@RequestParam("campaignId") long campaignId,
                                              @RequestParam("duration") String duration) {
        try {
            QuizCampaign campaign = (QuizCampaign) campaignService.getCampaignById(campaignId);
            User campaignUser = campaign.getUser();
            if (!isAuthorizedUser(campaignUser))
                return ERROR_FORBIDDEN;

            Date [] dates = extractDatesFromRange(duration);
            return Boolean.toString(!questionService.isOverlappingTimeRange(campaign, dates[0], dates[1]));

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return ERROR_SERVER_PROCESS_FAILURE;
        }
    }

    @RequestMapping(value = "/get-winner/{campaignId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto getQuizWinner(@PathVariable("campaignId") long campaignId) {
        try {
            QuizCampaign campaign = (QuizCampaign) campaignService.getCampaignById(campaignId);
            User campaignUser = campaign.getUser();
            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            CampaignResponse campaignResponse = null;
            if (QuizCampaign.WinnerSelectionMethod.RANDOM.equals(campaign.getWinnerSelectionMethod())) {
                campaignResponse = campaignResponseService.getRandomResponse(campaign);
            } else if (QuizCampaign.WinnerSelectionMethod.POSITION_BASED.equals(campaign.getWinnerSelectionMethod())) {
                campaignResponse =
                        campaignResponseService.getResponseByPosition(campaign, campaign.getWinnerPosition());
            }
            CampaignResponseDto campaignResponseDto = null;
            if (campaignResponse != null) {
                campaignResponseDto =
                        new CampaignResponseDto(campaignResponse.getId(), campaignResponse.getPhoneNumber(),
                                campaignResponse.getResponse(), campaignResponse.getReceivedTime(),
                                campaignResponse.getStatus(), campaign.getId(),
                                campaignResponse.getCorelationId(), false);
            }
            return campaignResponseDto;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    private void setQuestionDuration(Question question, Map<String, String> request) {
        if (QuizCampaign.ActiveQuestionSetting.SCHEDULED.equals(question.getQuizCampaign().getActiveQuestionSetting())) {
            String dateRange = request.get("qTimeRange");
            if (dateRange != null && !dateRange.isEmpty()) {
                Date[] dates = extractDatesFromRange(dateRange);
                question.setStartTime(dates[0]);
                question.setEndTime(dates[1]);
            }
        }
    }

    private void extractAndSetAnswersForQuestion(Question question, Map<String, String> request) {
        switch (question.getQuestionType()) {
            case TRUE_FALSE:
                TrueFalseQuestion trueFalseQuestion = (TrueFalseQuestion) question;
                trueFalseQuestion.setAnswer(Boolean.valueOf(request.get("answer")));
                trueFalseQuestion.setCorrectResponse(request.get("correctResponse"));
                trueFalseQuestion.setIncorrectResponse(request.get("incorrectResponse"));
                break;
            case MULTI_CHOICE:
                MultiChoiceQuestion multiChoiceQuestion = (MultiChoiceQuestion) question;
                multiChoiceQuestion.setMCQAnswers(extractQuizMCQAnswers(request, multiChoiceQuestion));
                break;
            case OPEN_ENDED:
                OpenEndedQuestion openEndedQuestion = (OpenEndedQuestion) question;
                openEndedQuestion .setAnswers(extractQuizOEAnswers(request, openEndedQuestion));
                break;
        }
    }

    private Set<MCQAnswer> extractQuizMCQAnswers(Map<String, String> request, MultiChoiceQuestion question) {
        Set<MCQAnswer> answers = new LinkedHashSet<>();
        for (Map.Entry<String, String> param : request.entrySet()) {
            if (param.getKey().contains("ac-")) {
                MCQAnswer mcqAnswer = new MCQAnswer();
                mcqAnswer.setChoiceCode(param.getValue());
                String index = param.getKey().split("ac-")[1];
                String choice = request.get("at-" + index);
                mcqAnswer.setChoice(choice);
                mcqAnswer.setCorrect(request.get("ans-correct-" + index) != null);
                if ("on".equals(request.get("as-" + index))) {
                    mcqAnswer.setStatus(MCQAnswer.MCQAnswerStatus.ENABLED);
                } else {
                    mcqAnswer.setStatus(MCQAnswer.MCQAnswerStatus.DISABLED);
                }
                try {
                    long answerId = Long.parseLong(request.get("ai-" + index));
                    mcqAnswer.setId(answerId);
                } catch (NumberFormatException e) {
                    //to ignore NumberFormatException
                }
                mcqAnswer.setMultiChoiceQuestion(question);
                answers.add(mcqAnswer);
            }
        }
        return answers;
    }

    private Set<OEAnswer> extractQuizOEAnswers(Map<String, String> request, OpenEndedQuestion question) {
        Set<OEAnswer> answers = new LinkedHashSet<>();
        for (Map.Entry<String, String> param : request.entrySet()) {
            if (param.getKey().contains("at-")) {
                OEAnswer oeAnswer = new OEAnswer();
                oeAnswer.setAnswer(param.getValue());
                oeAnswer.setQuestion(question);
                String index = param.getKey().split("at-")[1];
                if ("on".equals(request.get("as-" + index))) {
                    oeAnswer.setStatus(OEAnswer.OEAnswerStatus.ENABLED);
                } else {
                    oeAnswer.setStatus(OEAnswer.OEAnswerStatus.DISABLED);
                }
                try {
                    long answerId = Long.parseLong(request.get("ai-" + index));
                    oeAnswer.setId(answerId);
                } catch (NumberFormatException e) {
                    //to ignore NumberFormatException
                }
                answers.add(oeAnswer);
            }
        }
        return answers;
    }
}
