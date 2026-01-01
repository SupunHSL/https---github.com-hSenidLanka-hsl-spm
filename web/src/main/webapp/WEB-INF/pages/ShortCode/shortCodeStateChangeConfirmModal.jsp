<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 12/7/15
  Time: 12:31 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>


<div id="shortCodeStateChangeWarningModal" class="modal fade confirm-modal" role="dialog">
    <div class="modal-dialog">

        <div class="modal-content">
            <div class="modal-header">
                <button type="button" class="close" data-dismiss="modal">&times;</button>
                <h4 class="modal-title"><span id="spanStateChangeConfirmModalTitle"></span></h4>
            </div>
            <div class="modal-body">
                <span><fmt:message key="spm.modal.confirm.message.pre"/> </span><span id="spanState"></span> '<span
                    id="spanCode"></span>'<span>. </span>
                <span><fmt:message key="spm.modal.confirm.message"/></span>
            </div>
            <div class="modal-footer">
                <div class="btn-group">
                    <a class="btn btn-default btn-main" id="codeStateChangeLink" href="#">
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
