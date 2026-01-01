<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 6/15/16
  Time: 4:52 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>

<%--
  Created by IntelliJ IDEA.
  User: kusala
  Date: 10/2/15
  Time: 9:58 AM
  To change this template use File | Settings | File Templates.
--%>

<hms:twrapper>
    <jsp:attribute name="set_manu_active_item">
        <c:set var="active_m_item" scope="request" value="${MENU_ITEM_CAMPAIGN_MANAGER}"/>
    </jsp:attribute>

    <jsp:attribute name="css_file_includes">
        <link href="<c:url value="/css/bootstrap-table.css" />" rel="stylesheet">
        <link href="<c:url value="/css/daterangepicker.css" />" rel="stylesheet">
        <%--<link href="<c:url value="/css/bootstrap-datetimepicker.min.css" />" rel="stylesheet">--%>
    </jsp:attribute>

    <jsp:attribute name="js_file_includes">
        <script src="<c:url value="/js/jquery-ui.min.js" />"></script>
        <script src="<c:url value="/js/moment.min.js" />"></script>
        <script src="<c:url value="/js/daterangepicker.js" />"></script>
    </jsp:attribute>

    <jsp:attribute name="page_heading">
        <div>
            <h4><fmt:message key="campaign.quiz.page.create.title"/></h4>
        </div>
        <hr>
    </jsp:attribute>
    <jsp:attribute name="page_body">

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

            <form:form class="form-horizontal" action="/campaign-manager/quiz-campaign/admin/save"
                       modelAttribute="currentCampaign" method="POST"
                       name="catgoryEditForm" id="campaignEditForm">

                <form:hidden path="id" value="${currentCategory.id}"/>

                <div class="form-group required">
                    <label for="inputCampName" class="col-md-3 control-label">
                        <fmt:message key="campaign.feedback.create.page.form.name.label"/>
                    </label>

                    <div class="col-md-9">
                        <form:input type="text" class="form-control input-sm" id="inputCampName" path="name"
                                    required="true" maxlength="100"/>
                    </div>
                </div>

                <div class="form-group required">
                    <label for="inputCampOwner" class="col-md-3 control-label">
                        <fmt:message key="campaign.feedback.create.page.form.user.label"/>
                    </label>

                    <div class="col-md-4">
                        <form:select cssClass="form-control" path="user" id="inputCampOwner"
                                     required="true">
                            <form:option selected="true" disabled="true" value="">
                                <fmt:message key="campaign.page.dropdown.select.user.value"/>
                            </form:option>
                        </form:select>
                    </div>
                </div>

                <div class="form-group required">
                    <label for="inputShortCode" class="col-md-3 control-label">
                        <fmt:message key="campaign.feedback.create.page.form.shortcode.label"/>
                    </label>

                    <div class="col-md-4">
                        <form:select cssClass="form-control" id="inputShortCode" path="shortCode" required="true"
                                     disabled="true">
                            <form:option selected="true" disabled="true" value="">
                                <fmt:message key="campaign.page.dropdown.select.shortcode.value"/>
                            </form:option>
                        </form:select>
                    </div>
                </div>

                <form:hidden path="campaignType" value="${campaignType}"/>


                <div class="form-group">
                    <label for="key-word" class="col-md-3 control-label">
                        <fmt:message key="campaign.feedback.create.page.form.keyword.label"/>
                    </label>

                    <div class="col-md-9">
                        <form:input type="text" class="form-control input-sm" id="key-word" path="keyword"
                                    maxlength="10" pattern="[a-zA-Z0-9]+" title="Spaces are not allowed"/>
                        <p id="key-word-warn" class="text-danger"></p>
                    </div>
                </div>

                <div class="form-group required">
                    <label for="txtDateRange" class="col-md-3 control-label">
                        <fmt:message key="campaign.feedback.create.page.form.period.label"/>
                    </label>

                    <div class="col-md-9">
                        <div class="input-group">
                            <input type="text" id="txtDateRange" class="form-control" name="daterange" value=""
                                   required="true" readonly="true"/>
                            <span class="input-group-addon">
                                <i class="fa fa-calendar-o"></i>
                            </span>
                        </div>
                        <p id="date-range-warn" class="text-danger">Please select campaign running period</p>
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
                                <form:checkbox path="validateForBlocked" element="div class='checkbox'"
                                               itemValue="validateForBlocked"/>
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
                                <form:checkbox path="blockInvalidMSINDNs" element="div class='checkbox'"
                                               itemValue="validateForBlocked"/>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="form-group">
                    <label for="success-response" class="col-md-3 control-label">
                        <fmt:message key="campaign.feedback.create.page.form.successresponse.label"/>
                    </label>

                    <div class="col-md-9">
                        <form:textarea type="text" class="form-control input-sm" id="success-response"
                                       cssStyle="max-width: 100%; min-width: 100%" path="successResponse"
                                       maxlength="140"/>
                    </div>
                </div>

                <div class="form-group">
                    <label for="fail-response" class="col-md-3 control-label">
                        <fmt:message key="campaign.feedback.create.page.form.failresponse.label"/>
                    </label>

                    <div class="col-md-9">
                        <form:textarea type="text" class="form-control input-sm" id="fail-response"
                                       cssStyle="max-width: 100%; min-width: 100%" path="failResponse" maxlength="140"/>

                    </div>
                </div>

                <div class="quiz-setting-box">

                    <div class="form-group">
                        <label for="winnerPosition" class="col-md-3 control-label">
                            Winner selection Strategic
                        </label>

                        <div class="col-md-9">
                            <c:forEach var="selMethod" items="${winnerSelMethod}" varStatus="i">
                                <div class="radio">
                                    <label>
                                        <input type="radio" name="winnerSelectionMethod"
                                               value="${selMethod}" required="required">
                                        <c:choose>
                                            <c:when test="${selMethod == 'POSITION_BASED'}">
                                                <form:input type="text" path="winnerPosition" disabled="true"
                                                            class="form-control"
                                                            cssStyle="width: 60px;  display: inline;  height: 20px;"
                                                            maxlength="5"/>
                                                &nbsp;&nbsp;<sup class="position-tag">th</sup> Sender
                                            </c:when>
                                            <c:otherwise>
                                                ${selMethod.displayName}
                                            </c:otherwise>
                                        </c:choose>
                                    </label>
                                </div>
                            </c:forEach>
                        </div>
                    </div>

                        <%--<input type="hidden" name="ActiveQuestionSetting" value="SELECT_MANUALLY">--%>
                    <div class="form-group">
                        <label class="col-md-3 control-label">
                            Active Question Settings
                        </label>

                        <div class="col-md-9">
                            <c:forEach var="qSetting" items="${activeQuestionSetting}" varStatus="i">
                                <div class="radio">
                                    <label><input type="radio"
                                                  name="ActiveQuestionSetting"
                                                  value="${qSetting}">${qSetting.displayName}
                                    </label>
                                </div>
                            </c:forEach>
                        </div>
                    </div>

                </div>

                <div class="form-group">
                    <div class="col-sm-offset-3 col-md-9">
                        <button type="submit" class="btn btn-default btn-hms-theme btn-theme"><fmt:message
                                key="spm.modal.button.save.value"/>&nbsp<i class="fa fa-check"></i></button>
                    </div>
                </div>

            </form:form>


    </jsp:attribute>

    <jsp:attribute name="js_inline">

              <script type="text/javascript">

                  $(document).ready(function () {

                      $(function () {
                          $('[data-toggle="popover"]').popover();
                      });

                      $('.calender').click(function () {
                          $('input[name="daterange"]').click();
                      });
                      $('#date-range-warn').html('');
                  });

                  $("input[name='winnerSelectionMethod']").change(function () {
                      var event_sender = $(this);
                      var position_text_box = $("input[name='winnerPosition']");
                      if (event_sender.val() == 'POSITION_BASED') {
                          position_text_box.removeAttr('disabled');
                      } else {
                          position_text_box.attr('disabled', 'disabled');
                      }
                  });

                  $("input[name='winnerPosition']").change(function () {
                      var event_sender = $(this);
                      var first_decimal_point = event_sender.val() % 10;
                      if (first_decimal_point == 1 && event_sender.val() != 11) {
                          $('.position-tag').html('st');
                      } else if (first_decimal_point == 2 && event_sender.val() != 12) {
                          $('.position-tag').html('nd');
                      } else {
                          $('.position-tag').html('th');
                      }
                  });

                  $("input[name='winnerPosition']").keydown(function (e) {
                      if ($.inArray(e.keyCode, [46, 8, 9, 27, 13, 110]) !== -1 ||
                                  // Allow: Ctrl+A
                              (e.keyCode == 65 && e.ctrlKey === true) ||
                                  // Allow: Ctrl+C
                              (e.keyCode == 67 && e.ctrlKey === true) ||
                                  // Allow: Ctrl+X
                              (e.keyCode == 88 && e.ctrlKey === true) ||
                                  // Allow: home, end, left, right
                              (e.keyCode >= 35 && e.keyCode <= 39)) {
                          // let it happen, don't do anything
                          return;
                      }
                      // Ensure that it is a number and stop the key press
                      if ((e.shiftKey || (e.keyCode < 48 || e.keyCode > 57)) && (e.keyCode < 96 || e.keyCode > 105)) {
                          e.preventDefault();
                      }
                  });

                  var selectedShortCode = '';
                  var enteredKeyword = '';
                  $("#inputShortCode").change(function () {
                      selectedShortCode = $(this).val();
                      checkShortCodeKeyWord();
                  });

                  $("#key-word").change(function () {
                      enteredKeyword = $(this).val();
                      checkShortCodeKeyWord();
                  });

                  function checkShortCodeKeyWord() {
                      $.get('<c:url value="/campaign-manager/check-shortcode-keyword"/>?shortCode=' + selectedShortCode + '&keyword=' + enteredKeyword + '&campId=', function (data, status) {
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
                      if ($('#txtDateRange').val() == '') {
                          $('#date-range-warn').html('Please select campaign running period');
                          e.preventDefault();
                          return false;
                      }
                      return true;
                  });


                  <%--date range picker--%>
                  $(function () {
                      var date = new Date();

                      $('input[name="daterange"]').daterangepicker({
                          //minDate: date,
                          autoUpdateInput: false,
                          "linkedCalendars": false,
                          "showDropdowns": true,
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

                  <%-- Populating user Short codes when user is selected from the dropdown --%>
                  <c:url var="findUsersUrl" value="/campaign-manager/users" />
                  $(document).ready(
                          function () {
                              $.getJSON('${findUsersUrl}', {
                                  ajax: 'true'
                              }, function (data) {
                                  var html = '<option value="">Select User</option>';
                                  var len = data.length;
                                  for (var i = 0; i < len; i++) {
                                      html += '<option value="' + data[i].id + '">'
                                      + data[i].name + '</option>';
                                  }
                                  html += '</option>';

                                  $('#inputCampOwner').html(html);
                              });
                          });

                  <%-- Populating user Short codes when user is selected from the dropdown --%>
                  <c:url var="findUserShortCodesUrl" value="/campaign-manager/short-codes" />
                  $(document).ready(function () {
                      $('#inputCampOwner').change(
                              function () {
                                  $.getJSON('${findUserShortCodesUrl}', {
                                      ownerId: $(this).val(),
                                      ajax: 'true'
                                  }, function (data) {

                                      var html = '<option value="">Select Short-code</option>';

                                      var pcodes = data.private;
                                      var plen = pcodes.length;

                                      if (plen > 0) {
                                          html += '<optgroup label=" Private Codes">';
                                          for (var i = 0; i < plen; i++) {
                                              html += '<option value="' + pcodes[i] + '">'
                                              + pcodes[i] + '</option>';
                                          }
                                          html += '</option>';
                                          html += '</optgroup>';
                                      }

                                      var scodes = data.shared;
                                      var slen = scodes.length;

                                      if (slen > 0) {
                                          html += '<option data-divider="true" disabled></option>';
                                          html += '<optgroup label=" Shared Codes">';
                                          for (var i = 0; i < slen; i++) {
                                              html += '<option value="' + scodes[i] + '">'
                                              + scodes[i] + '</option>';
                                          }
                                          html += '</option>';
                                          html += '</optgroup>';
                                      }
                                      $('#inputShortCode').html(html);
                                  });
                              });
                  });

                  $(document).ready(function () {
                      $('#inputCampOwner').on('change', function () {
                          if ($('#inputCampOwner option:selected').val() == '') {
                              $('#inputShortCode').attr("disabled", true);
                          } else {
                              $('#inputShortCode').attr("disabled", false);
                              $('#inputShortCode').focus();
                          }
                      });
                  });
              </script>

       </jsp:attribute>

</hms:twrapper>
