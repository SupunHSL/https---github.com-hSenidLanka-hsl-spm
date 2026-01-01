<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 6/16/16
  Time: 3:23 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="C" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<div id="tabFailVoteResponses" class="tab-pane fade">

    <br>

    <div id="failVoteResponsesTableDiv">
        <div class="row">
            <div class="col-md-6"></div>
            <div class="col-md-2">
                <button id="btnRefreshFailedVR" class="btn" title="Refresh" style="display:none; width:100%;">
                    Reset Filter&nbsp;&nbsp;<i class="fa fa-undo"></i>
                </button>
            </div>
            <div class="col-md-4">
                <div id="failedVRDateRange" name="failedVRDateRange" class="date-range-picker-div">
                    <i class="fa fa-calendar-o"></i>&nbsp;
                    <span>Filter by time range</span> <b class="caret"></b>
                </div>
            </div>
        </div>
        <br>

        <div class="row">

            <div id="table-col" class="col-md-12">

                <input type="text" hidden="true" id="currentCampaignId" name="campaign_id"
                       value="${selectedCampaign.id}">

                <table id="campaign-fail-response-table"
                       data-toggle="table"
                       data-striped="true"
                       data-side-pagination="server"
                       data-pagination="true"
                       data-search="true"
                       data-show-refresh="true"
                       data-search-placeholder="Search by Phone Number or Received Message"
                       data-search-width="320px">

                    <thead>
                    <tr>
                        <th data-field="phoneNumber" data-sortable="true">
                            <fmt:message key="campaign.response.page.table.responses.column.number.title"/>
                        </th>
                        <th data-field="response" data-sortable="true">
                            <fmt:message key="campaign.response.page.table.responses.column.received.title"/>
                        </th>
                        <th data-field="receivedTime" data-sortable="true">
                            <fmt:message key="campaign.response.page.table.responses.column.time.title"/>
                        </th>
                        <c:if test="${selectedCampaign.status != 'EXPIRED' && selectedCampaign.status != 'STOPPED'}">
                            <th data-field="action" data-formatter="failedVResponseActionOperateFormatter"
                                data-events="failedVResponseActionOperateEvents">
                                <fmt:message key="campaign.response.page.table.responses.column.action.title"/>
                            </th>
                        </c:if>
                    </tr>
                    </thead>

                    <tbody>
                    </tbody>
                </table>

                <div class="col-md-6 pull-right">
                    <div class="row">
                        <div class="col-md-8">
                            <div id="analyzeAllResponseProgressBar" class="progress"
                                 style="margin-top: 5px; display: none">
                                <div class="progress-bar progress-bar-striped active" role="progressbar"
                                     aria-valuenow="100" aria-valuemin="0" aria-valuemax="100" style="width:100%">
                                </div>
                            </div>
                        </div>
                        <div class="col-md-4">
                            <button class="btn btn-hms-theme pull-right" id="btnAnalyzeAll">
                                <span class="glyphicon glyphicon-flash"></span> Find Matches
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <div id="failAnalyticalResultDiv" style="display: none">
        <h4 id="spanAllMatches" class="text-info"></h4>
        <ul class="list-group" id="results"></ul>
        <div class="row">
            <div class="col-md-5">
                <button id="btnFailAnalyticalResultBack" class="btn btn-hms-theme">
                    Back
                </button>
                <button id="btnAssignSelected" class="btn btn-hms-theme" style="display: none">
                    Save Selections
                </button>
            </div>
            <div class="col-md-2">
                <div id="analyzeAllResponsePaginationProgressBar" class="progress"
                     style="margin-top: 5px; display: none">
                    <div class="progress-bar progress-bar-striped active" role="progressbar"
                         aria-valuenow="100" aria-valuemin="0" aria-valuemax="100" style="width:100%">
                    </div>
                </div>
            </div>
            <div class="col-md-5">
                <ul id="failedAnalyzedResultPaginationList" class="pagination pull-right margin-0">
                </ul>
            </div>
        </div>
    </div>
</div>
