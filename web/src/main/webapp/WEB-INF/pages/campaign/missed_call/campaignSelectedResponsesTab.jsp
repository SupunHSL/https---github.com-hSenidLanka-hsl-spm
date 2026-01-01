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
  User: bethmi
  Date: 5/11/16
  Time: 4:33 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="C" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<div id="tabSelectedResponses" class="tab-pane fade">

    <br>

    <div class="row">
        <input type="text" hidden="true" id="Campaign-id" name="campaign-id"
               value="${selectedCampaign.id}">

        <div class="col-md-6"></div>
        <div class="col-md-2">
            <button id="btnRefreshSelectedResponse" class="btn" title="Refresh" style="display:none; width: 100%;">
                Reset Filter&nbsp;&nbsp;<i class="fa fa-undo"></i>
            </button>
        </div>
        <div class="col-md-4-point-5 pull-right">
            <div id="daterangeSelectedResponse" name="daterangeSelectedResponse" class="date-range-picker-div">
                <i class="fa fa-calendar-o"></i>&nbsp;
                <span>Filter by time range</span> <b class="caret"></b>
            </div>
        </div>
        <button type="submit" hidden="true" id="searchButton"></button>
    </div>

    <div id="table-row" class="row">

        <div id="table-col" class="col-md-12">

            <input type="text" hidden="true" id="currentCampaignId" name="campaign_id"
                   value="${selectedCampaign.id}">

            <table id="campaign-selected-response-table"
                   data-toggle="table"
                   data-striped="true"
                   data-side-pagination="server"
                   data-pagination="true"
                   data-sort-name="receivedTime"
                   data-sort-order="desc"
                   data-show-refresh="true"
                   data-search="true"
                   data-search-placeholder="Search by Phone Number or Received Message"
                   data-search-width="320px"
                   data-row-style="rowStyle">
                <thead>
                <tr>
                    <th data-field="phoneNumber" data-sortable="true">
                        <fmt:message key="campaign.selected.tab.table.selected.column.number.title"/>
                    </th>
                    <th data-field="response" data-sortable="true">
                        <fmt:message key="campaign.selected.tab.table.selected.column.received.title"/>
                    </th>
                    <th data-field="receivedTime" data-sortable="true">
                        <fmt:message key="campaign.selected.tab.table.selected.column.time.title"/>
                    </th>
                    <c:if test="${selectedCampaign.status != 'EXPIRED' && selectedCampaign.status != 'STOPPED'}">
                        <th data-field="action" data-formatter="SelectedResponseActionOperateFormatter"
                            data-events="SelectedResponseActionOperateEvents">
                            <fmt:message key="campaign.selected.tab.table.selected.column.action.title"/>
                        </th>
                    </c:if>
                </tr>
                </thead>

                <tbody>
                </tbody>
            </table>

        </div>
    </div>
    <div id="top-left">
        <security:authorize access="hasRole('ROLE_EDIT_CAMPAIGNS')">
            <button id="btnDeselectAllResponses" class="btn btn-default btn-hms-theme btn-theme">
                <fmt:message key="campaign.page.button.deselect.all.responses"/>
            </button>
        </security:authorize>
    </div>
</div>


