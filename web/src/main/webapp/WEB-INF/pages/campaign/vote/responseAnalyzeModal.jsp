<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 6/17/16
  Time: 3:59 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<div id="analyzeInvalidVotesModal" class="modal fade" role="dialog">
    <div class="modal-dialog">

        <div class="modal-content">
            <div class="modal-header">
                <button type="button" class="close" data-dismiss="modal">&times;</button>
                <h4 id="analyzeTitle" class="modal-title">Analyze</h4>
            </div>

            <div class="modal-body">
                <div id="analyzeResponseProgressBar" class="progress">
                    <div class="progress-bar progress-bar-striped active" role="progressbar"
                         aria-valuenow="100" aria-valuemin="0" aria-valuemax="100" style="width:100%">
                    </div>
                </div>
                <div class="row key-value-pairs">
                    <div class="col-md-6">
            <span class="text-info">
              Response
            </span>
                    </div>
                    <div class="col-md-6">
            <span id="analyzeModalResponse" class="text-muted">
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
            <span id="analyzeModalMsisdn" class="text-muted">
            </span>
                    </div>
                </div>

                <div id="sectionVoteSuggestions">
                    <h4 id="spanMatches" class="text-info">Matches found</h4>
                    <table class="table">
                        <tbody id="voteSuggestions">
                        </tbody>
                    </table>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" id="btnMarkVote1" class="btn btn-default btn-hms-theme">
                    Assign Vote
                </button>
                <button type="button" class="btn btn-default btn-hms-theme" data-dismiss="modal">
                    <fmt:message key="spm.modal.button.close.value"/>
                </button>
            </div>

        </div>
    </div>
</div>
