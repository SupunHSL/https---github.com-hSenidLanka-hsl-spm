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
  ~ @Since 1/29/17 2:45 PM
  --%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<!DOCTYPE html>

<!--[if IE 8]> <html lang="en" class="ie8 no-js"> <![endif]-->
<!--[if IE 9]> <html lang="en" class="ie9 no-js"> <![endif]-->
<!--[if !IE]><!-->
<html lang="en">
<!--<![endif]-->
<!-- BEGIN HEAD -->
<meta http-equiv="content-type" content="text/html;charset=UTF-8"/>
<head>
    <meta charset="utf-8"/>
    <title>Screen locked</title>
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta content="width=device-width, initial-scale=1.0" name="viewport"/>
    <meta http-equiv="Content-type" content="text/html; charset=utf-8">
    <meta content="" name="description"/>
    <meta content="" name="author"/>

    <link href="http://fonts.googleapis.com/css?family=Open+Sans:400,300,600,700&amp;subset=all" rel="stylesheet"
          type="text/css"/>
    <!-- BEGIN PAGE LEVEL STYLES -->
    <link href="<c:url value="/css/page/lock.css" />" rel="stylesheet" type="text/css"/>
    <!-- END PAGE LEVEL STYLES -->
    <!-- BEGIN THEME STYLES -->
    <link href="<c:url value="/css/font-awesome.min.css" />" rel="stylesheet" type="text/css"/>
    <link href="<c:url value="/css/bootstrap.min.css" />" rel="stylesheet" type="text/css"/>
    <link href="<c:url value="/css/components.css" />" rel="stylesheet" type="text/css"/>
    <link href="<c:url value="/css/layout.css" />" rel="stylesheet" type="text/css"/>
    <link href="<c:url value="/css/default.css" />" rel="stylesheet" type="text/css" id="style_color"/>
    <!-- END THEME STYLES -->
    <link rel="icon" type="image/png" href="<c:url value="/images/favicon.png" />">
</head>
<body>
<div class="page-lock">
    <div class="page-logo">
        <a class="product-title">
            <h3 style="font-size: 21px"><span class="product-title-section">SMS</span> Promotion Manager</h3>
        </a>
    </div>
    <div class="page-body">
        <div class="page-lock-info">
            <h1>${currentUser.name}</h1>
			<span class="email">
                ${currentUser.email} </span>
			<span class="locked">
			Locked </span>

            <form class="form-inline" action="<c:url value='/j_spring_security_check' />" method='POST'>
                <input type="hidden" name="username" value="${currentUser.name}" />
                <div class="input-group input-medium">
                    <input type="password"name="password" class="form-control" maxlength="100" placeholder="Password">
					<span class="input-group-btn">
					<button type="submit" class="btn blue icn-only"><i class="fa fa-arrow-circle-o-right"></i>
                    </button>
					</span>
                </div>
                <div class="relogin">
                    <a href="<c:url value="/"/>">
                        Not ${currentUser.name} ? </a>
                </div>
            </form>
        </div>
    </div>
    <div class="page-footer-custom">
        Copyright © <fmt:formatDate value="${date}" pattern="yyyy" /> <a href="http://www.hsenidmobile.com/">hSenid Mobile Solutions</a> All rights reserved.
    </div>
</div>


</body>

</html>
