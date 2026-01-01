<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 7/6/16
  Time: 3:46 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<div id="createQuestionModal" class="modal fade modal-theme" role="dialog">
    <div class="modal-dialog" style="width: 750px;">

        <div class="modal-content">
            <div class="modal-header">
                <button type="button" class="close" data-dismiss="modal">&times;</button>
                <h4 class="modal-title">Add Question</h4>
            </div>
            <form role="form" id="formAddQuestion"
                  action="<c:url value="/campaign-manager/quiz-campaign/questions/add"/>"
                  method="post">
                <div class="modal-body">

                    <input type="hidden" id="campaignId" name="quizCampaign" value="${selectedCampaign.id}"/>

                    <div class="form-group">
                        <label for="txtQuestion">
                            Question
                        </label>
                        <input type="text" class="form-control input-sm" id="txtQuestion" name="question"
                               required="true" maxlength="100"/>
                    </div>

                    <div class="form-group">
                        <label for="cmbQuestionType">
                            Type
                        </label>
                        <select class="form-control" id="cmbQuestionType" name="questionType" required="true">
                            <option selected="true" disabled="true" value="">Select Question Type</option>
                            <c:forEach var="qType" items="${questionType}" varStatus="i">
                                <option value="${qType}">${qType.displayName}</option>
                            </c:forEach>
                        </select>
                    </div>

                    <c:if test="${selectedCampaign.activeQuestionSetting == 'SCHEDULED'}">
                        <div class="form-group">
                            <label for="cmbQuestionType">
                                Active Duration
                            </label>

                            <div class="input-group">
                                <input type="text" id="txtDateRange" class="form-control no-typing" name="qTimeRange"
                                       value="" required="true"/>
                                <span class="input-group-addon">
                                    <i class="fa fa-calendar-o"></i>
                                </span>
                            </div>
                            <span id="date-range-availability-warn"></span>
                        </div>
                    </c:if>

                    <div id="sectionAddModalTFQuestions" style="display: none">
                    </div>


                    <div id="sectionAddModalMCQuestions" style="display: none">
                        <div class="form-group">
                            <label for="sectionAddModalMCQAnswers">Answers</label>

                            <div id="sectionAddModalMCQAnswers">
                            </div>
                            <a class="btn btn-default" id="addMoreMCQAnswer" href="javascript:void(0)">
                                + Add answer</a>
                        </div>
                    </div>

                    <div id="sectionAddModalOEQuestions" style="display: none">
                        <div class="form-group">
                            <label for="cmbQuestionType">Answers</label>

                            <div id="sectionAddModalOEQAnswers">
                            </div>
                            <a class="btn btn-default" id="addMoreOEAnswer" href="javascript:void(0)">
                                + Add answer</a>
                        </div>
                    </div>

                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-default" data-dismiss="modal">
                        <fmt:message key="spm.modal.button.close.value"/>
                    </button>

                    <button type="submit" class="btn btn-theme">
                        <fmt:message key="spm.modal.button.save.value"/>
                        &nbsp;<i class="fa fa-check"></i>
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>
