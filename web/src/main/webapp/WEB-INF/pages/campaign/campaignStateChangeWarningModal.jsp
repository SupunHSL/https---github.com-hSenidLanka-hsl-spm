<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>


<div id="stateChangeWarningModal" class="modal fade confirm-modal" role="dialog">
    <div class="modal-dialog">

        <div class="modal-content">
            <div class="modal-header">
                <button type="button" class="close" data-dismiss="modal">&times;</button>
                <h4 class="modal-title">Confirm campaign State Change</h4>
            </div>
            <div class="modal-body">
                <input type="text" hidden="true" id="campaign_name">
                <span>This action will </span><span id="campaign-state"></span><span> the campaign '</span><span
                    id="campaign-display"></span><span>'. </span>
                <span><fmt:message key="spm.modal.confirm.message"/></span>
            </div>
            <div class="modal-footer">
                <div class="btn-group">
                    <a class="btn btn-default btn-main" href="#">
                        <fmt:message key="spm.modal.button.confirm.value"/>
                    </a>
                    <button type="button" class="btn btn-default" data-dismiss="modal">
                        <fmt:message key="spm.modal.button.cancel.value"/>
                    </button>
                </div>
            </div>
        </div>
    </div>
</div>

