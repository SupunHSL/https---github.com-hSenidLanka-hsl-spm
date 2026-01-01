<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 11/17/15
  Time: 1:32 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>


<div id="sharedShortCodeUserRemoveWarningModal" class="modal fade confirm-modal" style="z-index: 20050" role="dialog">
    <div class="modal-dialog" style="margin: 60px auto;width: 550px">

        <div class="modal-content">
            <div class="modal-header">
                <button type="button" class="close" data-dismiss="modal">&times;</button>
                <h4 class="modal-title"><fmt:message key="shared.shortcode.page.modal.userremove.title"/></h4>
            </div>
            <div class="modal-body">
                <input type="text" hidden="true" id="campaign_name">
                <span><fmt:message key="shared.shortcode.page.modal.userremove.message"/></span>
                <span><fmt:message key="spm.modal.confirm.message"/></span>
            </div>
            <div class="modal-footer">
                <button type="button" id="btnConfirmRemove" class="btn btn-default btn-theme">
                    Confirm
                    &nbsp;<i class="fa fa-check"></i>
                </button>
                <button type="button" id="btnCancelRemoveConfirmation" class="btn btn-modal-danger"
                        data-dismiss="modal">
                    Close
                </button>
            </div>
        </div>
    </div>
</div>

