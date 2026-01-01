<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 7/8/16
  Time: 1:15 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<%--Edit TFQ modal--%>

<div id="ediQuestionModal" class="modal fade modal-theme" role="dialog">
    <div class="modal-dialog" style="width: 750px">

        <div class="modal-content">
            <div class="modal-header">
                <button type="button" class="close" data-dismiss="modal">&times;</button>
                <h4 id="questionEditTitle" class="modal-title"></h4>
            </div>
            <form role="form" id="formEditTFQuestion"
                  action="<c:url value="/campaign-manager/quiz-campaign/questions/update"/>"
                  method="post">
                <div class="modal-body">
                    <input type="hidden" id="qIdEdit" name="id">
                    <input type="hidden" name="quizCampaign" value="${selectedCampaign.id}"/>

                    <div class="form-group">
                        <label for="txtQuestionEdit">Question</label>
                        <input type="text" class="form-control input-sm" id="txtQuestionEdit" name="question"
                               required="true" maxlength="100">
                    </div>

                    <c:if test="${selectedCampaign.activeQuestionSetting == 'SCHEDULED'}">

                        <div class="form-group">
                            <label for="txtDateRangeTF">Active Duration</label>

                            <div class="input-group">
                                <input type="text" id="txtDateRangeTF" class="form-control no-typing" name="qTimeRange"
                                       required="true"/>
                                <span class="input-group-addon">
                                    <i class="fa fa-calendar-o"></i>
                                </span>
                            </div>
                        </div>
                    </c:if>

                    <div id="sectionEditModalTFQuestions">
                    </div>

                    <div class="form-group" id="sectionEditModalMCQuestion">
                        <label for="sectionEditModalMCQAnswers">Answers</label>

                        <div id="sectionEditModalMCQAnswers">
                        </div>
                        <a class="btn btn-default" id="addEditMCQAnswer" href="javascript:void(0)">
                            + Add answer</a>
                    </div>
                    <div class="form-group" id="sectionEditModalOEQuestion">
                        <label for="sectionEditModalOEQAnswers">Answers</label>

                        <div id="sectionEditModalOEQAnswers">
                        </div>
                        <a class="btn btn-default" id="addEditOEAnswer" href="javascript:void(0)">
                            + Addanswer</a>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="submit" class="btn btn-default btn-theme">
                        <fmt:message key="spm.modal.button.save.value"/>
                        &nbsp;<i class="fa fa-check"></i>
                    </button>
                    <button type="button" class="btn btn-default" data-dismiss="modal">
                        <fmt:message key="spm.modal.button.close.value"/>
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>