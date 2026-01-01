<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 6/23/16
  Time: 10:11 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<div id="sessionEndWarnModal" class="modal fade stateChangeConfirmModal" role="dialog">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-body">
                <div class="jumbotron" style="padding: 10px;margin: 2px">
                    <h4 class="text-info">You have to login again since your session has been expired. You will be automatically redirected in
                        <span id="spanRedirectSeconds"></span> seconds</h4>
                </div>
            </div>
        </div>
    </div>
</div>
