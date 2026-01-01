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
  ~ @Since 11/23/16 1:27 PM
  --%>

<%@ tag description="Wrapper tag to use in pages after login" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags/section" %>
<%@ attribute name="set_manu_active_item" fragment="true"
              description="if default active menu if requred 'active_m_item' vatiable should be set inside this fragment" %>
<%@ attribute name="page_heading" fragment="true" required="true" description="heading and page bar expected here" %>
<%@ attribute name="page_body" fragment="true" required="true" description="main content of the page" %>
<%@ attribute name="after_page_body" fragment="true" description="content such as modals" %>
<%@ attribute name="css_file_includes" fragment="true" description="page specific css files" %>
<%@ attribute name="css_inline" fragment="true" description="page specific inline css" %>
<%@ attribute name="js_file_includes" fragment="true" description="page specific js files" %>
<%@ attribute name="js_inline" fragment="true" description="page specific inline css" %>

<c:set var="MENU_ITEM_DASHBOARD" scope="application" value="0"/>
<c:set var="MENU_ITEM_USER_MANAGER" scope="application" value="1"/>
<c:set var="MENU_ITEM_SHORT_CODE_MANAGER" scope="application" value="2"/>
<c:set var="MENU_ITEM_CAMPAIGN_MANAGER" scope="application" value="3"/>
<c:set var="MENU_ITEM_USSD_PROMO" scope="application" value="4"/>

<!DOCTYPE html>
<html lang="en" class="no-js">
<meta http-equiv="content-type" content="text/html;charset=UTF-8"/>
<head>
    <meta charset="utf-8"/>
    <title>SMS Promotion Manager</title>
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta content="width=device-width, initial-scale=1" name="viewport"/>

    <script data-pace-options='{ "ajax": false }' src="<c:url value="/js/pace.min.js"/>"></script>
    <style>
        .pace {
            -webkit-pointer-events: none;
            pointer-events: none;

            -webkit-user-select: none;
            -moz-user-select: none;
            user-select: none;
        }

        .pace-inactive {
            display: none;
        }

        .pace .pace-progress {
            background: #950016;
            position: fixed;
            z-index: 2000;
            top: 54px;
            right: 100%;
            width: 100%;
            height: 2px;
        }
    </style>

    <!-- BEGIN GLOBAL MANDATORY STYLES -->
    <link href="http://fonts.googleapis.com/css?family=Open+Sans:400,300,600,700&amp;subset=all" rel="stylesheet"
          type="text/css"/>
    <link href="<c:url value="/css/font-awesome.min.css" />" rel="stylesheet" type="text/css"/>
    <link href="<c:url value="/css/bootstrap.min.css" />" rel="stylesheet" type="text/css"/>
    <link href="<c:url value="/css/components.css" />" rel="stylesheet" type="text/css"/>
    <link href="<c:url value="/css/layout.css" />" rel="stylesheet" type="text/css"/>
    <link href="<c:url value="/css/toastr.min.css" />" rel="stylesheet" type="text/css"/>

    <jsp:invoke fragment="css_file_includes"/>

    <link href="<c:url value="/css/default.css" />" rel="stylesheet" type="text/css" id="style_color"/>
    <link href="<c:url value="/css/custom.css" />" rel="stylesheet" type="text/css"/>

    <jsp:invoke fragment="css_inline"/>
    <!-- END GLOBAL MANDATORY STYLES -->

    <jsp:invoke fragment="set_manu_active_item"/>
    <link rel="icon" type="image/png" href="<c:url value="/images/favicon.png" />">
</head>
<body class="page-header-fixed page-quick-sidebar-over-content">
<div id="loading-element" class="overlay" style="display:none;">
    <div class="loader"></div>
</div>
<t:theader/>
<div class="clearfix">
</div>
<!-- BEGIN CONTAINER -->
<div class="page-container">

    <t:tmenu/>
    <!-- BEGIN CONTENT -->
    <div class="page-content-wrapper">
        <div class="page-content">
            <jsp:invoke fragment="page_heading"/>
            <jsp:invoke fragment="page_body"/>
            <div class="clearfix">
            </div>
        </div>
    </div>
    <!-- END CONTENT -->
</div>
<!-- END CONTAINER -->

<t:footer/>

<jsp:invoke fragment="after_page_body"/>

<script src="<c:url value="/js/jquery/jquery.min.js"/>" type="text/javascript"></script>
<script src="<c:url value="/js/bootstrap.min.js"/>" type="text/javascript"></script>
<script src="<c:url value="/js/bootstrap-hover-dropdown.min.js"/>" type="text/javascript"></script>
<script src="<c:url value="/js/jquery.slimscroll.min.js"/>" type="text/javascript"></script>
<script src="<c:url value="/js/web-ui.js"/>" type="text/javascript"></script>
<script src="<c:url value="/js/layout.js"/>" type="text/javascript"></script>
<script src="<c:url value="/js/toastr.min.js" />" type="text/javascript"></script>
<script src="<c:url value="/js/main.js" />" type="text/javascript"></script>
<script>
    jQuery(document).ready(function () {
        SPM_WEB.init();
        Layout.init();
    });
</script>

<jsp:invoke fragment="js_file_includes"/>

<jsp:invoke fragment="js_inline"/>

</body>

</html>