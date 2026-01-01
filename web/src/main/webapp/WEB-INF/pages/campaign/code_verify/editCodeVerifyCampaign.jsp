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
  ~ @Since 11/21/16 1:41 PM
  --%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>

<hms:twrapper>
    <jsp:attribute name="set_manu_active_item">
        <c:set var="active_m_item" scope="request" value="${MENU_ITEM_CAMPAIGN_MANAGER}"/>
    </jsp:attribute>

    <jsp:attribute name="css_file_includes">
        <link href="<c:url value="/css/bootstrap-table.css" />" rel="stylesheet">
        <link href="<c:url value="/css/daterangepicker.css" />" rel="stylesheet">
    </jsp:attribute>

    <jsp:attribute name="js_file_includes">
        <script src="<c:url value="/js/jquery-ui.min.js" />"></script>
        <script src="<c:url value="/js/moment.min.js" />"></script>
        <script src="<c:url value="/js/daterangepicker.js" />"></script>
    </jsp:attribute>

    <jsp:attribute name="page_heading">
        <div>
            <h4>Edit <fmt:message key="campaign.codeverify.page.title"/></h4>
        </div>
        <hr>
    </jsp:attribute>
    <jsp:attribute name="page_body">

        <div class="panel-body">

        <%-- Campaign management messages --%>
        <c:if test="${msg != null}">
            <div class="alert alert-${css} alert-dismissible" role="alert">
                <button type="button" class="close" data-dismiss="alert">
                    <span aria-hidden="true">&times;</span>
                    <span class="sr-only">Close</span>
                </button>
                <strong> ${msg} </strong>
            </div>
        </c:if>

            <form:form class="form-horizontal" action="/campaign-manager/code-verify-campaign/user/save"
                       modelAttribute="currentCampaign" method="POST"
                       name="catgoryEditForm" id="campaignEditForm">

                <form:hidden path="id" value="${currentCampaign.id}"/>
                <form:hidden path="status" value="${currentCampaign.status}"/>

                <div class="form-group required">
                    <label for="inputCampName" class="col-md-3 control-label">
                        <fmt:message key="campaign.codeverify.create.page.form.name.label"/>
                    </label>

                    <div class="col-md-9">
                        <form:input type="text" cssClass="form-control" id="inputCampName" path="name"
                                    required="true"/>
                    </div>
                </div>

                <form:hidden path="user" value="${user.id}"/>

                <c:choose>
                    <c:when test="${currentUser.userCategory.name == 'ADMIN'}">
                        <div class="form-group required">
                            <label for="usernameP" class="col-md-3 control-label">
                                <fmt:message key="campaign.feedback.create.page.form.user.label"/>
                            </label>

                            <div class="col-md-4">
                                <p id="usernameP" class="form-control-static">${user.name}</p>
                            </div>
                        </div>
                    </c:when>
                </c:choose>

                <form:hidden path="campaignType" value="${campaignType}"/>

                <div class="form-group required">
                    <label for="inputShortCode" class="col-md-3 control-label">
                        <fmt:message key="campaign.codeverify.create.page.form.shortcode.label"/>
                    </label>

                    <div class="col-md-4" aria-disabled="true">
                        <form:select cssClass="form-control" id="inputShortCode" path="shortCode" itemValue="code"
                                     required="true">
                            <form:option value="">
                                <fmt:message key="campaign.page.dropdown.select.shortcode.value"/>
                            </form:option>
                            <c:if test="${not empty privateCodes}">
                                <optgroup label="Private Short-codes">
                                    <form:options items="${privateCodes}"/>
                                </optgroup>
                            </c:if>
                            <c:if test="${not empty sharedCodes}">
                                <optgroup label="Shared Short-codes">
                                    <form:options items="${sharedCodes}"/>
                                </optgroup>
                            </c:if>
                        </form:select>
                    </div>
                </div>

                <div class="form-group">
                    <label for="key-word" class="col-md-3 control-label">
                        <fmt:message key="campaign.codeverify.create.page.form.keyword.label"/>
                    </label>

                    <div class="col-md-9">
                        <form:input type="text" class="form-control input-sm" id="key-word" path="keyword"
                                    pattern="[a-zA-Z0-9]+" title="Spaces are not allowed"/>
                        <p id="key-word-warn" class="text-danger"></p>
                    </div>
                </div>

                <div class="form-group required">
                    <label for="date-range" class="col-md-3 control-label">
                        <fmt:message key="campaign.codeverify.create.page.form.period.label"/> </label>

                    <div class="col-md-9">
                        <div class="input-group">
                            <input type="text" class="form-control" id="date-range" name="daterange" required="true"
                                   readonly="true"
                                   value="${daterange}"/>
                    <span class="input-group-addon">
                      <i class="fa fa-calendar-o"></i>
                    </span>
                        </div>
                        <p id="date-range-warn" class="text-danger">Please select campaign running period</p>
                    </div>
                </div>

                <div class="form-group">
                    <label class="col-md-3 control-label">
                        <fmt:message key="campaign.codeverify.create.page.form.verificationsetting.label"/>
                        <a href="#" class="info-a" title="Verification settings help" data-toggle="popover"
                           data-trigger="focus"
                           data-placement="left"
                           data-content="When selected can be used in building the success response.
                            E.g.: when expire-date is selected, use '{expire-date}' to insert the product's expire-date in the success response.">
                            <i class="fa fa-info" aria-hidden="true"></i>
                        </a>
                    </label>

                    <div class="col-md-9">
                        <div class="form-control-static">
                            <c:if test="${currentCampaign.validateStatus}">
                                <li>status</li>
                            </c:if>
                            <c:if test="${currentCampaign.validateExpireDate}">
                                <li>expire date</li>
                            </c:if>
                            <c:if test="${!currentCampaign.validateStatus && !currentCampaign.validateExpireDate}">
                                <li>none</li>
                            </c:if>
                            <form:hidden path="validateStatus"/>
                            <form:hidden path="validateExpireDate"/>
                        </div>
                    </div>
                </div>

                <div class="form-group">
                    <label class="col-md-3 control-label">
                        Maintain Blacklist
                        <a href="#" class="info-a" title="Blacklist help" data-toggle="popover" data-trigger="focus"
                           data-placement="left"
                           data-content="Allows to maintain blacklisted MSISDN list. Rejects messages from users in this list">
                            <i class="fa fa-info" aria-hidden="true"></i>
                        </a>
                    </label>

                    <div class="col-md-9">
                        <div class="input-group">
                            <div class="checkbox">
                                <label><form:checkbox path="validateForBlocked"/></label>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="form-group">
                    <label class="col-md-3 control-label">
                        Block Invalid MSISDNs
                        <a href="#" class="info-a" title="Block Invalid MSISDNs help" data-toggle="popover"
                           data-trigger="focus"
                           data-placement="left"
                           data-content="Blocks messags from sender ids not in ITU standards. validates for maximum legnth of 15 charactors, minimum length of 8 charactors and numerical last 8 charactors">
                            <i class="fa fa-info" aria-hidden="true"></i>
                        </a>
                    </label>

                    <div class="col-md-9">
                        <div class="input-group">
                            <div class="checkbox">
                                <label><form:checkbox path="blockInvalidMSINDNs"/></label>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="form-group">
                    <label for="reg-validation" class="col-md-3 control-label">
                        Regex Validation
                        <a href="#" class="info-a" title="Regex Validation help" data-toggle="popover"
                           data-trigger="focus"
                           data-placement="left"
                           data-content="Validates product code againsts entered regular expression and responses with a custom message">
                            <i class="fa fa-info" aria-hidden="true"></i>
                        </a>
                    </label>

                    <div class="col-md-9">
                        <div class="input-group">
                            <c:choose>
                                <c:when test="${currentCampaign.regexPattern != null && currentCampaign.regexPattern != ''}">
                                    <p class="form-control-static">Enabled</p>
                                </c:when>
                                <c:otherwise>
                                    <p class="form-control-static">Disabled</p>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                </div>

                <div class="form-group required" id="secRegPattern" style="display: none;">
                    <label for="fail-response" class="col-md-3 control-label">Regex Pattern</label>

                    <div class="col-md-9">
                        <form:input type="text" class="form-control input-sm" id="regex-pattern" required="true"
                                    path="regexPattern" maxlength="140" disabled="true"/>

                    </div>
                </div>

                <div class="form-group required">
                    <label for="success-response" class="col-md-3 control-label">
                        <fmt:message key="campaign.codeverify.create.page.form.successresponse.label"/>
                    </label>

                    <div class="col-md-9">
                        <form:textarea class="form-control input-sm" id="success-response"
                                       cssStyle="max-width: 100%; min-width: 100%"
                                       required="true" path="successResponse" maxlength="140"/>
                    </div>
                </div>

                <div class="form-group" id="secInvalidPatternResponse" style="display: none">
                    <label for="fail-response" class="col-md-3 control-label">Invalid Pattern Response</label>

                    <div class="col-md-9">
                        <form:textarea type="text" class="form-control input-sm" id="invalid-pattern-response"
                                       cssStyle="max-width: 100%; min-width: 100%" path="invalidPatternResponse"
                                       maxlength="140" disabled="true"/>
                    </div>
                </div>

                <div class="form-group required">
                    <label for="fail-response" class="col-md-3 control-label">
                        <fmt:message key="campaign.codeverify.create.page.form.failresponse.label"/>
                    </label>

                    <div class="col-md-9">
                        <form:textarea class="form-control input-sm" required="true"
                                       cssStyle="max-width: 100%; min-width: 100%" id="fail-response"
                                       path="failResponse" maxlength="140"/>
                    </div>
                </div>


                <div class="form-group">
                    <div class="col-sm-offset-3 col-md-9">
                        <button type="submit" class="btn btn-default btn-hms-theme btn-theme"><fmt:message
                                key="spm.modal.button.save.value"/>
                        </button>
                    </div>
                </div>
            </form:form>


    </jsp:attribute>

    <jsp:attribute name="js_inline">

              <script type="text/javascript">

                  $(document).ready(function () {
                      /* Enable tooltips*/
                      $(function () {
                          $('[data-toggle="popover"]').popover();
                      });

                      $('.calender').click(function () {
                          $('input[name="daterange"]').click();
                      });
                      $('#date-range-warn').html('');
                  });

                  var selectedShortCode = $("#inputShortCode").val();
                  var enteredKeyword = $("#key-word").val();
                  $("#inputShortCode").change(function () {
                      selectedShortCode = $(this).val();
                      checkShortCodeKeyWord();
                  });

                  $("#key-word").change(function () {
                      enteredKeyword = $(this).val();
                      checkShortCodeKeyWord();
                  });

                  function checkShortCodeKeyWord() {
                      $.get('<c:url value="/campaign-manager/check-shortcode-keyword"/>?shortCode=' + selectedShortCode + '&keyword=' + enteredKeyword + '&campId=${currentCampaign.id}', function (data, status) {
                          if (data == 'AVAILABLE') {
                              $('#key-word-warn').html('');
                              $("#inputShortCode")[0].setCustomValidity('');
                              $("#key-word")[0].setCustomValidity('');
                          } else {
                              $('#key-word-warn').html('Short code key word combination is not available');
                              $("#inputShortCode")[0].setCustomValidity('Short code key word combination is not available');
                              $("#key-word")[0].setCustomValidity('Short code key word combination is not available');
                          }
                      });
                  }

                  $('form').submit(function (e) {
                      if ($('#date-range').val() == '') {
                          $('#date-range-warn').html('Please select campaign running period');
                          e.preventDefault();
                          return false;
                      }
                      return true;
                  });

                  $(document).ready(function () {
                      <c:if test="${operation == 'Edit' && (currentCampaign.regexPattern != null && currentCampaign.regexPattern != '')}">
                      $('#secRegPattern').show();
                      $('#secInvalidPatternResponse').show();
                      $('#regex-pattern').removeAttr('disabled');
                      $('#invalid-pattern-response').removeAttr('disabled');
                      </c:if>
                      <c:if test="${operation == 'Create'}">
                      $('#secRegPattern').hide();
                      $('#secInvalidPatternResponse').hide();

                      $('#reg-validation').change(function () {
                          if ($(this).is(":checked")) {
                              $('#secRegPattern').slideDown(400);
                              $('#secInvalidPatternResponse').slideDown(400);
                              $('#regex-pattern').removeAttr('disabled');
                              $('#invalid-pattern-response').removeAttr('disabled');
                          } else {
                              $('#secRegPattern').slideUp(400);
                              $('#secInvalidPatternResponse').slideUp(400);
                              $('#regex-pattern').attr('disabled', 'disabled');
                              $('#invalid-pattern-response').attr('disabled', 'disabled');
                          }
                      });
                      </c:if>
                  });

                  $(function () {
                      var date = new Date();

                      $('input[name="daterange"]').daterangepicker({
                          //minDate: date,
                          autoUpdateInput: false,
                          "showDropdowns": true,
                          "linkedCalendars": false,
                          "timePicker": true,
                          locale: {
                              cancelLabel: 'Clear'
                          }
                      });

                      $('input[name="daterange"]').on('apply.daterangepicker', function (ev, picker) {
                          $('input[name="daterange"]').val(picker.startDate.format('MM/DD/YYYY h:mm A') + ' - '
                          + picker.endDate.format('MM/DD/YYYY h:mm A'));
                          $('#date-range-warn').html('');
                      });

                      $('input[name="daterange"]').on('cancel.daterangepicker', function (ev, picker) {
                          $('input[name="daterange"]').val('');
                          $('#date-range-warn').html('Please select campaign running period');
                      });

                  });

              </script>

       </jsp:attribute>

</hms:twrapper>