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
  ~ @Since 10/18/16 4:06 PM
  --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<div id="editBlacklistedUser" class="modal fade modal-theme" role="dialog">
    <div class="modal-dialog">

        <div class="modal-content">
            <div class="modal-header">
                <button type="button" class="close" data-dismiss="modal">&times;</button>
                <h4 class="modal-title">Blacklist User</h4>
            </div>
            <form role="form" id="formEditBlacklist" action="<c:url value="/campaign-manager/blacklist/update"/>"
                  method="post">
                <div class="modal-body">

                    <input type="hidden" id="idEdit" name="id"/>

                    <input type="hidden" id="campaignIdEdit" name="campaign" value="${selectedCampaign.id}"/>

                    <div class="form-group">
                        <label for="msisdnEdit">MSISDN</label>
                        <input type="text" class="form-control input-sm" id="msisdnEdit" name="msisdn"
                               required="true" maxlength="50">
                    </div>

                    <div class="form-group">
                        <label for="remarksEdit">Remarks</label>
            <textarea type="text" class="form-control input-sm" id="remarksEdit" name="remarks"
                      rows="3" maxlength="250"></textarea>
                    </div>

                </div>
                <div class="modal-footer">
                    <button type="submit" id="submitProduct" class="btn btn-default btn-modal-success btn-theme">
                        <fmt:message key="spm.modal.button.save.value"/><i class="fa fa-check"></i>
                    </button>
                    <button type="button" class="btn btn-default btn-modal-danger" data-dismiss="modal">
                        <fmt:message key="spm.modal.button.close.value"/>
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>
