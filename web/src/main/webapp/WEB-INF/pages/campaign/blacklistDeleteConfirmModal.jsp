<%--
  ~ (C) Copyright 2016 hSenid Mobile Solutions (Pvt) Limited.
  ~ All Rights Reserved.
  ~ <p/>
  ~ These materials are unpublished, proprietary, confidential source code of
  ~ hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
  ~ of hSenid Mobile Solutions (Pvt) Limited.
  ~ <p/>
  ~ hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
  ~ property rights in these materials.
  ~
  ~ @Author Yasitha Thilakaratne
  ~ @Since 10/19/16 4:21 PM
  --%>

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
<div id="blacklistDeleteConfirmModal" class="modal fade confirm-modal" role="dialog">
    <div class="modal-dialog">

        <div class="modal-content">
            <div class="modal-header">
                <button type="button" class="close" data-dismiss="modal">&times;</button>
                <h4 class="modal-title"><span id="confirmTitle1">Confirm remove blacklist</span></h4>
            </div>
            <div class="modal-body">
                <p id="confirmText1">This action will remove blacklist user</p>
            </div>
            <div class="modal-footer">
                <button type="button" id="btnDeleteBlacklistConfirm" class="btn btn-default btn-main"
                        data-dismiss="modal">
                    <fmt:message key="spm.generic.text.delete"/>
                </button>
                <button type="button" id="btnCancelConfirm" class="btn btn-default"
                        data-dismiss="modal">
                    <fmt:message key="spm.modal.button.close.value"/>
                </button>
            </div>
        </div>
    </div>
</div>
