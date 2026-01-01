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
  ~ @Since 11/23/16 1:33 PM
  --%>

<%@ tag description="Header tag" pageEncoding="UTF-8" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ tag import="org.springframework.security.core.context.SecurityContextHolder" %>
<%@ tag import="org.springframework.security.core.userdetails.UserDetails" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="username" scope="session"
       value="<%=((UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getUsername()%>"/>

<div class="page-header navbar navbar-fixed-top">
    <div class="page-header-inner">
        <!-- BEGIN LOGO -->
        <div class="page-logo">
            <a class="product-title" href="<c:url value="/home"/>">
                <h3><span class="product-title-section">SMS</span> Promotion Manager</h3>
            </a>

            <div class="menu-toggler sidebar-toggler hide">
            </div>
        </div>
        <!-- END LOGO -->
        <!-- BEGIN RESPONSIVE MENU TOGGLER -->
        <a href="javascript:;" class="menu-toggler responsive-toggler" data-toggle="collapse"
           data-target=".navbar-collapse"
           style="background-image: url('<c:url value="/images/ic_sidebar_inline_toggler.jpg"/>')">
        </a>
        <!-- END RESPONSIVE MENU TOGGLER -->

        <!-- BEGIN TOP NAVIGATION MENU -->
        <div class="top-menu">
            <ul class="nav navbar-nav pull-right">
                <c:if test="${show_notifications == true}">
                    <!-- BEGIN NOTIFICATION DROPDOWN -->
                    <li class="dropdown dropdown-extended dropdown-notification" id="header_notification_bar">
                        <a href="#" class="dropdown-toggle" data-toggle="dropdown" data-hover="dropdown"
                           data-close-others="true">
                            <i class="fa fa-bell"></i>
                            <span id="notification-count" class="badge badge-default notification-count">0</span>
                        </a>
                        <ul class="dropdown-menu">
                            <li>
                                <p>You have <span class="notification-count">0</span> new notifications</p>
                            </li>
                            <li>
                                <ul id="notification-dropdown" class="dropdown-menu-list scroller"
                                    style="height: 250px;">

                                </ul>
                            </li>
                        </ul>
                    </li>
                    <!-- END NOTIFICATION DROPDOWN -->
                </c:if>
                <!-- BEGIN USER LOGIN DROPDOWN -->
                <li class="dropdown dropdown-user">
                    <a href="#" class="dropdown-toggle" data-toggle="dropdown" data-hover="dropdown"
                       data-close-others="true">
                        <span class="fa fa-user"></span>
                        <span class="username username-hide-on-mobile">${username}</span>
                        <i class="fa fa-angle-down"></i>
                    </a>
                    <ul class="dropdown-menu">
                        <li>
                            <a href="<c:url value="/profile"/>">
                                <span class="fa fa-user"></span> Profile </a>
                        </li>
                        <li>
                            <a href="<c:url value="/profile#tab_change_pw"/>">
                                <span class="fa fa-key"></span> Change Password </a>
                        </li>
                        <li class="divider">
                        </li>
                        <%--<li>
                            <a href="extra_lock.html">
                                <span class="fa fa-lock"></span> Lock Screen </a>
                        </li>--%>
                        <li>
                            <a href="<c:url value="/j_spring_security_logout"/>">
                                <span class="fa fa-sign-out"></span> Log Out </a>
                        </li>
                    </ul>
                </li>
                <!-- END USER LOGIN DROPDOWN -->
            </ul>
        </div>
        <!-- END TOP NAVIGATION MENU -->
    </div>
</div>