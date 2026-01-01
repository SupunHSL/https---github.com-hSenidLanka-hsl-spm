<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 11/16/15
  Time: 5:22 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<div id="sharedShortCodeDetailModal" class="modal fade" role="dialog">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <button id="btnCloseModal2" type="button" class="close" data-dismiss="modal">&times;</button>
                <h4 class="modal-title">Short Code Details</h4>
            </div>
            <div class="modal-body">

                <h4>Users of Short Code <span id="spanShortCode"></span></h4>

                <div id="userRemoveTableDiv">
                    <table id="shared-shortcode-user-table"
                           data-toggle="table"
                           data-striped="true"
                           data-pagination="true">

                        <thead>
                        <tr>
                            <th data-field="userName" data-width="80%" data-sortable="true"><fmt:message
                                    key="shared.shortcode.page.modal.details.table.users.column.user.title"/></th>
                            <th data-field="action" data-width="20%" data-align="center"
                                data-formatter="codeUserActionOperateFormatter" data-events="codeUserActionOperateEvents">
                                <fmt:message key="shared.shortcode.page.modal.details.table.users.column.user.Action"/>
                            </th>
                        </tr>
                        </thead>

                        <tbody>

                        </tbody>
                    </table>
                </div>

            </div>
            <div class="modal-footer">
                <button id="btnCloseModal" type="button" class="btn btn-default btn-hms-theme" data-dismiss="modal"><fmt:message
                        key="spm.modal.button.close.value"/></button>
            </div>
        </div>

    </div>
</div>