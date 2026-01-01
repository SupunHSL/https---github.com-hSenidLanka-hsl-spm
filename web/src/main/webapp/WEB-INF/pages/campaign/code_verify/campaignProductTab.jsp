<%--
  ~  (C) Copyright 2015 hSenid Mobile Solutions (Pvt) Limited.
  ~  All Rights Reserved.
  ~ <p/>
  ~ These materials are unpublished, proprietary, confidential source code of
  ~ hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
  ~ of hSenid Mobile Solutions (Pvt) Limited.
  ~ <p/>
  ~ hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
  ~ property rights in these materials.
  ~
  --%>

<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 12/22/15
  Time: 9:53 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="C" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<div id="tabProducts" class="tab-pane fade">
    <br>

    <div class="col-md-12">
        <div class="row">

            <div class="col-md-12 text-right top-right-grp">
                <security:authorize access="hasRole('ROLE_EDIT_CAMPAIGNS')">
                    <button class="btn btn-default btn-hms-theme btn-theme"
                            href="#" data-toggle="modal" data-target="#uploadProductCSVModal">
                        <fmt:message key="campaign.product.tab.button.bulk.product.value"/>
                        <i class="fa fa-upload"></i>
                    </button>

                    <button class="btn btn-default btn-hms-theme btn-theme"
                            href="#" data-toggle="modal" data-target="#createCampaignProductModal">
                        <fmt:message key="campaign.product.tab.button.add.product.value"/>
                        <i class="fa fa-plus"></i>
                    </button>
                </security:authorize>
            </div>
        </div>

        <br>

        <table id="campaign-product-table"
               data-toggle="table"
               data-striped="true"
               data-side-pagination="server"
               data-pagination="true"
               data-sort-order="desc"
               data-show-refresh="true"
               data-search="true"
               data-search-placeholder="Search by Code"
               data-search-width="200px">

            <thead>
            <tr>
                <th data-field="code" data-sortable="true">
                    <fmt:message key="campaign.product.tab.table.product.column.code.title"/>
                </th>
                <th data-field="productStatus" data-sortable="true"
                    data-formatter="productTableStatusOperateFormatter">
                    <fmt:message key="campaign.product.tab.table.product.column.status.title"/>
                </th>
                <th data-field="insertedDate" data-sortable="true">
                    <fmt:message key="campaign.product.tab.table.product.column.insertdate.title"/>
                </th>
                <th data-field="expireDate" data-sortable="true">
                    <fmt:message key="campaign.product.tab.table.product.column.expdate.title"/>
                </th>
                <c:if test="${selectedCampaign.status != 'EXPIRED' && selectedCampaign.status != 'STOPPED'}">
                    <th data-field="action" data-formatter="productTableActionOperateFormatter"
                        data-events="productTableActionOperateEvents">
                        <fmt:message key="campaign.product.tab.table.product.column.action.title"/>
                    </th>
                </c:if>
            </tr>
            </thead>

            <tbody>
            </tbody>
        </table>
    </div>

</div>
