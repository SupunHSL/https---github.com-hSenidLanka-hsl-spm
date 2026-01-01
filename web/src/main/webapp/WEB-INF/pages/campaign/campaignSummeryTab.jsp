<%--
  ~  (C) Copyright 2015 hSenid Mobile Solutions (Pvt) Limited.
  ~  All Rights Reserved.
  ~ <p/>
  ~ These materials are unpublished, proprietary, confidential source code of
  ~ hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
  ~ of hSenid Mobile Solutions (Pvt) Limited.
  ~ <p/>
  ~ hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
  ~ property rights in these materials.
  ~
  --%>

<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 12/22/15
  Time: 9:45 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="C" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<div id="tabSummery" class="tab-pane fade in active">

    <br>

    <div class="row">
        <div class="portfolio-block">
            <div class="col-md-1 campaign-type-box ${selectedCampaign.campaignType.displayColorClass}">
                ${selectedCampaign.campaignType.displayValue}
            </div>
            <div class="col-md-5">
                <div class="portfolio-text">
                    <div class="portfolio-text-info">
                        <h4 style="vertical-align: middle">${selectedCampaign.name}
                            <c:if test="${selectedCampaign.status != 'STOPPED' && selectedCampaign.status != 'EXPIRED'}">
                                <a href="<c:url value="/campaign-manager/edit/${selectedCampaign.id}/${selectedCampaign.campaignType}"/>"><i
                                        class="fa fa-edit"></i> </a>
                            </c:if>
                        </h4>
                    </div>
                </div>
            </div>
            <div class="col-md-5 portfolio-stat">
                <div class="portfolio-info">Short code
                    <span>${selectedCampaign.shortCode.code}</span>
                </div>
                <div class="portfolio-info">Key word
                    <span>${selectedCampaign.keyword}</span>
                </div>
            </div>
        </div>
    </div>

    <div class="row">
        <div class="col-md-7">

            <div class="row">

                <div class="col-md-12">
                    <div class="camp-detail">
                        <a href="#"><fmt:message key="campaign.page.modal.summery.starttime.label"/></a>

                        <p><fmt:formatDate type="both" dateStyle="medium" timeStyle="medium"
                                           value="${selectedCampaign.startTime}"/></p>
                        <i class="camp-detail-icon fa fa-calendar"></i>
                    </div>
                </div>

                <div class="col-md-12">
                    <div class="camp-detail">
                        <a href="#"><fmt:message key="campaign.page.modal.summery.endtime.label"/></a>

                        <p><fmt:formatDate type="both" dateStyle="medium" timeStyle="medium"
                                           value="${selectedCampaign.endTime}"/></p>
                        <i class="camp-detail-icon fa fa-calendar"></i>
                    </div>
                </div>

                <div class="col-md-12">
                    <div class="camp-detail">
                        <a href="#">Maintain Blacklist</a>

                        <p><c:choose>
                            <c:when test="${selectedCampaign.validateForBlocked eq true}">
                                ENABLED
                            </c:when>
                            <c:otherwise>
                                DISABLED
                            </c:otherwise>
                        </c:choose></p>
                        <i class="camp-detail-icon fa fa-ban"></i>
                    </div>
                </div>

                <div class="col-md-12">
                    <div class="camp-detail">
                        <a href="#">Block Invalid MSISDNs</a>

                        <p><c:choose>
                            <c:when test="${selectedCampaign.blockInvalidMSINDNs eq true}">
                                ENABLED
                            </c:when>
                            <c:otherwise>
                                DISABLED
                            </c:otherwise>
                        </c:choose></p>
                        <i class="camp-detail-icon fa fa-ban"></i>
                    </div>
                </div>

                <security:authorize access="hasRole('ROLE_EDIT_USSD_PROMOS')">
                    <c:if test="${selectedCampaign.campaignType == 'VOTE'}">
                        <div class="col-md-12">
                            <div class="camp-detail">
                                <a href="#"><fmt:message key="campaign.page.modal.summery.ussd.supported.label"/></a>

                                <p><c:choose>
                                    <c:when test="${selectedCampaign.ussdSupported eq true}">
                                        Yes
                                    </c:when>
                                    <c:otherwise>
                                        No
                                    </c:otherwise>
                                </c:choose></p>
                                <i class="camp-detail-icon fa fa-bars"></i>
                            </div>
                        </div>
                    </c:if>
                </security:authorize>

            </div>
        </div>

        <div class="col-md-5">

            <div class="col-md-12">
                <div class="camp-detail">
                    <a href="#"><fmt:message key="campaign.page.modal.summery.successresponse.label"/></a>
                    <hr style="border-top: 1px solid #54d833;margin: 8px 0"/>
                    <p>
                        <c:choose>
                        <c:when test="${selectedCampaign.successResponse == null || selectedCampaign.successResponse == ''}">

                    <p class="text-warning">Success reply message is currently disabled. Please edit campaign
                        and set
                        success message if required.</p>
                    </c:when>
                    <c:otherwise>
                        ${selectedCampaign.successResponse}
                    </c:otherwise>
                    </c:choose>
                    </p>
                    <i class="camp-detail-icon fa fa-envelope-o"></i>
                </div>
            </div>

            <div class="col-md-12">
                <div class="camp-detail">
                    <a href="#"><fmt:message key="campaign.page.modal.summery.failresponse.label"/></a>
                    <hr style="border-top: 1px solid #d83333;margin: 8px 0"/>
                    <p>
                        <c:choose>
                        <c:when test="${selectedCampaign.failResponse == null || selectedCampaign.failResponse == ''}">

                    <p class="text-warning">Fail reply message is currently disabled. Please edit campaign
                        and set
                        fail message if required.</p>
                    </c:when>
                    <c:otherwise>
                        ${selectedCampaign.failResponse}
                    </c:otherwise>
                    </c:choose>
                    </p>
                    <i class="camp-detail-icon fa fa-envelope-o"></i>
                </div>
            </div>

        </div>
    </div>

    <c:if test="${selectedCampaign.campaignType == 'VOTE'}">
        <div class="portlet">
            <div class="portlet-title">
                <div class="caption">
                    <i class="fa fa-cubes" aria-hidden="true"></i>
                    Vote Options
                </div>
            </div>
            <div class="portlet-body">

                <c:set var="color_css" value="${fn:split('yellow,red-sunglo,green,purple,blue,grey-cascade', ',')}"
                       scope="application"/>

                <c:set var="itr" scope="page" value="0"/>
                <c:forEach var="voteOption" items="${voteOptions}" varStatus="loop">


                    <div class="col-md-6">
                        <div class="portlet box ${color_css[itr]}">
                            <div class="portlet-title">
                                <div class="caption">
                                    <i class="fa fa-cube"></i>${voteOption.displayValue}
                                </div>
                            </div>
                            <div class="portlet-body">
                                <div class="scroller" style="overflow: hidden; width: auto; height: 150px;">
                                    <p>Option <span class="pull-right">${voteOption.voteOption}</span></p>

                                    <p>Display Name <span class="pull-right">${voteOption.displayValue}</span></p>

                                    <p>Status <span class="pull-right">${voteOption.status}</span></p>
                                    <dl>
                                        <dt>Description</dt>
                                        <dd class="pull-right">${voteOption.description}</dd>
                                    </dl>
                                </div>

                            </div>
                        </div>
                    </div>

                    <c:set var="itr" scope="page" value="${itr + 1}"/>
                    <c:if test="${itr == fn:length(color_css)}">
                        <c:set var="itr" scope="page" value="0"/>
                    </c:if>
                </c:forEach>
            </div>
        </div>
    </c:if>

    <%-- TODO display quiz settings --%>
</div>
