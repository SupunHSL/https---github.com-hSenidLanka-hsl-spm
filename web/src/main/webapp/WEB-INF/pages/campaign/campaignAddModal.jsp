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

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<c:set var="colors" value="${fn:split('blue,green,red,yellow,red-pink', ',')}" scope="application"/>


<div id="campaignAddModal" class="modal fade" role="dialog">
    <div id="modal-add-camp" class="modal-dialog">

        <div class="modal-content">
            <div class="modal-header">
                <button type="button" class="close" data-dismiss="modal">&times;</button>
                <h4 class="modal-title">Select a Campaign Type to Start</h4>
            </div>
            <div class="modal-body">

                <div class="row">

                    <c:forEach items="${campaignTypes}" var="campaignType" varStatus="loop">

                        <div class="col-md-6">
                            <div class="top-news">
                                <c:choose>
                                    <c:when test="${currentUser.userCategory.name == 'ADMIN'}">
                                        <a style="padding: 50px 10px; font-size: 22px" href="<c:url value="/campaign-manager/admin/create/${campaignType}"/>"
                                           class="btn ${colors[loop.index]}"><span style="text-align: center">${campaignType.getDisplayValue()}
                                        </span>
                                                <%--<i class="fa fa-globe top-news-icon"></i>--%>
                                        </a>
                                    </c:when>
                                    <c:otherwise>
                                        <a style="padding: 50px 10px; font-size: 22px" href="<c:url value="/campaign-manager/user/create/${campaignType}"/>"
                                           class="btn ${colors[loop.index]}"><span style="text-align: center">${campaignType.getDisplayValue()}
                                        </span>
                                        </a>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>


                        <%--<div class="col-md-6">
                            <div class="top-news">

                                <c:choose>
                                    <c:when test="${currentUser.userCategory.name == 'ADMIN'}">
                                        <a href="<c:url value="/campaign-manager/admin/create/${campaignType}"/>"
                                           class="btn ${colors[loop.index]}"><span>${campaignType.getDisplayValue()}
                                        </span>
                                                &lt;%&ndash;<i class="fa fa-globe top-news-icon"></i>&ndash;%&gt;
                                        </a>
                                    </c:when>
                                    <c:otherwise>
                                        <a href="<c:url value="/campaign-manager/user/create/${campaignType}"/>"
                                           class="btn ${colors[loop.index]}"><span>${campaignType.getDisplayValue()}
                                        </span>
                                        </a>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                            <div class="news-blocks"
                                 style="padding: 10px;margin-bottom: 10px;border-top: solid 2px #faf6ea;">

                                <div class="scroller" style="overflow: hidden; width: auto; height: 70px;">
                                    <p>
                                        <fmt:message key="${campaignType.getDescriptionKey()}"/>
                                    </p>
                                </div>
                                <c:choose>
                                    <c:when test="${currentUser.userCategory.name == 'ADMIN'}">

                                        <a href="<c:url value="/campaign-manager/admin/create/${campaignType}"/>"
                                           class="btn ${colors[loop.index]}" style="margin-top: 10px">
                                            Proceed <i class="fa fa-arrow-circle-o-right"></i>
                                        </a>

                                    </c:when>
                                    <c:otherwise>

                                        <a href="<c:url value="/campaign-manager/user/create/${campaignType}"/>"
                                           class="btn ${colors[loop.index]}" style="margin-top: 10px">
                                            Proceed <i class="fa fa-arrow-circle-o-right"></i>
                                        </a>

                                    </c:otherwise>
                                </c:choose>

                            </div>
                        </div>--%>

                    </c:forEach>
                </div>
            </div>
        </div>
    </div>
</div>