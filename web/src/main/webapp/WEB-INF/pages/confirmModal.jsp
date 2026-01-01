<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 7/12/16
  Time: 12:40 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<div id="confirmModal" class="modal fade confirm-modal" role="dialog">
    <div class="modal-dialog">

        <div class="modal-content">
            <div class="modal-header">
                <button type="button" class="close" data-dismiss="modal">&times;</button>
                <h4 class="modal-title"><span id="confirmTitle"></span></h4>
            </div>
            <div class="modal-body">
                <p id="confirmText"></p>
            </div>
            <div class="modal-footer">
                <button type="button" id="btnConfirm" class="btn btn-default btn-main"
                        data-dismiss="modal">
                </button>
                <button type="button" id="btnCancelConfirm" class="btn btn-default"
                        data-dismiss="modal">
                    <fmt:message key="spm.modal.button.close.value"/>
                </button>
            </div>
        </div>
    </div>
</div>
