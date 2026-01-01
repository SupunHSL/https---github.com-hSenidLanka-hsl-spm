<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>

<hms:twrapper>

    <jsp:attribute name="set_manu_active_item">
        <c:set var="active_m_item" scope="request" value="${MENU_ITEM_SHORT_CODE_MANAGER}"/>
    </jsp:attribute>

    <jsp:attribute name="css_file_includes">
        <link href="<c:url value="/css/bootstrap-table.css" />" rel="stylesheet">
    </jsp:attribute>

    <jsp:attribute name="js_file_includes">
        <script src="<c:url value="/js/jquery.form.js" />"></script>
        <script src="<c:url value="/js/bootstrap-table.js" />"></script>
    </jsp:attribute>

    <jsp:attribute name="page_heading">
        <div class="row">
            <div class="col-md-9">
                <h3 class="page-title">
                    <fmt:message key="private.shortcode.page.title"/>
                    <small><fmt:message key="private.shortcode.page.description"/></small>
                </h3>
            </div>
            <div class="col-md-3 page-top-right">
                <security:authorize access="hasRole('ROLE_EDIT_SHORT_CODES')">
                    <button class="btn btn-default btn-theme pull-right"
                            data-toggle='modal'
                            data-target="#addPrivateShortCodeModal">
                        Add Private Short code
                        &nbsp;<i class="fa fa-plus"></i>
                    </button>
                </security:authorize>
            </div>
        </div>
    </jsp:attribute>
    <jsp:attribute name="page_body">

        <div id="table-row" class="row">
            <div id="table-col" class="col-md-12">
                <table id="pvt-short-codes-table"
                       data-toggle="table"
                       data-striped="true"
                       data-pagination="true"
                       data-side-pagination="server"
                       data-search="true"
                       data-show-refresh="true"
                       data-row-style="rowStyle">
                    <thead>
                    <tr>
                        <th data-field="code" data-sortable="true"><fmt:message
                                key="private.shortcode.page.table.codes.column.code.title"/></th>
                        <c:if test="${adminView == true}">
                            <th data-field="userName"><fmt:message
                                    key="private.shortcode.page.table.codes.column.user.title"/></th>
                        </c:if>
                        <th data-field="status" data-formatter="statusOperateFormatter"><fmt:message
                                key="private.shortcode.page.table.codes.column.status.title"/></th>
                        <security:authorize access="hasRole('ROLE_EDIT_SHORT_CODES')">
                            <th data-field="action" data-events="actionOperateEvents"
                                data-formatter="actionOperateFormatter"><fmt:message
                                    key="private.shortcode.page.table.codes.column.action.title"/></th>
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
        <jsp:include page="addPrivateShortCodeModal.jsp"/>
        <jsp:include page="../confirmModal.jsp"/>
    </jsp:attribute>

    <jsp:attribute name="js_inline">
        <script>
            var action;
            const ACTION_ENABLE = 'ENABLE';
            const ACTION_DISABLE = 'DISABLE';
            var shortCodeId;

            $(document).ready(function () {
                refreshShortCodeTable();
            });

            function refreshShortCodeTable() {
                $('#pvt-short-codes-table').bootstrapTable('refresh', {
                    method: 'get',
                    url: '<c:url value="/shortcode-manager/private/get-all/json-data"/>'
                });
            }

            function statusOperateFormatter(value, row, index) {

                if (row.status == "ENABLED") {
                    return [
                        '<span class="label label-active">',
                        value,
                        '</span>'
                    ].join('');
                } else if (row.status == "DISABLED") {
                    return [
                        '<span class="label label-inactive">',
                        value,
                        '</span>'
                    ].join('');
                }
            }

            function actionOperateFormatter(value, row, index) {
                var buttons = '';
                var status = row.status;

                if (status == 'ENABLED') {
                    buttons = buttons + '<button class="btn btn-xs btn-default disable" title="Disable">';
                    buttons = buttons + '<i class="glyphicon glyphicon-ban-circle"></i>';
                    buttons = buttons + '</button>';
                    buttons = buttons + '&nbsp&nbsp';
                } else if (status == 'DISABLED') {
                    buttons = buttons + '<button class="btn btn-xs btn-default enable" title="Enable">';
                    buttons = buttons + '<i class="glyphicon glyphicon-check"></i>';
                    buttons = buttons + '</button>';
                    buttons = buttons + '&nbsp&nbsp';
                }
                return buttons;
            }

            window.actionOperateEvents = {
                'click .disable': function (e, value, row, index) {
                    shortCodeId = row.id;
                    $('#confirmTitle').html('Confirm Disable');
                    $('#confirmText').html('Are you sure you want to disable short code?');
                    $('#btnConfirm').html('Disable');
                    action = ACTION_DISABLE;
                    $('#confirmModal').modal('show');
                },
                'click .enable': function (e, value, row, index) {
                    shortCodeId = row.id;
                    $('#confirmTitle').html('Confirm Activate');
                    $('#confirmText').html('Are you sure you want to enable short code?');
                    $('#btnConfirm').html('Enable');
                    action = ACTION_ENABLE;
                    $('#confirmModal').modal('show');
                }
            };

            $('#btnConfirm').click(function () {
                showLoading();
                if (action == ACTION_DISABLE) {
                    $.get('<c:url value="/shortcode-manager/disable/short-code/"/>' + shortCodeId, function (data, status) {
                        setResultMessage(data);
                        refreshShortCodeTable();
                        $('#modalConfirm').modal('hide');
                        hideLoading();
                    });
                } else if (action == ACTION_ENABLE) {
                    $.get('<c:url value="/shortcode-manager/enable/short-code/"/>' + shortCodeId, function (data, status) {
                        setResultMessage(data);
                        refreshShortCodeTable();
                        $('#modalConfirm').modal('hide');
                        hideLoading();
                    });
                }
            });

            /** start of add form */
            function preSubmitFormAdd(formData, jqForm, options) {
                showLoading();
                return true;
            }

            function postSubmitFormAdd(responseText, statusText, xhr, $form) {
                setResultMessage(responseText);
                refreshShortCodeTable();
                $('#addPrivateShortCodeModal').modal('hide');
                hideLoading();
            }

            var optionsFormAdd = {
                beforeSubmit: preSubmitFormAdd,
                success: postSubmitFormAdd
                //clearForm: true,
                //resetForm: true
            };

            $('#formPvtShortCodeAdd').ajaxForm(optionsFormAdd);
            /** end of add form */

            $('#addPrivateShortCodeModal').on('show.bs.modal', function (event) {
                document.getElementById('formPvtShortCodeAdd').reset();
            });
        </script>
    </jsp:attribute>

</hms:twrapper>