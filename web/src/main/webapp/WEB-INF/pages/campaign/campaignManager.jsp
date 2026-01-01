<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="C" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<hms:twrapper>
    <jsp:attribute name="set_manu_active_item">
        <c:set var="active_m_item" scope="request" value="${MENU_ITEM_CAMPAIGN_MANAGER}"/>
    </jsp:attribute>

    <jsp:attribute name="css_file_includes">
        <link href="<c:url value="/css/bootstrap-table.css" />" rel="stylesheet">
    </jsp:attribute>

    <jsp:attribute name="js_file_includes">
        <%--<script src="<c:url value="/js/moment-datepicker.js" />"></script>
        <script src="<c:url value="/js/bootstrap-datetimepicker.min.js" />"></script>--%>
        <script src="<c:url value="/js/bootstrap-table.js" />"></script>
    </jsp:attribute>

    <jsp:attribute name="page_heading">
        <div class="row">
            <div class="col-md-9">
                <h3 class="page-title">
                    <fmt:message key="campaign.page.title"/>
                    <small><fmt:message key="campaign.page.description"/></small>
                </h3>
            </div>
            <div class="col-md-3 page-top-right">
                <security:authorize access="hasRole('ROLE_EDIT_CAMPAIGNS')">
                    <a class="btn btn-default btn-theme pull-right"
                       href="#" data-toggle="modal" data-target="#campaignAddModal">
                        <fmt:message key="campaign.page.button.create.value"/>
                        &nbsp;<i class="fa fa-plus"></i>
                    </a>
                </security:authorize>
            </div>
        </div>
    </jsp:attribute>
    <jsp:attribute name="page_body">

        <div id="table-row" class="row">

            <div id="table-col" class="col-md-12">
                <div id="resultMsg">
                </div>
                <c:if test="${msg != null}">
                    <div class="alert alert-${css} alert-dismissible" role="alert">
                        <button type="button" class="close" data-dismiss="alert">
                            <span aria-hidden="true">&times;</span>
                            <span class="sr-only">Close</span>
                        </button>
                        <strong> ${msg} </strong>
                    </div>
                </c:if>

                <table id="campaign-table"
                       data-toggle="table"
                       data-striped="true"
                       data-side-pagination="server"
                       data-pagination="true"
                       data-show-refresh="true"
                       data-search="true">

                    <thead>
                    <tr>
                        <th data-field="name" data-sortable="true" data-formatter="nameOperateFormatter">
                            <fmt:message key="campaign.page.table.campaigns.column.name.title"/>
                        </th>
                        <th data-field="campaignType" data-sortable="true">
                            <fmt:message key="campaign.page.table.campaigns.column.type.title"/>
                        </th>
                        <c:if test="${admin}">
                            <th data-field="user" data-sortable="true">
                                <fmt:message key="campaign.page.table.campaigns.column.user.title"/>
                            </th>
                        </c:if>
                        <th data-field="shortCode" data-sortable="true">
                            <fmt:message key="campaign.page.table.campaigns.column.shortcode.title"/>
                        </th>
                        <th data-field="keyword" data-sortable="true">
                            <fmt:message key="campaign.page.table.campaigns.column.keyword.title"/>
                        </th>
                        <th data-field="status" data-sortable="true" data-formatter="statusOperateFormatter">
                            <fmt:message key="campaign.page.table.campaigns.column.status.title"/>
                        </th>
                        <th data-field="startTime" data-sortable="true">
                            <fmt:message key="campaign.page.table.campaigns.column.starttime.title"/>
                        </th>
                        <th data-field="endTime" data-sortable="true">
                            <fmt:message key="campaign.page.table.campaigns.column.endtime.title"/>
                        </th>
                        <security:authorize access="hasRole('ROLE_EDIT_CAMPAIGNS')">
                            <th data-field="action" data-formatter="actionOperateFormatter"
                                data-events="actionOperateEvents">Action
                            </th>
                        </security:authorize>
                    </tr>
                    </thead>

                    <tbody>
                    </tbody>
                </table>
            </div>
        </div>
    </jsp:attribute>

    <jsp:attribute name="after_page_body">
        <jsp:include page="campaignRemoveWarningModal.jsp"/>
        <jsp:include page="campaignStateChangeWarningModal.jsp"/>
        <jsp:include page="campaignAddModal.jsp"/>
        <jsp:include page="../confirmModal.jsp"/>

    </jsp:attribute>


      <jsp:attribute name="js_inline">
        <script type="text/javascript">

            var campaignId;
            const ACTION_START = 'START';
            const ACTION_PAUSE = 'PAUSE';
            const ACTION_STOP = 'STOP';
            const ACTION_DELETE = 'DELETE';

            $(document).ready(function () {
                refreshCampaignTable();
            });

            function refreshCampaignTable() {
                $('#campaign-table').bootstrapTable('refresh', {
                    method: 'get',
                    url: '<c:url value="/campaign-manager/campaigns/get-all/json-data"/>'
                });
            }

            function nameOperateFormatter(value, row, index) {

                if (row.status == "DELETED") {
                    return [
                        '<span class="text-muted">',
                        value,
                        '</span>'
                    ].join('');
                } else {
                    return ['<a class="link-dotted" href="<c:url value="/campaign-manager/details/"/>' + row.id +
                    '"title="View Campaign Details">', value, '</a>'].join('');
                }
            }

            function actionOperateFormatter(value, row, index) {

                var buttons = '';
                var status = row.status;

                if (status == 'PENDING' || status == 'PAUSED') {

                    buttons = buttons + '<button class="btn btn-xs btn-default start" aria-hidden="true" title="Start">';
                    buttons = buttons + '<i class="glyphicon glyphicon-play"></i>';
                    buttons = buttons + '</button>';
                    buttons = buttons + '&nbsp&nbsp';
                }

                if (status == 'RUNNING') {
                    buttons = buttons + '<button class="btn btn-xs btn-default pause" aria-hidden="true" title="Pause">';
                    buttons = buttons + '<i class="glyphicon glyphicon-pause"></i>';
                    buttons = buttons + '</button>';
                    buttons = buttons + '&nbsp&nbsp';
                }

                if (status != 'EXPIRED' && status != 'STOPPED' && status != 'DELETED') {
                    buttons = buttons + '<button class="btn btn-xs btn-default stop" aria-hidden="true" title="Stop">';
                    buttons = buttons + '<i class="glyphicon glyphicon-stop"></i>';
                    buttons = buttons + '</button>';
                    buttons = buttons + '&nbsp&nbsp';
                }

                if (status == 'EXPIRED' || status == 'STOPPED') {
                    buttons = buttons + '<button class="btn btn-xs btn-default delete" aria-hidden="true" title="Delete">';
                    buttons = buttons + '<i class="glyphicon glyphicon-trash"></i>';
                    buttons = buttons + '</button>';
                    buttons = buttons + '&nbsp&nbsp';
                }

                if (status != 'EXPIRED' && status != 'STOPPED' && status != 'DELETED') {
                    buttons = buttons + '<a class="btn btn-xs btn-default edit" aria-hidden="true" ';
                    buttons = buttons + 'href="<c:url value="/campaign-manager/edit/"/>' + row.id + '/' + row.campaignTypeEnum + '" title="Edit">';
                    buttons = buttons + '<i class="glyphicon glyphicon-edit"></i>';
                    buttons = buttons + '</a>';
                }

                return buttons;
            }

            function statusOperateFormatter(value, row, index) {

                if (row.status == "RUNNING") {
                    return [
                        '<span class="label label-running">',
                        value,
                        '</span>'
                    ].join('');
                } else if (row.status == "DELETED") {
                    return [
                        '<span class="label label-deleted">',
                        value,
                        '</span>'
                    ].join('');
                } else if (row.status == "STOPPED") {
                    return [
                        '<span class="label label-stopped">',
                        value,
                        '</span>'
                    ].join('');
                } else if (row.status == "PAUSED") {
                    return [
                        '<span class="label label-paused">',
                        value,
                        '</span>'
                    ].join('');
                } else if (row.status == "SCHEDULED") {
                    return [
                        '<span class="label label-scheduled">',
                        value,
                        '</span>'
                    ].join('');
                } else if (row.status == "EXPIRED") {
                    return [
                        '<span class="label label-expired">',
                        value,
                        '</span>'
                    ].join('');
                } else if (row.status == "PENDING") {
                    return [
                        '<span class="label label-pending">',
                        value,
                        '</span>'
                    ].join('');
                }
            }

            var action;

            window.actionOperateEvents = {
                'click .start': function (e, value, row, index) {
                    campaignId = row.id;
                    $('#confirmTitle').html('Confirm start');
                    $('#confirmText').html('Are you sure you want to start the campaign?');
                    $('#btnConfirm').html('Start');
                    action = ACTION_START;
                    $('#confirmModal').modal('show');
                },
                'click .pause': function (e, value, row, index) {
                    campaignId = row.id;
                    $('#confirmTitle').html('Confirm pause');
                    $('#confirmText').html('Are you sure you want to pause the campaign?');
                    $('#btnConfirm').html('Pause');
                    action = ACTION_PAUSE;
                    $('#confirmModal').modal('show');
                },
                'click .stop': function (e, value, row, index) {
                    campaignId = row.id;
                    $('#confirmTitle').html('Confirm Stop');
                    $('#confirmText').html('Are you sure you want to stop the campaign?');
                    $('#btnConfirm').html('Stop');
                    action = ACTION_STOP;
                    $('#confirmModal').modal('show');
                },
                'click .delete': function (e, value, row, index) {
                    campaignId = row.id;
                    $('#confirmTitle').html('Confirm Delete');
                    $('#confirmText').html('Are you sure you want to delete the campaign?');
                    $('#btnConfirm').html('Delete');
                    action = ACTION_DELETE;
                    $('#confirmModal').modal('show');
                }
            };

            $('#btnConfirm').click(function () {
                showLoading();
                if (action == ACTION_START) {
                    $.get('<c:url value="/campaign-manager/start/"/>' + campaignId, function (data, status) {
                        setResultMessage(data);
                        refreshCampaignTable();
                        $('#modalConfirm').modal('hide');
                        hideLoading();
                    });
                } else if (action == ACTION_PAUSE) {
                    $.get('<c:url value="/campaign-manager/pause/"/>' + campaignId, function (data, status) {
                        setResultMessage(data);
                        refreshCampaignTable();
                        $('#modalConfirm').modal('hide');
                        hideLoading();
                    });
                } else if (action == ACTION_STOP) {
                    $.get('<c:url value="/campaign-manager/stop/"/>' + campaignId, function (data, status) {
                        setResultMessage(data);
                        refreshCampaignTable();
                        $('#modalConfirm').modal('hide');
                        hideLoading();
                    });
                } else if (action == ACTION_DELETE) {
                    $.get('<c:url value="/campaign-manager/remove/"/>' + campaignId, function (data, status) {
                        setResultMessage(data);
                        refreshCampaignTable();
                        $('#modalConfirm').modal('hide');
                        hideLoading();
                    });
                }
            });
        </script>

    </jsp:attribute>


</hms:twrapper>