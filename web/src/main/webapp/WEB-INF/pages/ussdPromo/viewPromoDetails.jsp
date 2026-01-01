<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 6/9/16
  Time: 4:00 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="C" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<hms:twrapper>
    <jsp:attribute name="set_manu_active_item">
        <c:set var="active_m_item" scope="request" value="${MENU_ITEM_USSD_PROMO}"/>
    </jsp:attribute>

   <jsp:attribute name="css_file_includes">
        <link href="<c:url value="/css/bootstrap-table.css" />" rel="stylesheet">
       <link href="<c:url value="/css/daterangepicker.css" />" rel="stylesheet">
    </jsp:attribute>

    <jsp:attribute name="js_file_includes">
        <script src="<c:url value="/js/jquery-ui.min.js" />"></script>
        <script src="<c:url value="/js/moment.min.js" />"></script>
        <script src="<c:url value="/js/daterangepicker.js" />"></script>
        <script src="<c:url value="/js/bootstrap-table.js" />"></script>
        <script src="<c:url value="/js/lodash.min.js"/>"></script>
        <script src="<c:url value="/js/Chart.js"/>"></script>

    </jsp:attribute>

    <jsp:attribute name="page_heading">
        <h3 class="page-title">
                ${ussdPromo.name} <fmt:message key="promo.details.page.title.part"/>
            <small>View details</small>
        </h3>

    </jsp:attribute>
    <jsp:attribute name="page_body">

        <br>

    <div class="row">
        <div class="portfolio-block">
            <div class="col-md-6">
                <div class="portfolio-text">
                    <div class="portfolio-text-info">
                        <h4 style="vertical-align: middle">${ussdPromo.name}
                            <a href="<c:url value="/ussd-promos/edit/${ussdPromo.id}"/>"><i class="fa fa-edit"></i> </a>
                        </h4>
                    </div>
                </div>
            </div>
            <div class="col-md-5 portfolio-stat">
                <div class="portfolio-info">Service code
                    <span>${ussdPromo.ussdServiceCode}</span>
                </div>
            </div>
        </div>
    </div>

        <div class="row">

            <div class="col-md-7">
                <div class="row">

                    <div class="col-md-12">
                        <div class="camp-detail">
                            <a href="#"><fmt:message key="promo.details.section.promo.createddate.label"/></a>

                            <p><fmt:formatDate type="both" dateStyle="medium" timeStyle="medium"
                                               value="${ussdPromo.createdDate}"/></p>
                            <i class="camp-detail-icon fa fa-calendar"></i>
                        </div>
                    </div>

                    <div class="col-md-12">
                        <div class="camp-detail">
                            <a href="#">Status</a>

                            <p>${ussdPromo.status}</p>
                            <i class="camp-detail-icon fa fa-check"></i>
                        </div>
                    </div>

                </div>
            </div>

            <div class="col-md-5">
                <h4><fmt:message key="promo.details.section.campaigns.title"/></h4>

                <div class="row">
                    <div class="col-md-9">
                        <fmt:message key="promo.details.section.campaigns.campaign"/>
                    </div>
                    <div class="col-md-3">
                        <fmt:message key="promo.details.section.campaigns.shortcut"/>
                    </div>
                </div>
                <c:forEach var="entry" items="${ussdPromo.ussdCampaigns}" varStatus="i">
                    <hr/>
                    <div class="row">
                        <div class="col-md-10">
                            <a href="<c:url value="/campaign-manager/details/${entry.value.id}"/>">
                                    ${entry.value.name}
                            </a>
                        </div>
                        <div class="col-md-2">
                                ${entry.key}
                        </div>
                    </div>
                </c:forEach>
            </div>

        </div>

    </jsp:attribute>

    <jsp:attribute name="after_page_body">

    </jsp:attribute>

    <jsp:attribute name="js_inline">

            <script type="text/javascript">

            </script>

    </jsp:attribute>

</hms:twrapper>
