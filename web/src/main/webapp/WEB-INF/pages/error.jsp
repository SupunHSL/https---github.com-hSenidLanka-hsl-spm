<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page session="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="utf-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="description" content="">
    <meta name="author" content="">

    <link rel="icon" type="image/png" href="<c:url value="/images/favicon.png" />">

    <title>Login Page</title>
    <!-- Bootstrap Core CSS -->
    <link href="<c:url value="/css/bootstrap.min.css" />" rel="stylesheet">
    <link href="<c:url value="/css/styles.css" />" rel="stylesheet">
</head>

<body style="background-color: #ffffff">
<div id="wrap">
    <div id="main" class="container-fluid">
        <h1 class="login-header">SMS Promotion Manager</h1>
        <div class="row error-content">
            <div id="top-left" class="col-md-12 text-center">
                <h1><span class="glyphicon glyphicon-alert" aria-hidden="true"></span> ${error}</h1>

                <h1>
                    <small>${errorMessage}<c:if test="${showHomeLink != null}"> <a href="<c:url value="/" />">${showHomeLink}</a></c:if>
                    </small>
                </h1>
            </div>
    </div>
    </div>
    </div>

<footer class="footer">

    <div class="container">
        <jsp:useBean id="date" class="java.util.Date" />
        <p>Copyright © <fmt:formatDate value="${date}" pattern="yyyy" /> <a href="http://www.hsenidmobile.com/">hSenid Mobile Solutions</a> All rights reserved. </p>
    </div>

</footer>
<!-- jQuery -->
<script src="<c:url value="/js/jquery.js" />"></script>

<!-- Bootstrap Core JavaScript -->
<script src="<c:url value="/js/bootstrap.min.js" />"></script>

</body>

</html>