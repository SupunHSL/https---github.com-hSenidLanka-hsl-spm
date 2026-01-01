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
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%-- create user modal --%>

<div id="assignSharedShortCodeModal" class="modal fade" role="dialog">
    <div class="modal-dialog">

        <div class="modal-content">
            <div class="modal-header">
                <button type="button" class="close" data-dismiss="modal">&times;</button>
                <h4 class="modal-title"><fmt:message key="shared.shortcode.page.modal.assign.title"/>&nbsp;
                    <span id="inputCodep"></span>
                </h4>
            </div>
            <div class="modal-body">

                <form id="formAssignSharedShortCode" class="form-horizontal" role="form"
                      action="<c:url value="/shortcode-manager/share"/>" method="post">

                    <input type="hidden" id="inputCode" name="inputCode"/>

                    <div class="form-group">
                        <label for="inputUser" class="col-md-3 control-label"><fmt:message
                                key="shared.shortcode.page.modal.assign.user.label"/></label>

                        <div class="col-md-9">
                            <select class="form-control small" id="inputUser" name="inputUser" required>
                            </select>
                        </div>
                    </div>

                    <button type="submit" hidden="true" id="assignButton"></button>

                </form>

            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-default btn-theme"
                        onclick="document.getElementById('assignButton').click();">
                    <fmt:message key="shared.shortcode.page.modal.asign.button.assign.value"/>
                    &nbsp;<i class="fa fa-check"></i>
                </button>
                <button type="button" class="btn btn-default btn-hms-theme" data-dismiss="modal">
                    <fmt:message key="spm.modal.button.close.value"/>
                </button>
            </div>
        </div>
    </div>
</div>
