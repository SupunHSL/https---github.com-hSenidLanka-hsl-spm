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
  ~ @Since 10/18/16 1:16 PM
  --%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="C" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<div id="tabBlackList" class="tab-pane fade">

    <br>

    <div id="table-row" class="row">

        <div class="col-md-12">

            <div class="row">

                <div class="col-md-12 text-right top-right-grp">
                    <c:if test="${selectedCampaign.status != 'EXPIRED' && selectedCampaign.status != 'STOPPED'}">
                        <security:authorize access="hasRole('ROLE_EDIT_CAMPAIGNS')">
                            <button class="btn btn-default btn-theme" data-toggle="modal"
                                    data-target="#addBlacklistedUserModal">
                                Add Blacklisted User
                                &nbsp;<i class="fa fa-plus"></i>
                            </button>
                        </security:authorize>
                    </c:if>
                </div>
            </div>

            <br>

            <table id="campaign-blacklist-table"
                   data-toggle="table"
                   data-striped="true"
                   data-side-pagination="server"
                   data-pagination="true"
                   data-show-refresh="true"
                   data-search="true"
                   data-search-placeholder="Enter MSISDN"
                   data-search-width="160px">
                <thead>
                <tr>
                    <th data-field="msisdn" data-width="20%">
                        MSISDN
                    </th>
                    <th data-field="remark">
                        Remarks
                    </th>
                    <c:if test="${selectedCampaign.status != 'EXPIRED' && selectedCampaign.status != 'STOPPED'}">
                        <th data-field="action" data-formatter="blacklistTableActionOperateFormatter"
                            data-width="15%" data-events="blacklistTableActionOperateEvents">
                            Actions
                        </th>
                    </c:if>
                </tr>
                </thead>

                <tbody>
                </tbody>
            </table>

        </div>
    </div>
</div>
