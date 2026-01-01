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
    <link href="<c:url value="/css/page/login.css" />" rel="stylesheet">
    <style>
        .form-control::-webkit-input-placeholder {
            color: #aaa;
        }

        .form-control:-moz-placeholder {
            color: #aaa;
        }

        .form-control::-moz-placeholder {
            color: #aaa;
        }

        .form-control:-ms-input-placeholder {
            color: #aaa;
        }

        input:-webkit-autofill {
            -webkit-box-shadow: 0 0 0 1000px rgb(189, 189, 189) inset !important;
            background-color: #ffffff !important;

        }

        .login-background {
            min-height: 355px;
        }

        #main {
            background-image: url('<c:url value="/images/cc-home-image-3.jpg"/>');
            background-attachment: fixed;
            background-repeat: no-repeat;
            background-size: cover;
        }

        .login-box {
            padding-top: 6%;
        }
        /*@media (min-width: 992px) {
            .login-box {
                position: absolute;
                top: 50%;
                transform: translateY(-50%);
            }
        }*/
    </style>
</head>

<body style="background-color: #ffffff">

<div id="wrap" style="height: 100%">

    <div id="main" style="min-height: 100%;">

        <%--<div class="row" style="height: 100%;">

            <div class="col-md-12" style="height: 100%;">--%>

                <div class="headdd">
                    <h1 class="login-header" style="top:0">SMS <span>Promotion Manager</span></h1>
                </div>

<div class="container">

                <div class="row login-background">

                    <div class="col-md-offset-8 col-md-4 login-box">

                        <div style="padding: 10px; background: rgba(177, 177, 177, 0.5) none repeat scroll 0% 0%">


                        <form class="form-horizontal" role="form" name='loginForm'
                              action="<c:url value='/j_spring_security_check' />" method='POST'>

                            <h3 class="login-title">Login to your account</h3>

                            <c:if test="${not empty SPRING_SECURITY_LAST_EXCEPTION}">
                                <div class="alert alert-danger fade in">
                                    <fmt:message key="login.page.error.message"/> <c:out
                                        value="${SPRING_SECURITY_LAST_EXCEPTION.message.toLowerCase()}"/>.
                                </div>
                            </c:if>

                            <div class="form-group">

                                <div class="col-sm-12">
                                    <div class="hvr-underline-from-center inner-addon left-addon">
                                        <i class="glyphicon glyphicon-user"></i>
                                        <input type="text" class=" form-control square-border login-textbox" id="email"
                                               name="username" maxlength="100">
                                    </div>
                                </div>
                            </div>
                            <div class="form-group">

                                <div class="col-sm-12">
                                    <div class="hvr-underline-from-center inner-addon left-addon">
                                        <i class="glyphicon glyphicon-lock"></i>
                                        <input type="password" class="form-control square-border login-textbox" id="pwd"
                                               name="password" maxlength="100">
                                    </div>
                                </div>
                            </div>
                            <div class="form-group">
                                <div class="col-sm-12">
                                    <button type="submit" class="hidden">Sign In</button>
                                    <button class="svg-wrapper btn btn-default square-border login-button">
                                        <svg height="100%" width="100%" xmlns="http://www.w3.org/2000/svg">
                                            <rect class="shape" height="100%" width="100%"></rect>
                                            <text fill="#aaa" font-size="14" y="16" x="37%">Sign In</text>
                                        </svg>
                                    </button>
                                </div>
                            </div>
                        </form>

                        </div>
                    </div>


                </div>

            </div>

            <%--</div>
        </div>--%>
    </div>

    <!-- footer of the page -->
    <footer class="footer">

        <div class="container">
            <jsp:useBean id="date" class="java.util.Date"/>
            <p><fmt:message key="spm.footer.text.copyrights"/> © <fmt:formatDate value="${date}" pattern="yyyy"/> <a
                    href="http://www.hsenidmobile.com/"><fmt:message key="spm.footer.text.company.name"/></a>
                <fmt:message
                        key="spm.footer.text.description"/></p>
        </div>

    </footer>

</div>

<!-- jQuery -->
<script src="<c:url value="/js/jquery/jquery.min.js/jquery.min.js" />"></script>

<!-- Bootstrap Core JavaScript -->
<script src="<c:url value="/js/bootstrap.min.js" />"></script>

</body>

</html>