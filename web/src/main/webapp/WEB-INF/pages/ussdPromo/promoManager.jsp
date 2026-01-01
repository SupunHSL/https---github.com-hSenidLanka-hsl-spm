<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 6/3/16
  Time: 2:46 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="C" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<hms:twrapper>
    <jsp:attribute name="set_manu_active_item">
        <c:set var="active_m_item" scope="request" value="${MENU_ITEM_USSD_PROMO}"/>
    </jsp:attribute>

    <jsp:attribute name="css_file_includes">
        <link href="<c:url value="/css/bootstrap-table.css" />" rel="stylesheet">
    </jsp:attribute>

    <jsp:attribute name="js_file_includes">
        <script src="<c:url value="/js/moment-datepicker.js" />"></script>
        <script src="<c:url value="/js/bootstrap-datetimepicker.min.js" />"></script>
        <script src="<c:url value="/js/bootstrap-table.js" />"></script>
    </jsp:attribute>

    <jsp:attribute name="page_heading">
        <div class="row">
            <div class="col-md-9">
                <h3 class="page-title">
            <fmt:message key="promo.page.title"/>
            <small><fmt:message key="promo.page.description"/></small>
                </h3>
            </div>
            <div class="col-md-3 page-top-right">
                <security:authorize access="hasRole('ROLE_EDIT_USSD_PROMOS')">
                    <a class="btn btn-default btn-theme pull-right"
                       href="<c:url value="/ussd-promos/create/"/>">
                        <fmt:message key="promo.page.button.add.value"/>
                        &nbsp;<i class="fa fa-plus"></i>
                    </a>
                </security:authorize>
            </div>
        </div>
    </jsp:attribute>
    <jsp:attribute name="page_body">

        <div id="table-row" class="row">
            <div id="table-col" class="col-md-12">

                <div id="resultMsg">
                   <c:if test="${msg != null}">
                        <div class="alert alert-${css} alert-dismissible" role="alert">
                           <button type="button" class="close" data-dismiss="alert">
                                  <span aria-hidden="true">&times;</span>
                                  <span class="sr-only">Close</span>
                           </button>
                           <strong> ${msg} </strong>
                         </div>
                    </c:if>
                 </div>

             <table id="ussd-promo-table"
               data-toggle="table"
               data-striped="true"
               data-side-pagination="server"
               data-pagination="true"
               data-search="true"
               data-show-refresh="true">

             <thead>
              <tr>
                <th data-field="name" data-formatter="promoTableNameOperateFormatter"
                    data-sortable="true">
                    <fmt:message key="promo.page.table.promos.column.name.title"/>
                </th>
                <th data-field="createdDate" data-sortable="true">
                    <fmt:message key="promo.page.table.promos.column.date.title"/>
                </th>
                <th data-field="user" data-sortable="true">
                    <fmt:message key="promo.page.table.promos.column.user.title"/>
                </th>
                <th data-field="ussdServiceCode" data-sortable="true">
                    <fmt:message key="promo.page.table.promos.column.servicecode.title"/>
                </th>
                <th data-field="status" data-formatter="promoTableStatusOperateFormatter">
                    <fmt:message key="promo.page.table.promos.column.status.title"/>
                </th>
                <th data-field="action" data-formatter="promoTableActionOperateFormatter"
                    data-events="promoTableActionOperateEvents">
                    <fmt:message key="promo.page.table.promos.column.action.title"/>
                </th>
              </tr>
             </thead>

             <tbody>
             </tbody>
             </table>
            </div>
        </div>
    </jsp:attribute>

    <jsp:attribute name="after_page_body">
        <!--modals-->
        <jsp:include page="promoStateChangeWarningModal.jsp"/>
    </jsp:attribute>


      <jsp:attribute name="js_inline">
        <script type="text/javascript">

            var promoId;
            var operation;

            $(document).ready(function () {
                refreshUssdPromoTable();
            });

            //table data refresh function
            function refreshUssdPromoTable() {
                $('#ussd-promo-table').bootstrapTable('refresh', {
                    method: 'get',
                    url: '<c:url value="/ussd-promos/all-promos/"/>'
                });
            }

            $('#btnPromoChangeState').click(function () {
                showLoading();
                $('#promoStateChangeWarningModal').modal('hide');


                if (operation == 'delete') {
                    $.ajax({
                        url: '<c:url value="/ussd-promos/delete/"/>' + promoId,
                        success: function (result) {
                            setResultMessage(result);
                            refreshUssdPromoTable();
                            hideLoading();
                        }
                    });
                } else if (operation == 'disable') {
                    $.ajax({
                        url: '<c:url value="/ussd-promos/disable/"/>' + promoId,
                        success: function (result) {
                            setResultMessage(result);
                            refreshUssdPromoTable();
                            hideLoading();
                        }
                    });
                } else if (operation == 'enable') {
                    $.ajax({
                        url: '<c:url value="/ussd-promos/enable/"/>' + promoId,
                        success: function (result) {
                            setResultMessage(result);
                            refreshUssdPromoTable();
                            hideLoading();
                        }
                    });
                }
            });

            window.promoTableActionOperateEvents = {
                'click .delete-promo': function (e, value, row, index) {
                    promoId = row.id;
                    operation = 'delete';
                    $('#spanPromoStateChangeTitle').html('USSD Promo delete confirm');
                    $('#spanPromoStateChangeText').html('This action will delete ussd promo');
                    $('#promoStateChangeWarningModal').modal('show');
                },
                'click .enable-promo': function (e, value, row, index) {
                    promoId = row.id;
                    operation = 'enable';
                    $('#spanPromoStateChangeTitle').html('USSD Promo enable confirm');
                    $('#spanPromoStateChangeText').html('This action will enable ussd promo');
                    $('#promoStateChangeWarningModal').modal('show');

                },
                'click .disable-promo': function (e, value, row, index) {
                    promoId = row.id;
                    operation = 'disable';
                    $('#spanPromoStateChangeTitle').html('USSD Promo disable confirm');
                    $('#spanPromoStateChangeText').html('This action will disable ussd promo');
                    $('#promoStateChangeWarningModal').modal('show');

                }
            };

            var editUrl = '<c:url value="/ussd-promos/edit/"/>';

            //set product table actions
            function promoTableActionOperateFormatter(value, row, index) {

                if (row.status == 'ACTIVE') {
                    return [
                        '<a class="disable-promo btn btn-xs btn-default" href="javascript:void(0)" title="Disable">',
                        '<i class="glyphicon glyphicon-ban-circle"></i> ',
                        '</a>&nbsp&nbsp',
                        '<a class="edit-promo btn btn-xs btn-default" href="' + editUrl + row.id + '" title="Edit">',
                        '<i class="glyphicon glyphicon-edit"></i> ',
                        '</a>&nbsp&nbsp',
                        '<a class="delete-promo btn btn-xs btn-default" href="javascript:void(0)" title="Delete">',
                        '<i class="glyphicon glyphicon-trash"></i> ',
                        '</a>'
                    ].join('');
                } else if (row.status == 'INACTIVE') {
                    return [
                        '<a class="enable-promo btn btn-xs btn-default" href="javascript:void(0)" title="Enable">',
                        '<i class="glyphicon glyphicon-check"></i> ',
                        '</a>&nbsp&nbsp',
                        '<a class="edit-promo btn btn-xs btn-default" href="' + editUrl + row.id + '" title="Edit">',
                        '<i class="glyphicon glyphicon-edit"></i> ',
                        '</a>&nbsp&nbsp',
                        '<a class="delete-promo btn btn-xs btn-default" href="javascript:void(0)" title="Delete">',
                        '<i class="glyphicon glyphicon-trash"></i> ',
                        '</a>'
                    ].join('');
                } else if (row.status == 'DELETED') {
                    return [].join('');
                }
            }

            function promoTableStatusOperateFormatter(value, row, index) {

                if (value == "ACTIVE") {
                    return [
                        '<span class="label label-active">',
                        value,
                        '</span>'
                    ].join('');
                } else if (value == "INACTIVE") {
                    return [
                        '<span class="label label-inactive">',
                        value,
                        '</span>'
                    ].join('');
                } else if (value == "DELETED") {
                    return [
                        '<span class="label label-deleted">',
                        value,
                        '</span>'
                    ].join('');
                }
            }

            function promoTableNameOperateFormatter(value, row, index) {
                if (row.status == "DELETED") {
                    return [
                        '<span class="text-muted">',
                        value,
                        '</span>'
                    ].join('');
                } else {
                    return [
                        '<a href="<c:url value="/ussd-promos/view/"/>' + row.id + '" class="link-dotted">',
                        value,
                        '</a>'
                    ].join('');
                }
            }

        </script>

    </jsp:attribute>


</hms:twrapper>