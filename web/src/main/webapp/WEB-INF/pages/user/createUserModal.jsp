<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<%-- create user modal --%>

<div id="createUserModal" class="modal fade editUserModel" role="dialog">
    <div class="modal-dialog">

        <div class="modal-content">
            <div class="modal-header">
                <button type="button" class="close" data-dismiss="modal">&times;</button>
                <h4 class="modal-title"><fmt:message key="user.page.modal.create.title"/></h4>
            </div>
            <div class="modal-body">

                <form id="formCreateUser" class="form-horizontal" role="form" action="<c:url value="/users-manager/users/create/user"/>"
                      method="post">

                    <div class="form-group required">
                        <label for="inputName" class="col-md-3 control-label">
                            <fmt:message key="user.page.modal.create.edit.name.label"/>
                        </label>

                        <div class="col-sm-9">
                            <input type="text" class="form-control input-sm" id="inputName" name="user_name"
                                   required="true" maxlength="100">
                        </div>
                    </div>

                    <div class="form-group required">
                        <label for="inputEmail" class="col-md-3 control-label">
                            <fmt:message key="user.page.modal.create.edit.email.label"/>
                        </label>

                        <div class="col-sm-9">
                            <input type="email" class="form-control input-sm" id="inputEmail" name="email"
                                   required="true" maxlength="100">
                        </div>
                    </div>

                    <div class="form-group required">
                        <label for="inputPassword" class="col-md-3 control-label">
                            <fmt:message key="user.page.modal.create.edit.password.label"/>
                        </label>

                        <div class="col-md-9">
                            <input type="password" class="form-control" id="inputPassword" name="password"
                                   required="true" maxlength="30">
                        </div>
                    </div>

                    <div class="form-group required">
                        <label for="inputConfirmPassword" class="col-md-3 control-label">
                            <fmt:message key="user.page.modal.create.edit.passwordconfirm.label"/>
                        </label>

                        <div class="col-md-9">
                            <input type="password" class="form-control" id="inputConfirmPassword"
                                   name="confirm_password" required="true" maxlength="30">
                        </div>
                    </div>

                    <div class="form-group required">
                        <label for="selectUserCategory" class="col-md-3 control-label">
                            <fmt:message key="user.page.modal.create.edit.category.label"/>
                        </label>

                        <div class="col-md-9">
                            <select class="form-control small" id="selectUserCategory" name="user_category"
                                    required="true">
                                <option selected disabled value="">Select user type</option>
                                <c:forEach items="${userCategories}" var="category" varStatus="status">
                                    <option value="${category.id}">${category.name}</option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>

                    <button type="submit" hidden="true" id="saveButton"></button>
                </form>

            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-default" data-dismiss="modal">
                    <fmt:message key="spm.modal.button.close.value"/>
                </button>

                <button type="button" class="btn btn-default btn-theme"
                        onclick="document.getElementById('saveButton').click();">
                    <fmt:message key="spm.modal.button.save.value"/>
                    &nbsp;<i class="fa fa-check"></i>
                </button>
            </div>
        </div>
    </div>
</div>
<%--end of create user modal--%>