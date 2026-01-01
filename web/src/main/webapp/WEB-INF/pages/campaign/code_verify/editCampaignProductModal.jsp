<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 12/11/15
  Time: 1:16 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<div id="editCampaignProductModal" class="modal fade modal-theme" role="dialog">
    <div class="modal-dialog">

        <div class="modal-content">
            <div class="modal-header">
                <button type="button" class="close" data-dismiss="modal">&times;</button>
                <h4 class="modal-title"><fmt:message key="campaign.product.tab.modal.edit.title"/></h4>
            </div>
            <form role="form" id="formEditCampaignProduct"
                  action="<c:url value="/campaign-manager/code-verify-campaign/products/update"/>"
                  method="post">
                <div class="modal-body">

                    <input type="hidden" id="campaignIdEditForm" name="campaignId" value="${selectedCampaign.id}"/>

                    <input type="hidden" id="productIdEditForm" name="productId" value="0"/>

                    <div class="form-group">
                        <label for="txtCodeEditForm">
                            <fmt:message key="campaign.product.tab.modal.add.edit.label.code"/>
                        </label>
                        <input type="text" class="form-control input-sm" id="txtCodeEditForm" name="code"
                               required="true" maxlength="100" pattern="[a-zA-Z0-9]+">
                    </div>

                    <div class="form-group">
                        <label for="txtExpDateEditForm">
                            <fmt:message key="campaign.product.tab.modal.add.edit.label.expdate"/>
                        </label>
                        <input type="text" class="form-control input-sm" id="txtExpDateEditForm" name="expDate"
                               required="true" readonly>
                    </div>

                </div>
                <div class="modal-footer">
                    <button type="submit" id="submitProduct" class="btn btn-default btn-modal-success btn-theme">
                        <fmt:message key="spm.modal.button.save.value"/>
                        <i class="fa fa-check"></i>
                    </button>
                    <button type="button" class="btn btn-default btn-modal-danger" data-dismiss="modal">
                        <fmt:message key="spm.modal.button.close.value"/>
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>
