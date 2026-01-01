<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 6/28/16
  Time: 2:16 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>


<div id="alertModal" class="modal fade" role="dialog">
  <div class="modal-dialog">

    <div class="modal-content">
      <div class="modal-header">
        <button type="button" class="close" data-dismiss="modal">&times;</button>
        <h4 class="modal-title"><span id="alertTitle"></span></h4>
      </div>
      <div class="modal-body">
        <strong class="text-info" id="alertText"></strong>
      </div>
      <div class="modal-footer">

        <button type="button" class="btn btn-default btn-hms-theme" data-dismiss="modal">
          <fmt:message key="spm.modal.button.close.value"/>
        </button>
      </div>
    </div>
  </div>
</div>
