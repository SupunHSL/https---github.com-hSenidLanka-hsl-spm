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
  ~ @Since 11/23/16 1:52 PM
  --%>

<%@ tag description="Navigation tag" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>

<div class="page-sidebar-wrapper">
    <!-- DOC: Set data-auto-scroll="false" to disable the sidebar from auto scrolling/focusing -->
    <!-- DOC: Change data-auto-speed="200" to adjust the sub menu slide up/down speed -->
    <div class="page-sidebar navbar-collapse collapse">
        <!-- BEGIN SIDEBAR MENU -->
        <ul class="page-sidebar-menu " data-auto-scroll="true" data-slide-speed="200">
            <!-- DOC: To remove the sidebar toggler from the sidebar you just need to completely remove the below "sidebar-toggler-wrapper" LI element -->
            <li class="sidebar-toggler-wrapper">
                <!-- BEGIN SIDEBAR TOGGLER BUTTON -->
                <div class="sidebar-toggler" style="background-image: url('<c:url value="/images/ic_sidebar_inline_toggler.jpg" />')">
                </div>
                <!-- END SIDEBAR TOGGLER BUTTON -->
            </li>
            <li class="start<c:if test="${active_m_item == MENU_ITEM_DASHBOARD}"> active</c:if>">
                <a href="${pageContext.request.contextPath}/home">
                    <i class="fa fa-home"></i>
                    <span class="title">Dashboard</span>
                    <c:if test="${active_m_item == MENU_ITEM_DASHBOARD}">
                        <span class="selected"></span>
                    </c:if>
                </a>
            </li>
            <security:authorize access="hasAnyRole('ROLE_VIEW_CAMPAIGNS', 'ROLE_EDIT_CAMPAIGNS')">
                <li<c:if test="${active_m_item == MENU_ITEM_CAMPAIGN_MANAGER}"> class="active"</c:if>>
                    <a href="${pageContext.request.contextPath}/campaign-manager/">
                        <i class="fa fa-wpforms" aria-hidden="true"></i>
                        <span class="title">Campaigns</span>
                        <c:if test="${active_m_item == MENU_ITEM_CAMPAIGN_MANAGER}">
                            <span class="selected"></span>
                        </c:if>
                    </a>
                </li>
            </security:authorize>
            <security:authorize access="hasAnyRole('ROLE_VIEW_USSD_PROMOS', 'ROLE_EDIT_USSD_PROMOS')">
                <li class="last<c:if test="${active_m_item == MENU_ITEM_USSD_PROMO}"> active</c:if>">
                    <a href="${pageContext.request.contextPath}/ussd-promos/">
                        <i class="fa fa-bars" aria-hidden="true"></i>
                        <span class="title">USSD Promos</span>
                        <c:if test="${active_m_item == MENU_ITEM_USSD_PROMO}">
                            <span class="selected"></span>
                        </c:if>
                    </a>
                </li>
            </security:authorize>
            <security:authorize access="hasAnyRole('ROLE_VIEW_SHORT_CODES', 'ROLE_EDIT_SHORT_CODES')">
                <li<c:if test="${active_m_item == MENU_ITEM_SHORT_CODE_MANAGER}"> class="active open"</c:if>>
                    <a href="javascript:;">
                        <i class="fa fa-ellipsis-h" aria-hidden="true"></i>
                        <span class="title">Short Codes</span>
                        <span class="arrow "></span>
                        <c:if test="${active_m_item == MENU_ITEM_SHORT_CODE_MANAGER}">
                            <span class="selected"></span>
                        </c:if>
                    </a>
                    <ul class="sub-menu">
                        <li>
                            <a href="${pageContext.request.contextPath}/shortcode-manager/private">
                                Private Short Codes</a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/shortcode-manager/shared">
                                Shared Short Codes</a>
                        </li>
                    </ul>
                </li>
            </security:authorize>
            <security:authorize access="hasAnyRole('ROLE_VIEW_USERS', 'ROLE_EDIT_USERS')">
                <li<c:if test="${active_m_item == MENU_ITEM_USER_MANAGER}"> class="active open"</c:if>>
                    <a href="javascript:;">
                        <i class="fa fa-user"></i>
                        <span class="title">User Management</span>
                        <span class="arrow "></span>
                        <c:if test="${active_m_item == MENU_ITEM_USER_MANAGER}">
                            <span class="selected"></span>
                        </c:if>
                    </a>
                    <ul class="sub-menu">
                        <li>
                            <a href="${pageContext.request.contextPath}/users-manager/users/">
                                User Accounts</a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/users-manager/categories/">
                                User Roles</a>
                        </li>
                    </ul>
                </li>
            </security:authorize>
        </ul>
        <!-- END SIDEBAR MENU -->
    </div>
</div>
<!-- END SIDEBAR -->