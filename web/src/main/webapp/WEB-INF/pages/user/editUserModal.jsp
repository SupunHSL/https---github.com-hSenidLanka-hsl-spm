<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<%-- edit user modal --%>

<div id="editUserModal" class="modal fade editUserModal" role="dialog" >
    <div class="modal-dialog">

        <div class="modal-content">
            <div class="modal-header">
                <button type="button" class="close" data-dismiss="modal">&times;</button>
                <h4 class="modal-title"><fmt:message key="user.page.modal.edit.title"/></h4>
            </div>
            <div class="modal-body">

                <form id="formEditUser" class="form-horizontal" role="form" autocomplete="off" action="<c:url value="/users-manager/users/update/user"/>"
                      method="post">

                    <input type="hidden" id="editUserId" name="user_id"/>

                    <div class="form-group required">
                        <label for="editUserName" class="col-md-3 control-label">
                            <fmt:message key="user.page.modal.create.edit.name.label"/>
                        </label>

                        <div class="col-md-9">
                            <input type="text" class="form-control input-sm" id="editUserName" name="user_name"
                                   required="true" maxlength="100" >
                        </div>
                    </div>

                    <div class="form-group required">
                        <label for="editEmail" class="col-md-3 control-label">
                            <fmt:message key="user.page.modal.create.edit.email.label"/>
                        </label>

                        <div class="col-md-9">
                            <input type="email" class="form-control input-sm" id="editEmail" name="e_mail"
                                   required="true" maxlength="100" >
                        </div>
                    </div>

                    <div class="form-group required" id="editUserCategoryGroup">
                        <label for="editUserCategory" class="col-md-3 control-label">
                            <fmt:message key="user.page.modal.create.edit.category.label"/>
                        </label>

                        <div class="col-md-9">
                            <select class="form-control small" id="editUserCategory" name="user_category" required="true">
                                <c:forEach items="${userCategories}" var="category" varStatus="status">
                                    <option value="${category.id}">${category.name}</option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>
                    <div class="row">
                        <div class="col-lg-offset-3 col-md-9">
                            <p class="text-muted">Changing user info will cause to expire active user session.</p>
                        </div>
                    </div>

                    <button type="submit" hidden="true" id="updateButton"/>
                </form>

            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-default btn-hms-theme" data-dismiss="modal">
                    <fmt:message key="spm.modal.button.close.value"/>
                </button>

                <button type="button" class="btn btn-default btn-theme"
                        onclick="document.getElementById('updateButton').click();">
                    <fmt:message key="spm.modal.button.update.value"/>
                    &nbsp;<i class="fa fa-check"></i>
                </button>
            </div>
        </div>
    </div>
</div>
<%--end of create user modal--%>