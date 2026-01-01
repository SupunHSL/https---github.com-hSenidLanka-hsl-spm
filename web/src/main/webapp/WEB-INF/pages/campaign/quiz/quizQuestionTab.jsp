<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 7/6/16
  Time: 3:07 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="C" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<div id="tabQuestions" class="tab-pane fade">
    <br>

    <div class="col-md-12">
        <c:if test="${selectedCampaign.activeQuestionSetting == 'SELECT_MANUALLY'}">
            <p class="text-muted">Please <span class="text-info">select a question from a table</span> to set active.
            </p>
        </c:if>
        <div class="row">

            <div id="top-right" class="col-md-12 text-right">
                <c:if test="${selectedCampaign.status != 'EXPIRED' && selectedCampaign.status != 'STOPPED'}">
                    <security:authorize access="hasRole('ROLE_EDIT_CAMPAIGNS')">
                        <button class="btn btn-default btn-theme"
                                href="#" data-toggle="modal" data-target="#createQuestionModal">
                            Add Question
                            &nbsp;<i class="fa fa-plus"></i>
                        </button>
                    </security:authorize>
                </c:if>
            </div>
        </div>

        <table id="campaign-question-table"
                <c:if test="${selectedCampaign.activeQuestionSetting == 'SELECT_MANUALLY'}">
                    data-select-item-name="radio"
                </c:if>
               data-toggle="table"
               data-striped="true"
               data-side-pagination="server"
               data-pagination="true"
               data-show-refresh="true"
               data-search="true"
               data-search-placeholder="Search by Question"
               data-search-width="200px">
            <thead>
            <tr>
                <c:if test="${selectedCampaign.activeQuestionSetting == 'SELECT_MANUALLY'}">
                    <th data-field="state" data-radio="true" data-maintain-selected="true"></th>
                </c:if>
                <th data-field="question" data-width="50%" data-sortable="true">
                    Question
                </th>
                <th data-field="typeDisplayName">
                    Type
                </th>
                <c:if test="${selectedCampaign.status != 'EXPIRED' && selectedCampaign.status != 'STOPPED'}">
                    <th data-field="action" data-formatter="questionTableActionOperateFormatter"
                        data-events="questionTableActionOperateEvents">
                        Action
                    </th>
                </c:if>
            </tr>
            </thead>

            <tbody>
            </tbody>
        </table>
    </div>

</div>
