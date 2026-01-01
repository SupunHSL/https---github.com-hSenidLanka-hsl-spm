<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 6/3/16
  Time: 4:35 PM
  To change this template use File | Settings | File Templates.
--%>
<hms:twrapper>
    <jsp:attribute name="set_manu_active_item">
        <c:set var="active_m_item" scope="request" value="${MENU_ITEM_USSD_PROMO}"/>
    </jsp:attribute>

    <jsp:attribute name="css_file_includes">
        <link href="<c:url value="/css/bootstrap-table.css" />" rel="stylesheet">
        <link href="<c:url value="/css/select2.min.css" />" rel="stylesheet">
    </jsp:attribute>

    <jsp:attribute name="js_file_includes">
        <script src="<c:url value="/js/jquery-ui.min.js" />"></script>
        <script src="<c:url value="/js/moment.min.js" />"></script>
        <script src="<c:url value="/js/select2.full.js" />"></script>
    </jsp:attribute>

    <jsp:attribute name="page_heading">
        <div>
            <h4><c:choose>
                <c:when test="${operation == 'Create'}">
                    <fmt:message key="promo.create.page.title"/>
                </c:when>
                <c:when test="${operation == 'Edit'}">
                    <fmt:message key="promo.edit.page.title"/>
                </c:when>
            </c:choose></h4>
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

            <form:form class="form-horizontal" action="/ussd-promos/save"
                       modelAttribute="currentPromo" method="POST"
                       name="promoCreateForm" id="promoCreateForm">

                <form:hidden path="id"/>

                <div class="form-group required">
                    <label for="name" class="col-md-3 control-label">
                        <fmt:message key="promo.create.form.name.label"/>
                    </label>

                    <div class="col-md-9">
                        <form:input type="text" class="form-control input-sm" id="name" path="name"
                                    required="true" maxlength="100"/>
                    </div>
                </div>
                <c:choose>
                    <c:when test="${operation == 'Create'}">
                        <c:choose>
                            <c:when test="${currentUser.userCategory.name == 'ADMIN'}">
                                <div class="form-group required">
                                    <label for="user" class="col-md-3 control-label">
                                        <fmt:message key="promo.create.form.user.label"/>
                                    </label>

                                    <div class="col-md-4">
                                        <select class="form-control" name="user" id="user"
                                                required="true">
                                            <option selected="true" disabled="true" value="">
                                                Select User
                                            </option>
                                            <c:forEach var="user" items="${users}" varStatus="i">
                                                <option value="${user.id}">${user.name}</option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <input type="hidden" name="user" value="${currentUser.id}"/>
                            </c:otherwise>
                        </c:choose>
                    </c:when>
                    <c:when test="${operation == 'Edit'}">
                        <form:hidden path="user.id"/>
                    </c:when>
                </c:choose>

                <div class="form-group required">
                    <label for="ussdServiceCode" class="col-md-3 control-label">
                        <fmt:message key="promo.create.form.servicecode.label"/>
                    </label>

                    <div class="col-md-9">
                        <form:input type="text" class="form-control input-sm" id="ussdServiceCode"
                                    path="ussdServiceCode"
                                    required="true" maxlength="16"/>
                    </div>
                </div>

                <div class="form-group required">
                    <label for="campaign-select" class="col-md-3 control-label">
                        <fmt:message key="promo.create.form.campaigns.label"/>
                    </label>

                    <div class="col-md-9">
                        <select id="campaign-select" class="campaign-select" name="campaign-select" multiple="multiple"
                                required="required">
                            <c:if test="${currentUser.userCategory.name != 'ADMIN' || operation == 'Edit'}">
                                <c:forEach var="campaign" items="${campaigns}" varStatus="i">
                                    <option value="${campaign.id}">${campaign.name}</option>
                                </c:forEach>
                            </c:if>
                        </select>
                    </div>
                </div>

                <div class="form-group">
                    <label for="campaign-list" class="col-md-3 control-label">
                        <fmt:message key="promo.create.form.shortcuts.label"/>
                    </label>

                    <div class="col-md-9">
                        <p id="p-no-campaign-warn" class="form-control-static"><fmt:message
                                key="promo.create.form.shortcuts.warn.select.campaign"/></p>

                        <div id="campaign-list">
                        </div>
                    </div>
                </div>

                <div class="form-group">
                    <div class="col-sm-offset-3 col-md-9">
                        <button type="submit" class="btn btn-default btn-hms-theme btn-theme">
                            <fmt:message
                                    key="spm.modal.button.save.value"/>&nbsp;
                            <i class="fa fa-check"></i>
                        </button>
                    </div>
                </div>

            </form:form>


    </jsp:attribute>

    <jsp:attribute name="js_inline">

              <script type="text/javascript">
                  var campCount = 0;

                  var $multiS = $(".campaign-select").select2({});

                  var previous_data = $('#campaign-select').val();

                  $('#campaign-select').change(function (e) {
                      var current_data = $(this).val();

                      if (previous_data == null) {
                          previous_data = [];
                      }
                      if (current_data == null) {
                          current_data = [];
                      }

                      if (current_data.length > previous_data.length) {
                          var difference = [];
                          jQuery.grep(current_data, function (el) {
                              if (jQuery.inArray(el, previous_data) == -1) difference.push(el);
                          });
                          var selectedIndex = difference[0];
                          var selectedText = $('.campaign-select option[value=\'' + selectedIndex + '\']').text();
                          addToList(selectedIndex, selectedText, '');
                      } else {
                          var difference = [];
                          jQuery.grep(previous_data, function (el) {
                              if (jQuery.inArray(el, current_data) == -1) difference.push(el);
                          });
                          removeFromList(difference);
                      }
                      previous_data = $('.campaign-select').val();
                  });

                  function addToList(selectedIndex, selectedText, shortCut) {
                      campCount++;
                      hideNoCampWarn();
                      $('#campaign-list').append('<div id="divFor' + selectedIndex +
                      '" class="vote-box" style="width: 75%"> <button type="button" data-id="' + selectedIndex + '" class="close cls">&times;</button> <div class="row"><div class="col-md-6"><h5><span id="sp" class="camp-name">' + selectedText +
                      '</span></h5></div><div class="col-md-1 vote-box-arrow">&#8594</div><div class="col-md-3"><input type="text" name="campaign-' + selectedIndex + '-short-cut" class="form-control input-sm short-cut" style="margin-top: 5px" placeholder="<fmt:message key="promo.create.form.shortcut.placeholder"/>" value="' +
                      shortCut + '" required="required" maxlength="10"/></div></div><div class="row short-cut-info"><div class="col-md-8"><p class="text-note-gray">Sample short cut code:&nbsp;<span></span></p></div></div></div>');
                  }

                  function removeFromList(campId) {
                      campCount--;
                      showNoCampWarn();
                      $('#divFor' + campId).remove();
                  }

                  function deselectFromSelect(id) {
                      $('#campaign-select option[value=\'' + id + '\']').prop("selected", false);
                      $('#campaign-select').trigger("change");
                  }

                  $('#campaign-list').on('click', '.cls', function () {
                      showNoCampWarn();
                      $(this).parent().remove();
                      deselectFromSelect($(this).data('id'));
                  });

                  function showNoCampWarn() {
                      if (campCount == 0) {
                          $('#p-no-campaign-warn').show();
                      }
                  }

                  function hideNoCampWarn() {
                      if (campCount == 1) {
                          $('#p-no-campaign-warn').hide();
                      }
                  }

                  var old_value;
                  $('#campaign-list').on('focusin', '.short-cut', function () {
                      old_value = $(this).val();
                  });

                  $('#campaign-list').on('change', '.short-cut', function () {
                      var event_sender = $(this);
                      var flag_match = 0;
                      $(".short-cut").each(function () {
                          if ($(this).val() == event_sender.val()) {
                              flag_match++;
                          }
                          if ($(this).val() == old_value) {
                              $(this)[0].setCustomValidity('');
                          }
                      });
                      if (flag_match > 1) {
                          event_sender[0].setCustomValidity('Short cuts must be unique.');
                      } else {
                          event_sender[0].setCustomValidity('');
                      }
                      updateShortCut(event_sender);
                  });

                  $('#campaign-list').on('keydown', '.short-cut', function (e) {
                      // Allow: backspace, delete, tab, escape, enter and .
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

                  $("#ussdServiceCode").keydown(function (e) {
                      // Allow: backspace, delete, tab, escape, enter and .
                      if ($.inArray(e.keyCode, [46, 8, 9, 27, 13, 110]) !== -1 ||
                                  // Allow: Ctrl+A
                              (e.keyCode == 65 && e.ctrlKey === true) ||
                                  // Allow: Ctrl+C
                              (e.keyCode == 67 && e.ctrlKey === true) ||
                                  // Allow: Ctrl+X
                              (e.keyCode == 88 && e.ctrlKey === true) ||
                                  // Allow: home, end, left, right
                              (e.keyCode >= 35 && e.keyCode <= 39) ||
                                  // Allow: #
                              (e.keyCode == 51 && e.shiftKey === true) ||
                                  // Allow: standard *
                              (e.keyCode == 56 && e.shiftKey === true) ||
                                  // Allow: numeric key pad *
                              (e.keyCode == 106)) {
                          // let it happen, don't do anything
                          return;
                      }
                      // Ensure that it is a number and stop the keypress
                      if ((e.shiftKey || (e.keyCode < 48 || e.keyCode > 57)) && (e.keyCode < 96 || e.keyCode > 105)) {
                          e.preventDefault();
                      }
                  });

                  function updateShortCut(event_sender) {
                      var text = event_sender.val();
                      var service_code = $('#ussdServiceCode').val();
                      var updatableField = event_sender.parent().parent().parent().children('.short-cut-info').children('.col-md-8').children('p').children('span');
                      var infoRow = event_sender.parent().parent().parent().children('.short-cut-info');
                      if (text == '' || service_code == '') {
                          infoRow.hide();
                      } else {
                          infoRow.show();
                          var updateValue;
                          if (service_code.charAt(0) == '*' || service_code.charAt(0) == '#') {
                              updateValue = '';
                          } else {
                              updateValue = '*';
                          }
                          if (service_code.charAt(service_code.length - 1) == '*' || service_code.charAt(service_code.length - 1) == '#') {
                              updateValue = updateValue + service_code + text + '*&ltvote_option&gt#';
                          } else {
                              updateValue = updateValue + service_code + '*' + text + '*&ltvote_option&gt#';
                          }
                          updatableField.html(updateValue);
                      }
                  }

                  function updateAllShortCuts() {
                      $(".short-cut").each(function () {
                          updateShortCut($(this));
                      });
                  }

                  <c:if test="${currentUser.userCategory.name == 'ADMIN' && operation == 'Create'}">
                  $('#user').change(function () {
                      campCount = 0;
                      showNoCampWarn();
                      $('#campaign-select').html('');
                      $('#campaign-list').html('');
                      previous_data = [];
                      $.post("<c:url value="/ussd-promos/getAllCampaigns/"/>",
                              {
                                  userId: $(this).val()
                              },
                              function (data, status) {
                                  $.each(data, function (index, element) {
                                      $('#campaign-select').append('<option value="' + element.id + '">' + element.name + '</option>');
                                  });
                              });
                  });
                  </c:if>
                  <c:if test="${operation == 'Edit'}">
                  $(document).ready(function () {
                      <c:forEach var="entry" items="${currentPromo.ussdCampaigns}" varStatus="i">
                      $('#campaign-select option[value=\'' + ${entry.value.id} +'\']').prop("selected", true);
                      </c:forEach>
                      $('#campaign-select').trigger("change");
                      campCount = 0;
                      $('#campaign-list').html('');
                      <c:forEach var="entry" items="${currentPromo.ussdCampaigns}" varStatus="i">
                      addToList(${entry.value.id}, '${entry.value.name}', '${entry.key}');
                      </c:forEach>
                      updateAllShortCuts();
                  });
                  </c:if>
              </script>

       </jsp:attribute>

</hms:twrapper>
