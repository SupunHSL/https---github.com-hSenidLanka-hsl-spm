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

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>

<%-- create user modal --%>

<security:authorize access="hasRole('ROLE_EDIT_SHORT_CODES')">
    <div id="addPrivateShortCodeModal" class="modal fade" role="dialog" id="privateShortCodeModal">
        <div class="modal-dialog">

            <div class="modal-content">
                <div class="modal-header">
                    <button type="button" class="close" data-dismiss="modal">&times;</button>
                    <h4 class="modal-title"><fmt:message key="private.shortcode.page.modal.add.title"/></h4>
                </div>
                <div class="modal-body">

                    <form id="formPvtShortCodeAdd" class="form-horizontal" role="form"
                          action="<c:url value="/shortcode-manager/add/short-code/private"/>" method="post">

                        <c:if test="${adminView == true}">

                            <div class="form-group required">
                                <label for="cmbOwner" class="col-md-3 control-label">
                                    <fmt:message key="private.shortcode.page.modal.add.user.label"/>
                                </label>

                                <div class="col-md-9">
                                    <select class="form-control small" id="cmbOwner" name="owner" required="required">
                                        <option disabled selected>Select User</option>
                                        <c:forEach items="${users}" var="user" varStatus="type">
                                            <option value="${user.id}">${user.name}</option>
                                        </c:forEach>
                                    </select>
                                </div>
                            </div>

                        </c:if>

                        <div class="form-group required">
                            <label for="txtCode" class="col-md-3 control-label">
                                <fmt:message key="private.shortcode.page.modal.add.code.label"/>
                            </label>

                            <div class="col-md-9">
                                <input type="text" class="form-control input-sm" id="txtCode" name="code"
                                    <%--pattern="[0-9.]*"--%> pattern="[A-Za-z0-9.\-_]*"
                                       title="Numeric value is required" required="true" maxlength="25">
                            </div>
                        </div>

                        <div class="form-group">
                            <label for="checkBoxStatus" class="col-md-3 control-label"><fmt:message
                                    key="private.shortcode.page.modal.add.enabled.label"/></label>

                            <div class="col-md-9">
                                <div class="checkbox">
                                    <input type="checkbox" value="ENABLED" checked="checked" id="checkBoxStatus"
                                           name="status">
                                </div>
                            </div>
                        </div>

                        <button type="submit" hidden="hidden" id="saveButton"></button>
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
</security:authorize>