<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 6/8/16
  Time: 12:57 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>


<div id="promoStateChangeWarningModal" class="modal fade confirm-modal" role="dialog">
  <div class="modal-dialog">

    <div class="modal-content">
      <div class="modal-header">
        <button type="button" class="close" data-dismiss="modal">&times;</button>
        <h4 class="modal-title"><span id="spanPromoStateChangeTitle"></span></h4>
      </div>
      <div class="modal-body">
        <input type="text" hidden="true" id="campaign_name">
        <span id="spanPromoStateChangeText"></span>. <span><fmt:message key="spm.modal.confirm.message"/></span>
      </div>
      <div class="modal-footer">
        <button id="btnPromoChangeState" class="btn btn-default btn-main" data-dismiss="modal">
          <fmt:message key="spm.modal.button.confirm.value"/>
        </button>
        <button type="button" class="btn btn-default" data-dismiss="modal">
          <fmt:message key="spm.modal.button.cancel.value"/>
        </button>
      </div>
    </div>
  </div>
</div>
