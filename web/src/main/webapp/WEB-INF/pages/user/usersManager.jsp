<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>


<hms:twrapper>
    <jsp:attribute name="set_manu_active_item">
        <c:set var="active_m_item" scope="request" value="${MENU_ITEM_USER_MANAGER}"/>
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
                    Users
                    <small>Create, edit and manage system users</small>
                </h3>
            </div>
            <div class="col-md-3 page-top-right">
                <security:authorize access="hasRole('ROLE_EDIT_USERS')">
                    <a class="btn btn-default btn-theme pull-right" data-toggle='modal' data-target="#createUserModal"
                            <c:choose>
                                <c:when test="${currentUser == null}">
                                    disabled="disabled"
                                </c:when>
                                <c:otherwise>
                                    data-toggle='modal' data-target="#createUserModal"
                                </c:otherwise>
                            </c:choose>>
                        <fmt:message key="user.page.button.create.value"/>
                        &nbsp;<i class="fa fa-plus"></i>
                    </a>
                </security:authorize>
            </div>
        </div>
    </jsp:attribute>
    <jsp:attribute name="page_body">

        <div id="table-row" class="row">
            <div id="table-col" class="col-md-12">
                <table id="user-table"
                       data-toggle="table"
                       data-striped="true"
                       data-pagination="true"
                       data-side-pagination="server"
                       data-search="true"
                       data-show-refresh="true"
                       data-show-columns="false">
                    <thead>
                    <tr>
                        <th data-field="name" data-sortable="true" style="max-width: 20%"><fmt:message
                                key="user.page.table.users.column.name.title"/></th>
                        <th data-field="email" data-sortable="true"><fmt:message
                                key="user.page.table.users.column.email.title"/></th>
                        <th data-field="getUserCategoryName"><fmt:message
                                key="user.page.table.users.column.role.title"/></th>
                        <th data-field="status" data-formatter="statusOperateFormatter"><fmt:message
                                key="user.page.table.users.column.status.title"/></th>
                        <security:authorize access="hasRole('ROLE_EDIT_USERS')">
                            <th data-field="action" data-formatter="actionOperateFormatter"
                                data-events="actionOperateEvents">
                                <fmt:message key="user.page.table.users.column.action.title"/>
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
        <jsp:include page="createUserModal.jsp"/>
        <jsp:include page="editUserModal.jsp"/>
        <jsp:include page="changeUserPasswordModal.jsp"/>
        <jsp:include page="sessionEndWarningModal.jsp"/>
        <jsp:include page="../confirmModal.jsp"/>
    </jsp:attribute>

    <jsp:attribute name="js_inline">
        <script type="text/javascript">
            var userId;

            var action;
            const ACTION_ACTIVATE = 'ACTIVATE';
            const ACTION_DEACTIVATE = 'DEACTIVATE';

            var CURRENT_USER_IS_NULL = false;
            var IS_CURRENT_USER_EDITING = false;

            var currentUserName = null;
            var currentUserId = null;
            if (!CURRENT_USER_IS_NULL) {
                currentUserName = '${currentUser.name}';
                currentUserId = ${currentUser.id};
            }

            $(document).ready(function () {
                refreshUserTable();
            });

            function refreshUserTable() {
                $('#user-table').bootstrapTable('refresh', {
                    method: 'get',
                    url: '<c:url value="/users-manager/users/get-all/json-data"/>'
                });
            }

            function statusOperateFormatter(value, row, index) {

                if (row.status == "ACTIVE") {
                    return [
                        '<span class="label label-active">',
                        value,
                        '</span>'
                    ].join('');
                } else if (row.status == "INACTIVE") {
                    return [
                        '<span class="label label-inactive">',
                        value,
                        '</span>'
                    ].join('');
                }
            }

            function actionOperateFormatter(value, row, index) {

                if (CURRENT_USER_IS_NULL) {
                    return '';
                }

                var buttons = '';
                var status = row.status;
                var username = row.name;

                if (status == "ACTIVE" && currentUserName != username) {
                    buttons = buttons + '<button class="btn btn-xs btn-default deactivate" title="Deactivate">';
                    buttons = buttons + '<i class="glyphicon glyphicon-ban-circle"></i>';
                    buttons = buttons + '</button>';
                    buttons = buttons + '&nbsp&nbsp';
                } else if (status == "INACTIVE") {
                    buttons = buttons + '<button class="btn btn-xs btn-default activate" title="Activate">';
                    buttons = buttons + '<i class="glyphicon glyphicon-check"></i>';
                    buttons = buttons + '</button>';
                    buttons = buttons + '&nbsp&nbsp';
                }

                buttons = buttons + '<button class="btn btn-xs btn-default edit" title="Edit">';
                buttons = buttons + '<i class="glyphicon glyphicon-edit"></i>';
                buttons = buttons + '</button>';
                buttons = buttons + '&nbsp&nbsp';

                buttons = buttons + '<button class="btn btn-xs btn-default change-pw" title="Change Password">';
                buttons = buttons + '<i class="glyphicon glyphicon-lock"></i>';
                buttons = buttons + '</button>';

                return buttons;
            }

            window.actionOperateEvents = {
                'click .deactivate': function (e, value, row, index) {
                    userId = row.id;
                    $('#confirmTitle').html('Confirm Deactivate');
                    $('#confirmText').html('Are you sure you want to deactivate user?');
                    $('#btnConfirm').html('Deactivate');
                    action = ACTION_DEACTIVATE;
                    $('#confirmModal').modal('show');
                },
                'click .activate': function (e, value, row, index) {
                    userId = row.id;
                    $('#confirmTitle').html('Confirm Activate');
                    $('#confirmText').html('Are you sure you want to activate?');
                    $('#btnConfirm').html('Activate');
                    action = ACTION_ACTIVATE;
                    $('#confirmModal').modal('show');
                },
                'click .edit': function (e, value, row, index) {
                    userId = row.id;
                    $('#editUserId').val(row.id);
                    $('#editUserName').val(row.name);
                    $('#editEmail').val(row.email);
                    $('#editUserCategory').val(row.userCategoryId);
                    $('#editUserModal').modal('show');
                },
                'click .change-pw': function (e, value, row, index) {
                    document.getElementById('formChangePassword').reset();
                    $('#changePwUserId').val(row.id);
                    $('#changeUserPasswordModal').modal('show');
                }
            };

            /** start of add form */
            function preSubmitFormAddUser(formData, jqForm, options) {
                showLoading();
                return true;
            }

            function postSubmitFormAddUser(responseText, statusText, xhr, $form) {
                refreshUserTable();
                if(setResultMessage(responseText))
                    $('#createUserModal').modal('hide');
                    hideLoading();
            }

            var optionsFormAddUser = {
                beforeSubmit: preSubmitFormAddUser,
                success: postSubmitFormAddUser,
                clearForm: true,
                resetForm: true
            };

            $('#formCreateUser').ajaxForm(optionsFormAddUser);
            /** end of add form */

            /** start of edit form */
            function preSubmitFormEditUser(formData, jqForm, options) {
                showLoading();
                if (userId == currentUserId) {
                    IS_CURRENT_USER_EDITING = true;
                } else {
                    IS_CURRENT_USER_EDITING = false;
                }
                return true;
            }

            function postSubmitFormEditUser(responseText, statusText, xhr, $form) {
                setResultMessage(responseText);
                refreshUserTable();
                $('#editUserModal').modal('hide');
                if (IS_CURRENT_USER_EDITING) {
                    CURRENT_USER_IS_NULL = true;
                    showLogoutWarning();
                    logoutCurrentUser();
                }
                hideLoading();
            }

            var optionsFormEditUser = {
                beforeSubmit: preSubmitFormEditUser,
                success: postSubmitFormEditUser
                //clearForm: true,
                //resetForm: true
            };

            $('#formEditUser').ajaxForm(optionsFormEditUser);
            /** end of edit form */

            /** start of change password form */
            function preSubmitFormCPwUser(formData, jqForm, options) {
                showLoading();
                return true;
            }

            function postSubmitFormCPwUser(responseText, statusText, xhr, $form) {
                setResultMessage(responseText);
                refreshUserTable();
                $('#changeUserPasswordModal').modal('hide');
                hideLoading();
            }

            var optionsFormCPwUser = {
                beforeSubmit: preSubmitFormCPwUser,
                success: postSubmitFormCPwUser
                //clearForm: true,
                //resetForm: true
            };

            $('#formChangePassword').ajaxForm(optionsFormCPwUser);
            /** end of change password form */

            $('#btnConfirm').click(function () {
                showLoading();
                if (action == ACTION_ACTIVATE) {
                    $.get('<c:url value="/users-manager/users/activate/user/"/>' + userId, function (data, status) {
                        setResultMessage(data);
                        refreshUserTable();
                        $('#modalConfirm').modal('hide');
                        hideLoading();
                    });
                } else if (action == ACTION_DEACTIVATE) {
                    $.get('<c:url value="/users-manager/users/deactivate/user/"/>' + userId, function (data, status) {
                        setResultMessage(data);
                        refreshUserTable();
                        $('#modalConfirm').modal('hide');
                        hideLoading();
                    });
                }
            });

            function showLogoutWarning() {
                setTimeout(function () {
                    $('#sessionEndWarnModal').modal({
                        backdrop: 'static',
                        keyboard: false
                    }).modal('show');
                    countDown();
                }, 1000);
            }

            function countDown() {
                var count = 5;
                setInterval(function () {
                    $('#spanRedirectSeconds').html(count);
                    count--;
                    if (count == 0) {
                        location.reload();
                    }
                }, 1000);
            }

            function logoutCurrentUser() {
                $.get('<c:url value="/f0fa1d3"/>', function (data, status) {

                });
            }
        </script>
    </jsp:attribute>

</hms:twrapper>