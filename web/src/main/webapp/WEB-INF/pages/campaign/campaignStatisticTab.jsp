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
  ~ @Since 7/30/17 1:46 PM
  --%>


<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="C" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div id="tabCampStatistics" class="tab-pane fade">

  <h4 class="campaigsn-desc-tab-title"><i class="fa fa-bar-chart-o"></i> ${selectedCampaign.name}
     Campaign Statistics</h4>
  <div class="row">
    <div class="col-md-8">


      <div class="portlet solid bordered grey-cararra">
        <div class="portlet-title">
          <div class="caption">
            <i class="fa fa-bar-chart-o"></i>Daily Campaign Traffic
          </div>
          <div class="actions">
          </div>
        </div>
        <div class="portlet-body">
          <div id="response-graph-loader" class="overlay-mini" style="display: none">
            <div class="loader-mini-wrapper">
              <div class="loader-mini"></div>
              <div class="loader-mini-text">Loading...</div>
            </div>
          </div>
          <canvas id="canvas-stat"></canvas>
        </div>
      </div>
    </div>

    <div class="col-md-4">

    </div>
  </div>

</div>
