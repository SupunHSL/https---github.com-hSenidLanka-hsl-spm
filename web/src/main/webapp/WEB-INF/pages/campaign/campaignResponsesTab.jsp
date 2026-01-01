<%--
  ~  (C) Copyright 2015 hSenid Mobile Solutions (Pvt) Limited.
  ~  All Rights Reserved.
  ~ <p/>
  ~ These materials are unpublished, proprietary, confidential source code of
  ~ hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
  ~ of hSenid Mobile Solutions (Pvt) Limited.
  ~ <p/>
  ~ hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
  ~ property rights in these materials.
  ~
  --%>

<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 12/22/15
  Time: 9:51 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="C" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<div id="tabResponses" class="tab-pane fade">

    <br>

    <div class="row">
        <div class="col-md-12">

            <input type="text" hidden="true" id="Campaign-id" name="campaign-id"
                   value="${selectedCampaign.id}">

            <div class="row">

                <div class="col-md-5">
                    <div class="campaign-desc-tab-title">
                        <i class="fa fa-envelope"></i> Received Responses
                    </div>
                </div>

                <div class="col-md-2">
                    <button id="btnRefresh" class="btn" title="Refresh" style="display:none; width: 100%;">
                        Reset Filter&nbsp;&nbsp;<i class="fa fa-undo"></i>
                    </button>
                </div>

                <div class="col-md-4-point-5">
                    <div id="daterange" name="daterange" class="date-range-picker-div">
                        <i class="fa fa-calendar-o"></i>&nbsp;
                        <span>Filter by date range</span> <b class="caret"></b>
                    </div>
                </div>
                <div class="col-md-1-point-5">
                    <security:authorize access="hasRole('ROLE_ViEW_REPORTS')">
                        <div class="dropdown">
                            <button class="btn dropdown-toggle" type="button"
                                    style="width: 100%; border-left: 3px solid #ff5858"
                                    data-toggle="dropdown">Export
                                <span class="caret"></span></button>
                            <ul class="dropdown-menu pull-right">
                                <li><a href="javascript: void (0)" onclick="downloadReport('pdf')">PDF</a></li>
                                <li><a href="javascript: void (0)" onclick="downloadReport('csv')">CSV</a></li>
                            </ul>
                        </div>
                    </security:authorize>
                </div>

            </div>

        </div>

    </div>

    <br/>

    <div id="table-row" class="row">

        <div id="table-col" class="col-md-12">

            <input type="text" hidden="true" id="currentCampaignId" name="campaign_id"
                   value="${selectedCampaign.id}">

            <table id="campaign-response-table"
                   data-toggle="table"
                   data-striped="true"
                   data-side-pagination="server"
                   data-pagination="true"
                   data-show-refresh="true"
                   data-search="true"
                   data-search-placeholder="Enter Phone Number or Received Message"
                   data-search-width="320px"
                    <c:if test="${selectedCampaign.campaignType == 'FEEDBACK'}">
                        data-click-to-select="true"
                        data-response-handler="responseHandler"
                    </c:if>
                    >

                <thead>
                <tr><c:if test="${selectedCampaign.campaignType == 'FEEDBACK'}">
                    <th data-field="state" data-checkbox="true" data-maintain-selected="true"></th>
                </c:if>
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
                        <th data-field="action" data-formatter="actionOperateFormatter"
                            data-events="actionOperateEvents">
                            <fmt:message key="campaign.response.page.table.responses.column.action.title"/>
                        </th>
                    </c:if>
                </tr>
                </thead>

                <tbody>
                </tbody>
            </table>

        </div>
    </div>
    <c:if test="${selectedCampaign.campaignType == 'FEEDBACK'}">
        <div id="top-left">
            <security:authorize access="hasRole('ROLE_EDIT_CAMPAIGNS')">
                <button id="btnSelectResponses" class="btn btn-default btn-hms-theme btn-theme">
                    <fmt:message key="campaign.page.button.select.responses"/>
                </button>
            </security:authorize>
        </div>
    </c:if>
</div>