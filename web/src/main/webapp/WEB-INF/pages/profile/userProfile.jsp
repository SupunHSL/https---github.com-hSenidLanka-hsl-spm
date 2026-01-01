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
  ~ @Since 11/23/16 4:46 PM
  --%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<t:twrapper>

  <jsp:attribute name="css_file_includes">
    <link href="<c:url value="/css/page/profile.css" />" rel="stylesheet" type="text/css"/>
  </jsp:attribute>

    <jsp:attribute name="js_file_includes">
        <script src="<c:url value="/js/jquery.form.js" />"></script>
    </jsp:attribute>

    <jsp:attribute name="page_heading">
             <div class="page-title">
             Profile
             <small>User profile & Change password</small>
             </div>
            <div class="page-bar">
                <ul class="page-breadcrumb">
                    <li>
                        <i class="fa fa-user"></i>
                        <a href="<c:url value="/home"/>">Home</a>
                        <i class="fa fa-angle-right"></i>
                    </li>
                    <li>
                        <a href="<c:url value="/profile"/>">Profile</a>
                    </li>
                </ul>
                <div class="page-toolbar">
                </div>
            </div>
    </jsp:attribute>
    <jsp:attribute name="page_body">

        <div class="tabbable tabbable-custom tabbable-full-width">
            <ul class="nav nav-tabs">
                <li class="active">
                    <a href="#tab_1_1" data-toggle="tab">
                        Profile </a>
                </li>
                <li>
                    <a href="#tab_change_pw" data-toggle="tab">
                        Change Password </a>
                </li>
            </ul>
            <div class="tab-content">

                <div class="tab-pane active" id="tab_1_1">
                    <div class="row">
                        <div class="col-md-3">
                            <ul class="list-unstyled profile-nav">
                                <li>
                                    <img src="<c:url value="/images/profile-image.png"/>"
                                         class="img-responsive" alt="">
                                </li>
                            </ul>
                        </div>
                        <div class="col-md-9">
                            <div class="row">
                                <div class="col-md-8 profile-info">
                                    <h1>${currentUser.name}</h1>
                                    <br>

                                    <div class="row">
                                        <div class="col-md-1"><i class="fa fa-envelope"></i></div>
                                        <div class="col-md-5">Email</div>
                                        <div class="col-md-6">${currentUser.email}</div>
                                    </div>
                                    <br>

                                    <div class="row">
                                        <div class="col-md-1"><i class="fa fa-users"></i></div>
                                        <div class="col-md-5">Role</div>
                                        <div class="col-md-6">${currentUser.userCategory.name}</div>
                                    </div>
                                </div>
                                <!--end col-md-8-->
                                <%--<div class="col-md-4">
                                    <div class="portlet sale-summary">
                                        <div class="portlet-title">
                                            <div class="caption">
                                                You have
                                            </div>
                                        </div>
                                        <div class="portlet-body">
                                            <ul class="list-unstyled">
                                                <li>
                                                    <span class="sale-info">Private Short Codes</span>
                                                    <span class="sale-num">23</span>
                                                </li>
                                                <li><span class="sale-info">Assigned Short Codes</span>
                                                    <span class="sale-num">87</span>
                                                </li>
                                                <li>
                                                    <span class="sale-info">Campaigns</span>
                                                    <span class="sale-num">87</span>
                                                </li>
                                            </ul>
                                        </div>
                                    </div>
                                </div>--%>
                                <!--end col-md-4-->
                            </div>
                            <!--end row-->
                        </div>
                    </div>
                </div>

                <div class="tab-pane" id="tab_change_pw">
                    <form id="formChangePassword" class="form-horizontal" role="form"
                          action="<c:url value="/change/password"/>">
                        <div class="form-body col-md-offset-1 col-md-7">

                            <div class="row">
                                <div class="col-md-offset-4 col-md-5">
                                    <h3>Change Password</h3>
                                </div>
                            </div>

                            <br/>

                            <div class="form-group">
                                <label class="col-md-4 control-label">Old Password</label>

                                <div class="col-md-8">
                                    <div class="input-group">
                                        <input name="oldPassword" class="form-control" placeholder="Enter Old Password"
                                               type="password" required="true" maxlength="30" autocomplete="off">
                                        <span class="input-group-addon"><i class="fa fa-lock"
                                                                           aria-hidden="true"></i></span>
                                    </div>
                                </div>
                            </div>
                            <div class="form-group">
                                <label class="col-md-4 control-label">New Password</label>

                                <div class="col-md-8">
                                    <div class="input-group">
                                        <input name="newPassword" class="form-control" placeholder="Enter New Password"
                                               type="password" required="true" maxlength="30" autocomplete="off">
                                        <span class="input-group-addon"><i class="fa fa-lock"
                                                                           aria-hidden="true"></i></span>
                                    </div>
                                    <span class="help-block">Should contain at least 5 characters</span>
                                </div>
                            </div>
                            <div class="form-group">
                                <label class="col-md-4 control-label">Password Re-type</label>

                                <div class="col-md-8">
                                    <div class="input-group">
                                        <input name="confirmPassword" class="form-control" placeholder="Enter Password Re-type"
                                               type="password" required="true" maxlength="30" autocomplete="off">
                                        <span class="input-group-addon"><i class="fa fa-lock"
                                                                           aria-hidden="true"></i></span>
                                    </div>
                                    <span class="help-block">Should match previous entered password</span>
                                </div>
                            </div>
                            <div class="row">
                                <div class="col-md-offset-4 col-md-8">
                                    <button type="submit" class="btn btn-default btn-hms-theme btn-theme"><fmt:message key="spm.profile.button.change"/>
                                    </button>
                                    <button type="reset" class="btn default"><fmt:message key="spm.modal.button.reset.value"/></button>
                                </div>
                            </div>
                        </div>
                    </form>
                </div>

            </div>

        </div>

    </jsp:attribute>

    <jsp:attribute name="js_inline">

    <script>
        showTab();

        window.addEventListener("hashchange", hashChange);

        function hashChange() {
            showTab();
        }

        function showTab() {
            var url = document.location.toString();
            if (url.match('#')) {
                $('a[href="#' + url.split('#')[1] + '"]').tab('show');
            }
        }

        var options = {
            beforeSubmit: preSubmit,
            success: postSubmit
        };

        $('#formChangePassword').ajaxForm(options);

        function preSubmit(formData, jqForm, options) {
            showLoading();
            return true;
        }

        function postSubmit(responseText, statusText, xhr, $form) {
            document.getElementById('formChangePassword').reset();
            var resultType = setResultMessage(responseText);
            if (resultType == 'SUCCESS') {

            }
            hideLoading();
        }
    </script>

    </jsp:attribute>

</t:twrapper>


