<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<div id="addTypeModal" class="modal fade" tabindex="-1" role="dialog">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <button type="button" class="close" data-dismiss="modal">
                    <span aria-hidden="true">&times;</span><span class="sr-only">Close</span>
                </button>
                <h4 class="modal-title">
                    <fmt:message key="user.type.page.modal.create.title"/>
                </h4>
            </div>
            <div class="modal-body">

                <form:form class="form-horizontal" action="/users-manager/categories/update/category"
                           modelAttribute="currentCategory"
                           method="POST"
                           name="catgoryAddForm" id="catgoryAddForm">
                    <fieldset>

                        <form:hidden path="id" value="0"/>
                        <div class="form-group required">
                            <label class="col-sm-3 control-label">
                                <fmt:message key="user.type.page.modal.label.catgory"/>
                            </label>

                            <div class="col-sm-9">
                                <form:input cssClass="form-control" id="inputCategoryName" path="name" maxlength="100"
                                            required="required"/>
                            </div>
                        </div>

                        <div class="form-group required">
                            <label class="col-sm-3 control-label">
                                <fmt:message key="user.type.page.modal.label.permissions"/>
                            </label>

                            <div class="col-sm-9" style="padding-left: 40px">
                                <form:checkboxes element="div class='checkbox'" path="permissionList"
                                                 items="${permissions}"
                                                 cssClass="addCheckboxes" itemLabel="description" itemValue="id"/>
                            </div>
                        </div>

                        <button type="submit" hidden="true" id="createButton"/>
                    </fieldset>
                </form:form>

            </div>
            <div class="modal-footer">
                <button class="btn btn-default" data-dismiss="modal" data-dismiss="modal">
                    <fmt:message key="spm.modal.button.close.value"/>


                    <button type="button" class="btn btn-default btn-theme" id="btnAdd"
                            onclick="document.getElementById('createButton').click();">
                        <fmt:message key="spm.modal.button.save.value"/>
                        &nbsp;<i class="fa fa-check"></i>
                    </button>
                </button>
            </div>
        </div>
    </div>
</div>