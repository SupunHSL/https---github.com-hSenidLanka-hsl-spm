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
    <div id="addSharedShortCodeModal" class="modal fade" role="dialog" id="myModal">
        <div class="modal-dialog">

            <div class="modal-content">
                <div class="modal-header">
                    <button type="button" class="close" data-dismiss="modal">&times;</button>
                    <h4 class="modal-title"><fmt:message key="shared.shortcode.page.modal.add.title"/></h4>
                </div>
                <div class="modal-body">

                    <form id="formAddSharedShortCode" class="form-horizontal" role="form"
                          action="<c:url value="/shortcode-manager/add/short-code/shared"/>"
                          method="post">

                        <div class="form-group required">
                            <label for="inputCode" class="col-md-3 control-label">
                                <fmt:message key="shared.shortcode.page.modal.add.code.label"/>
                            </label>

                            <div class="col-md-9">
                                <input type="text" class="form-control input-sm" id="inputCode" name="code"
                                    <%--pattern="[0-9.]*"--%> pattern="[A-Za-z0-9.\-_]*" required="true" maxlength="25">
                            </div>
                        </div>

                        <div class="form-group">
                            <label for="inputStatus" class="col-md-3 control-label">
                                <fmt:message key="shared.shortcode.page.modal.add.enabled.label"/>
                            </label>

                            <div class="col-md-9">
                                <div class="checkbox">
                                    <input type="checkbox" value="ENABLED" checked="checked" id="inputStatus"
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