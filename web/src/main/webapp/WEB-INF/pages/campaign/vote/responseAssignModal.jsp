<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 6/20/16
  Time: 11:33 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<div id="assignInvalidVotesModal" class="modal fade" role="dialog">
  <div class="modal-dialog">

    <div class="modal-content">
      <div class="modal-header">
        <button type="button" class="close" data-dismiss="modal">&times;</button>
        <h4 class="modal-title">Assign Vote</h4>
      </div>

      <div class="modal-body">
        <div class="row key-value-pairs">
          <div class="col-md-6">
            <span class="text-info">
              Response
            </span>
          </div>
          <div class="col-md-6">
            <span id="assignModalResponse" class="text-muted">
            </span>
          </div>
        </div>
        <div class="row key-value-pairs">
          <div class="col-md-6">
            <span class="text-info">
              msisdn
            </span>
          </div>
          <div class="col-md-6">
            <span id="assignModalMsisdn" class="text-muted">
            </span>
          </div>
        </div>
          <h5 class="text-info">Select Option</h5>
          <select id="selAssignVote" class="form-control">
              <option value="select" disabled selected="selected">Select Vote</option>
              <c:forEach var="voteOption" items="${voteOptions}" varStatus="i">
                  <option value="${voteOption.id}">${voteOption.voteOption}</option>
              </c:forEach>
          </select>
      </div>
      <div class="modal-footer">
        <button type="button" id="btnMarkVote2" class="btn btn-default btn-hms-theme">
          Assign Vote
        </button>
        <button type="button" class="btn btn-default btn-hms-theme" data-dismiss="modal">
          <fmt:message key="spm.modal.button.close.value"/>
        </button>
      </div>

    </div>
  </div>
</div>