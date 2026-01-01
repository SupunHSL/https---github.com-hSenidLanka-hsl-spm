<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>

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
                    <fmt:message key="shared.shortcode.page.title"/>
                    <small><fmt:message key="shared.shortcode.page.description"/></small>
                </h3>
            </div>
            <div class="col-md-3 page-top-right">
                <security:authorize access="hasRole('ROLE_EDIT_SHORT_CODES')">
                    <c:if test="${adminView == true}">
                        <a class="btn btn-default btn-theme pull-right"
                           data-toggle='modal'
                           data-target="#addSharedShortCodeModal">
                            <fmt:message key="shared.shortcode.page.button.create.value"/>
                            &nbsp;<i class="fa fa-plus"></i>
                        </a>
                    </c:if>
                </security:authorize>
            </div>
        </div>
    </jsp:attribute>
    <jsp:attribute name="page_body">

        <div id="table-row" class="row">
            <div id="table-col" class="col-md-12">
                <table id="shared-short-codes-table"
                       data-toggle="table"
                       data-striped="true"
                       data-pagination="true"
                       data-side-pagination="server"
                       data-show-refresh="true"
                       data-search="true"
                       data-row-style="rowStyle">
                    <thead>
                    <tr>
                        <th data-field="code" data-sortable="true" <c:if test="${adminView}">
                            data-formatter="codeOperateFormatter" data-events="codeOperateEvents"</c:if>>
                            <fmt:message key="shared.shortcode.page.table.codes.column.code.title"/></th>
                        <th data-field="status" data-formatter="statusOperateFormatter"><fmt:message
                                key="shared.shortcode.page.table.codes.column.status.title"/></th>
                        <security:authorize access="hasRole('ROLE_EDIT_SHORT_CODES')">
                            <c:if test="${adminView}">
                            <th data-field="action"
                                data-formatter="actionOperateFormatter" data-events="actionOperateEvents">
                                <fmt:message key="shared.shortcode.page.table.codes.column.action.title"/>
                            </th>
                            </c:if>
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
        <jsp:include page="addSharedShortCodeModal.jsp"/>
        <jsp:include page="assignSharedShortCodeModal.jsp"/>
        <jsp:include page="sharedShortCodeDetailModal.jsp"/>
        <jsp:include page="sharedShortCodeUserRemoveWarningModal.jsp"/>
        <jsp:include page="../confirmModal.jsp"/>
        <jsp:include page="../alertModal.jsp"/>
    </jsp:attribute>

    <jsp:attribute name="js_inline">

         <script type="text/javascript">
             var action;
             const ACTION_ENABLE = 'ENABLE';
             const ACTION_DISABLE = 'DISABLE';
             var shortCodeId;
             var userId;

             $(document).ready(function () {
                 refreshShortCodeTable();
             });

             function refreshShortCodeTable() {
                 $('#shared-short-codes-table').bootstrapTable('refresh', {
                     method: 'get',
                     url: '<c:url value="/shortcode-manager/shared/get-all/json-data"/>'
                 });
             }

             function codeOperateFormatter(value, row, index) {

                 if (row.status == "DISABLED") {
                     return value;
                 } else if (row.status == "ENABLED") {
                     return [
                         '<a class="link-dotted view" href="#" data-toggle="modal" data-target="#sharedShortCodeDetailModal" title="View details, assigned users of ' + row.code + ' code">',
                         value,
                         '</a>'
                     ].join('');
                 }
             }

             window.codeOperateEvents = {
                 'click .view': function (e, value, row, index) {
                     shortCodeId = row.id;
                     $('#spanShortCode').html(row.code);
                     refreshShortCodeUserTable();
                 }
             };

             function actionOperateFormatter(value, row, index) {
                 var buttons = '';
                 var status = row.status;

                 if (status == 'ENABLED') {
                     buttons = buttons + '<button class="btn btn-xs btn-default disable" title="Disable">';
                     buttons = buttons + '<i class="glyphicon glyphicon-ban-circle"></i>';
                     buttons = buttons + '</button>';
                     buttons = buttons + '&nbsp&nbsp';
                     buttons = buttons + '<button class="btn btn-xs btn-default share" title="Share">';
                     buttons = buttons + '<i class="glyphicon glyphicon-share"></i>';
                     buttons = buttons + '</button>';
                 } else if (status == 'DISABLED') {
                     buttons = buttons + '<button class="btn btn-xs btn-default enable" title="Enable">';
                     buttons = buttons + '<i class="glyphicon glyphicon-check"></i>';
                     buttons = buttons + '</button>';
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
                 }, 'click .enable': function (e, value, row, index) {
                     shortCodeId = row.id;
                     $('#confirmTitle').html('Confirm Enable');
                     $('#confirmText').html('Are you sure you want to enable short code?');
                     $('#btnConfirm').html('Enable');
                     action = ACTION_ENABLE;
                     $('#confirmModal').modal('show');
                 }, 'click .share': function (e, value, row, index) {
                     showLoading();
                     shortCodeId = row.id;
                     var code = row.code;

                     var modal = $('#assignSharedShortCodeModal');
                     modal.find('#inputCode').val(code);
                     modal.find('#inputCodep').html(code);

                     modal.find('#inputUser').html('');
                     modal.find('#inputUser').append('<option value=\"\" selected>Select User</option>');

                     $.post('<c:url value="/shortcode-manager/shared/get-unassigned-users/"/>',
                             {
                                 shortCode: code
                             },
                             function (data, status) {
                                 try {
                                     if(checkErrors(data)) {
                                         hideLoading();
                                         return;
                                     }
                                     if (data == '[]') {
                                         $('#alertTitle').html('Assign user error');
                                         $('#alertText').html('Short code has been assigned to all available users');
                                         $('#alertModal').modal('show');
                                         hideLoading();
                                         return;
                                     }
                                     $.each(data, function (idx, obj) {
                                         modal.find('#inputUser').append($("<option></option>").attr("value", obj.id).text(obj.userName));
                                     });
                                     hideLoading();
                                     $('#assignSharedShortCodeModal').modal('show');
                                 } catch (e) {
                                     if(data == 'forbidden') {
                                         location.reload();
                                     }
                                 }
                             });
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

             function refreshShortCodeUserTable() {
                 $('#shared-shortcode-user-table').bootstrapTable('refresh', {
                     method: 'get',
                     url: '<c:url value="/shortcode-manager/view-users/json-data/"/>' + shortCodeId
                 });
             }

             $('#sharedShortCodeUserRemoveWarningModal').on('hidden.bs.modal', function () {
                 $('#sharedShortCodeDetailModal').css('z-index', 10050);
             });

             $('#btnConfirmRemove').click(function () {
                 showLoading();
                 $('#sharedShortCodeDetailModal').css('z-index', 10050);

                 $.post('<c:url value="/shortcode-manager/view-users/remove/"/>',
                         {
                             shortCodeId: shortCodeId,
                             userId: userId
                         },
                         function (data, status) {
                             //alert("Data: " + data + "\nStatus: " + status);
                             setResultMessage(data);
                             $('#sharedShortCodeUserRemoveWarningModal').modal('hide');
                             $('#sharedShortCodeDetailModal').css('z-index', 1050);
                             refreshShortCodeUserTable();
                             hideLoading();
                         });
             });

             function codeUserActionOperateFormatter(value, row, index) {
                 return [
                     '<a class="remove-user btn btn-xs btn-default" href="javascript:void(0)" title="Remove">',
                     '<i class="glyphicon glyphicon-ban-circle"></i> ',
                     '</a>'
                 ].join('');
             }

             window.codeUserActionOperateEvents = {
                 'click .remove-user': function (e, value, row, index) {
                     //alert('You click like icon, row: ' + JSON.stringify(row));
                     //console.log(value, row, index);
                     $('#sharedShortCodeUserRemoveWarningModal').modal('show');
                     $('#sharedShortCodeDetailModal').css('z-index', 990);

                     userId = row.id;
                 }
             };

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

             /** start of add form */
             function preSubmitFormAdd(formData, jqForm, options) {
                 showLoading();
                 return true;
             }

             function postSubmitFormAdd(responseText, statusText, xhr, $form) {
                 setResultMessage(responseText);
                 refreshShortCodeTable();
                 $('#addSharedShortCodeModal').modal('hide');
                 hideLoading();
             }

             var optionsFormAdd = {
                 beforeSubmit: preSubmitFormAdd,
                 success: postSubmitFormAdd
                 //clearForm: true,
                 //resetForm: true
             };

             $('#formAddSharedShortCode').ajaxForm(optionsFormAdd);
             /** end of add form */

             $('#addSharedShortCodeModal').on('show.bs.modal', function (event) {
                 document.getElementById('formAddSharedShortCode').reset();
             });

             /** start of assign form */
             function preSubmitFormAssign(formData, jqForm, options) {
                 showLoading();
                 return true;
             }

             function postSubmitFormAssign(responseText, statusText, xhr, $form) {
                 setResultMessage(responseText);
                 refreshShortCodeTable();
                 $('#assignSharedShortCodeModal').modal('hide');
                 hideLoading();
             }

             var optionsFormAssign = {
                 beforeSubmit: preSubmitFormAssign,
                 success: postSubmitFormAssign
                 //clearForm: true,
                 //resetForm: true
             };

             $('#formAssignSharedShortCode').ajaxForm(optionsFormAssign);
             /** end of assign form */
         </script>

    </jsp:attribute>


</hms:twrapper>

