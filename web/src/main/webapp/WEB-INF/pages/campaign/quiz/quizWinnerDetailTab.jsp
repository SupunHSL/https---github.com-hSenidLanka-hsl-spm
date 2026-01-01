<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 7/20/16
  Time: 2:17 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="C" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<div id="tabWinnerDetail" class="tab-pane fade">

    <div class="well">
        <div class="row">
            <div class="col-lg-offset-2 col-md-4 text-info summary-key">
                Total Responses
            </div>
            <div class="col-md-4 text-muted summary-value">
                ${totalResponses}
            </div>
        </div>
        <div class="row">
            <div class="col-lg-offset-2 col-md-4 text-info summary-key">
                Correct Responses
            </div>
            <div class="col-md-4 text-muted summary-value">
                ${totalCorrectResponses}
            </div>
        </div>
        <div class="row">
            <div class="col-lg-offset-2 col-md-4 text-info summary-key">
                Winner selection method
            </div>
            <div class="col-md-4 text-muted summary-value">
                <c:choose>
                    <c:when test="${selectedCampaign.winnerSelectionMethod == 'POSITION_BASED'}">
                        ${selectedCampaign.winnerPosition}
                        <c:set var="last_decimal_point" value="${selectedCampaign.winnerPosition % 10}"/>
                        <sup>
                            <c:choose>
                                <c:when test="${last_decimal_point == 1 && last_decimal_point != 11}" >
                                    st
                                </c:when>
                                <c:when test="${last_decimal_point == 2 && last_decimal_point != 12}">
                                    nd
                                </c:when>
                                <c:otherwise>
                                    th
                                </c:otherwise>
                            </c:choose>
                        </sup>
                        Sender
                    </c:when>

                </c:choose>
                ${selectedCampaign.winnerSelectionMethod.displayName}
            </div>
        </div>
        <div class="row">
            <div class="col-lg-offset-2 col-md-4 text-info summary-key">
                <button id="btnSelectWinner" class="btn btn-hms-theme">Generate Winner</button>
            </div>
        </div>
    </div>

    <div id="sectionWinnerSelectionError" class="well"  style="display: none">
        <p id="winnerSelectionError" class="text-info"></p>
    </div>

    <div id="sectionWinnerDetail" class="well" style="display: none">
        <div class="row">
            <div class="col-lg-offset-2 col-md-4 text-info summary-key">
                msisdn
            </div>
            <div id="winnerDetailMsisdn" class="col-md-4 text-danger summary-value">

            </div>
        </div>

        <div class="row">
            <div class="col-lg-offset-2 col-md-4 text-info summary-key">
                Received Message
            </div>
            <div id="winnerDetailMessage" class="col-md-4 text-muted summary-value">

            </div>
        </div>

        <div class="row">
            <div class="col-lg-offset-2 col-md-4 text-info summary-key">
                Received Time
            </div>
            <div  id="winnerDetailTime" class="col-md-4 text-muted summary-value">

            </div>
        </div>
    </div>
</div>
