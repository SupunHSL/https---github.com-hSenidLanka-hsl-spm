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
  ~ @Since 11/21/16 1:44 PM
  --%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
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
            <h4><fmt:message key="campaign.vote.page.edit.title"/></h4>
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

            <form:form class="form-horizontal" action="/campaign-manager/vote-campaign/user/save"
                       modelAttribute="currentCampaign" method="POST"
                       name="catgoryEditForm" id="campaignEditForm">

                <form:hidden path="id" value="${currentCampaign.id}"/>
                <form:hidden path="status" value="${currentCampaign.status}"/>

                <div class="form-group required">
                    <label for="inputCampName" class="col-md-3 control-label">
                        <fmt:message key="campaign.vote.page.form.name.label"/>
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
                                <fmt:message key="campaign.vote.create.page.form.user.label"/>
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
                        <fmt:message key="campaign.vote.create.page.form.shortcode.label"/>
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
                                <optgroup label="Shared Short-code">
                                    <form:options items="${sharedCodes}"/>
                                </optgroup>
                            </c:if>
                        </form:select>
                    </div>
                </div>

                <div class="form-group">
                    <label for="key-word" class="col-md-3 control-label">
                        <fmt:message key="campaign.vote.create.page.form.keyword.label"/>
                    </label>

                    <div class="col-md-9">
                        <form:input type="text" class="form-control input-sm" id="key-word" path="keyword"
                                    pattern="[a-zA-Z0-9]+" title="Spaces are not allowed"/>
                        <p id="key-word-warn" class="text-danger"></p>
                    </div>
                </div>

                <div class="form-group required">
                    <label for="date-range" class="col-md-3 control-label">
                        <fmt:message key="campaign.vote.create.page.form.period.label"/>
                    </label>

                    <div class="col-md-9">
                        <div class="input-group">
                            <input type="text" class="form-control" name="daterange" id="date-range" required="true"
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

                <c:set var="promoCheckBoxAdded" value="false"/>
                <security:authorize access="hasRole('ROLE_EDIT_USSD_PROMOS')">
                    <div class="form-group">
                        <label for="ussdSupported" class="col-md-3 control-label">
                            <fmt:message key="campaign.vote.create.page.form.ussd.support.label"/>
                        </label>

                        <div class="col-md-9">
                            <c:choose>
                                <c:when test="${operation == 'Create'}">
                                    <div class="input-group">
                                        <div class="checkbox">
                                            <form:checkbox id="ussdSupported" path="ussdSupported"/>
                                            <c:set var="promoCheckBoxAdded" value="true"/>
                                        </div>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <p class="form-control-static">
                                        <c:choose>
                                            <c:when test="${currentCampaign.ussdSupported eq true}">
                                                Yes
                                            </c:when>
                                            <c:otherwise>
                                                No
                                            </c:otherwise>
                                        </c:choose>
                                    </p>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </security:authorize>

                <c:if test="${promoCheckBoxAdded eq false}">
                    <input type="hidden" name="ussdSupported" value="${currentCampaign.ussdSupported}">
                </c:if>


                <div class="form-group">
                    <label for="success-response" class="col-md-3 control-label"><fmt:message
                            key="campaign.vote.create.page.form.success.response.label"/></label>

                    <div class="col-md-9">
                        <form:textarea class="form-control input-sm" id="success-response"
                                       cssStyle="max-width: 100%; min-width: 100%" path="successResponse"
                                       maxlength="140"/>
                    </div>
                </div>

                <div class="form-group">
                    <label for="fail-response" class="col-md-3 control-label">
                        <fmt:message key="campaign.vote.create.page.form.fail.response.label"/>
                    </label>

                    <div class="col-md-9">
                        <form:textarea type="text" class="form-control input-sm" id="fail-response"
                                       cssStyle="max-width: 100%; min-width: 100%" path="failResponse" maxlength="140"/>

                    </div>
                </div>

                <div class="form-group">
                    <label for="success-response" class="col-md-3 control-label">
                        <fmt:message key="campaign.vote.create.page.form.reply.options.label"/>
                    </label>

                    <div class="col-md-9">
                        <div id="vote-list">
                            <c:set var="count" value="0" scope="page"/>

                            <c:forEach var="voteOption" items="${voteOptions}" varStatus="i">

                                <c:set var="count" value="${count + 1}" scope="page"/>

                                <div class="vote-box"
                                        <c:if test="${voteOption.status != 'ENABLED'}"> style="background-color: #E7E7E7;" </c:if>>
                                    <h5><fmt:message key="campaign.vote.create.page.form.reply.option.title"/><span
                                            id="sp${count}" class="pos_num">${count}</span></h5>

                                    <div class="row">
                                        <div class="col-md-3">
                                            <input type="text" name="vo${count}"
                                                   class="form-control input-sm vote-op"
                                                   placeholder="<fmt:message key="campaign.vote.create.page.form.reply.option.code.placeholder"/>"
                                                   required="required" maxlength="8"
                                                   value="${voteOption.voteOption}"
                                                   <c:if test="${voteOption.status != 'ENABLED'}">readonly="readonly" </c:if>/>
                                        </div>
                                        <div class="col-md-1 vote-box-arrow">
                                            &#8594
                                        </div>
                                        <div class="col-md-6">
                                            <input type="text" name="vv${count}" class="form-control input-sm vote-dv"
                                                   placeholder="<fmt:message key="campaign.vote.create.page.form.reply.option.displayvalue.placeholder"/>"
                                                   required="required"
                                                   maxlength="${displayValueLength}" value="${voteOption.displayValue}"
                                                   <c:if test="${voteOption.status != 'ENABLED'}">readonly="readonly" </c:if>/>
                                        </div>
                                        <div class="col-md-2">
                                            <label class="checkbox-inline"><input type="checkbox"
                                                                                  name="vs${count}"
                                                                                  class="vote-status"
                                                                                  <c:if test="${voteOption.status == 'ENABLED'}">checked</c:if>><fmt:message
                                                    key="campaign.vote.create.page.form.reply.option.enabled.label"/></label>
                                        </div>
                                        <input type="hidden" name="vi${count}" value="${voteOption.id}"/>
                                    </div>
                                    <div class="row vote-row-2">
                                        <div class="col-md-4">
                                        </div>
                                        <div class="col-md-6">
                                            <input type="text" name="vd${count}" class="form-control input-sm"
                                                   placeholder="<fmt:message key="campaign.vote.create.page.form.reply.option.description.placeholder"/>"
                                                   maxlength="200"
                                                   value="${voteOption.description}"
                                                   <c:if test="${voteOption.status != 'ENABLED'}">readonly="readonly" </c:if>/>
                                        </div>
                                    </div>
                                </div>

                            </c:forEach>

                        </div>
                        <a id="btnAddOp" class="btn btn-default" style="font-size: 12px">+ Add More</a>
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

    <jsp:attribute name="after_page_body">
        <jsp:include page="../../alertModal.jsp"/>
    </jsp:attribute>

    <jsp:attribute name="js_inline">

              <script type="text/javascript">

                  var count = <c:out value="${count}"/>;
                  var maxValue = ${maxVoteOptions};
                  <c:choose>
                  <c:when test="${operation == 'Create'}">
                  var isNumericVoteOps = false;
                  </c:when>
                  <c:otherwise>
                  var isNumericVoteOps = ${currentCampaign.ussdSupported};
                  </c:otherwise>
                  </c:choose>

                  var restrictedVoteOps = [<c:forEach var="value" items="${ussdReservedValues}" varStatus="i"><c:set var="reservedValuecount" value="${reservedValuecount + 1}" scope="page"/>'${value}'<c:if test="${fn:length(ussdReservedValues) ne reservedValuecount}">, </c:if></c:forEach>];

                  $(document).ready(function () {

                      $(function () {
                          $('[data-toggle="popover"]').popover();
                      });

                      $('#date-range-warn').html('');

                      if (count == maxValue) {
                          $('#btnAddOp').hide();
                      }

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

                      $('#btnAddOp').click(function () {
                          if (count < maxValue) {
                              count++;
                              if (count == maxValue) {
                                  $('#btnAddOp').hide();
                              }
                              $('#vote-list').append('<div class="vote-box"><button type="button" class="close cls">&times;</button><h5><fmt:message key="campaign.vote.create.page.form.reply.option.title"/> <span id="sp' + count +
                              '" class="pos_num">' + count +
                              '</span></h5> <div class="row"><div class="col-md-3"><input type="text" name="vo' + count +
                              '" class="form-control input-sm vote-op" placeholder="<fmt:message key="campaign.vote.create.page.form.reply.option.code.placeholder"/>" required="required" maxlength="8"/></div><div class="col-md-1 vote-box-arrow">&#8594</div><div class="col-md-6"><input type="text" name="vv' + count +
                              '" class="form-control input-sm vote-dv" placeholder="<fmt:message key="campaign.vote.create.page.form.reply.option.displayvalue.placeholder"/>" required="required" maxlength="${displayValueLength}"/></div><div class="col-md-2"> <label class="checkbox-inline"><input type="checkbox" class="vote-status" name="vs' + count +
                              '" checked><fmt:message key="campaign.vote.create.page.form.reply.option.enabled.label"/></label></div><input type="hidden" name="vi' + count + '"/></div><div class="row vote-row-2"><div class="col-md-4"></div><div class="col-md-6"> <input type="text" name="vd' + count +
                              '" class="form-control input-sm" placeholder="<fmt:message key="campaign.vote.create.page.form.reply.option.description.placeholder"/>"  maxlength="200""/></div></div></div>');
                          }
                      });

                      $('#vote-list').on('click', '.cls', function () {
                          if (count >= 3) {
                              var rmPosition = $(this).parent().children('h5').children('.pos_num').html();
                              $(this).parent().remove();
                              count--;
                              reArrangePositions(rmPosition, count);
                              if (count == maxValue - 1) {
                                  $('#btnAddOp').show();
                              }
                          } else {
                              $('#alertTitle').html('Warning');
                              $('#alertText').html('Number of vote options should be between 2 - ' + maxValue);
                              $('#alertModal').modal('show');
                          }
                      });

                      function reArrangePositions(from, to) {
                          for (i = from; i <= to + 1; i++) {
                              var newIndex = i - 1;
                              $('#sp' + i).text(newIndex);
                              $('#sp' + i).attr('id', 'sp' + newIndex);
                              $('input[name=vo' + i + ']').attr('name', 'vo' + newIndex);
                              $('input[name=vd' + i + ']').attr('name', 'vd' + newIndex);
                              $('input[name=vi' + i + ']').attr('name', 'vi' + newIndex);
                          }

                      }

                      var old_value;
                      $('#vote-list').on('focusin', '.vote-op', function () {
                          old_value = $(this).val();
                      });

                      $('#vote-list').on('change', '.vote-op', function () {
                          var event_sender = $(this);
                          var flag_match = 0;

                          $(".vote-op").each(function () {
                              if ($(this).val() == event_sender.val()) {
                                  flag_match++;
                              }
                              if ($(this).val() == old_value) {
                                  $(this)[0].setCustomValidity('');
                              }
                          });
                          if (flag_match > 1) {
                              event_sender[0].setCustomValidity('Vote options must be unique.');

                          } else {
                              event_sender[0].setCustomValidity('');
                          }
                          if (isNumericVoteOps) {
                              if ($.inArray($(this).val(), restrictedVoteOps) != -1) {
                                  $(this).val('');
                                  $('#alertTitle').html('Warning');
                                  $('#alertText').html(restrictedVoteOps + ' are reserved for standard USSD menu operations');
                                  $('#alertModal').modal('show');
                              }
                          }
                      });
                  });

                  var old_display_value;
                  $('#vote-list').on('focusin', '.vote-dv', function () {
                      old_display_value = $(this).val();
                  });

                  $('#vote-list').on('change', '.vote-dv', function () {
                      var event_sender = $(this);
                      var flag_match = 0;
                      $(".vote-dv").each(function () {
                          if ($(this).val() == event_sender.val()) {
                              flag_match++;
                          }
                          if ($(this).val() == old_display_value) {
                              $(this)[0].setCustomValidity('');
                          }
                      });
                      if (flag_match > 1) {
                          event_sender[0].setCustomValidity('Display values should be unique.');
                      } else {
                          event_sender[0].setCustomValidity('');
                      }
                  });

                  $('#vote-list').on('change', '.vote-status', function () {
                      var rootDiv = $(this).parent().parent().parent().parent();
                      var voteCode = $(this).parent().parent().parent().children('.col-md-3').children('input');
                      var voteDValue = $(this).parent().parent().parent().children('.col-md-6').children('input');
                      var voteDescription = rootDiv.children('.vote-row-2').children('.col-md-6').children('input');
                      if (this.checked) {
                          rootDiv.css('background-color', '#D3D3D3');
                          voteCode.prop("readonly", false);
                          voteDValue.prop("readonly", false);
                          voteDescription.prop("readonly", false);
                      } else {
                          if (voteCode.val() == '' || voteDValue.val() == '') {
                              alert('Vote code or display value cannot be blank');
                              $(this).prop('checked', true);
                          } else {
                              rootDiv.css('background-color', '#E7E7E7');
                              voteCode.prop("readonly", true);
                              voteDValue.prop("readonly", true);
                              voteDescription.prop("readonly", true);
                          }
                      }
                  });

                  $('#vote-list').on('keydown', '.vote-op', function (e) {
                      if (isNumericVoteOps) {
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
                      } else if (e.which == 32) {
                          return false;
                      }
                  });

                  <security:authorize access="hasRole('ROLE_EDIT_USSD_PROMOS')">
                  var isWarnShown = false;
                  $('#ussdSupported').change(function () {
                      isNumericVoteOps = $(this).is(":checked");
                      if ($(this).is(":checked")) {
                          if (!isWarnShown) {
                              $('#alertTitle').html('Warning');
                              $('#alertText').html('Only numeric values can be added as vote options when USSD supported and ' + restrictedVoteOps + ' are reserved for menu controllers.');
                              $('#alertModal').modal('show');
                              isWarnShown = true;
                          }
                          $(".vote-op").each(function () {
                              if (isNaN($(this).val())) {
                                  $(this).val('');
                              }
                              if ($(this).val() == '91' || $(this).val() == '99') {
                                  $(this).val('');
                              }
                          });
                      }
                  });
                  </security:authorize>

                  $(document).ready(function () {
                      $('.calender').click(function () {
                          $('input[name="daterange"]').click();
                      });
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

