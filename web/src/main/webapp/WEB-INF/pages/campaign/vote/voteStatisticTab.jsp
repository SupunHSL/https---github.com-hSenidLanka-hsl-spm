<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="C" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%--
  Created by IntelliJ IDEA.
  User: yasitha
  Date: 5/20/16
  Time: 5:34 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div id="tabStatistics" class="tab-pane fade">

    <%--    <div class="col-md-5">
                <div class="campaign-desc-tab-title">--%>
                    <h4 class="campaign-desc-tab-title"><i class="fa fa-bar-chart-o"></i> ${selectedCampaign.name}
                        <fmt:message key="campaign.statistics.tab.title"/></h4>
  <%--              </div>
        </div>--%>
    <div class="row">
        <div class="col-md-8">

            <div class="portlet solid bordered grey-cararra">
                <div class="portlet-title">
                    <div class="caption">
                        <i class="fa fa-bar-chart-o"></i>Response for Vote Options
                    </div>
                    <div class="actions">
                        <div class="btn-group" data-toggle="buttons">
                            <a class="btn grey-steel btn-sm" id="refreshLink" title="Refresh">
                                <span class="fa fa-refresh"></span></a>
                            <a class="btn grey-steel btn-sm" id="downloadLnk" download="${selectedCampaign.name}-summery.jpg" title="Download Graph Image">
                                <span class="fa fa-download"></span></a>
                            <a class="btn grey-steel btn-sm" id="exportLink" title="Export to PDF">
                                <span class="fa fa-file-pdf-o"></span></a>
                        </div>
                    </div>
                </div>
                <div class="portlet-body">
                    <div id="response-graph-loader" class="overlay-mini" style="display: none">
                        <div class="loader-mini-wrapper">
                            <div class="loader-mini"></div>
                            <div class="loader-mini-text">Loading...</div>
                        </div>
                    </div>
                    <canvas id="canvas"></canvas>
                </div>
            </div>
        </div>

        <div class="col-md-4">
            <div class="box-header">
                <h4 class="box-title"><fmt:message key="campaign.statistics.tab.table.title"/></h4>
            </div>
            <!-- /.box-header -->
            <div class="box-body">
                <table class="table">
                    <tr style="font-weight:600">
                        <td><fmt:message key="campaign.statistics.tab.table.column.display.value.title"/></td>
                        <td><fmt:message key="campaign.statistics.tab.table.column.total.title"/></td>
                        <td align="center">%</td>
                    </tr>
                    <tbody id="voteSummeryTableBody">
                    </tbody>
                </table>
            </div>
            <!-- /.box-body -->
        </div>
    </div>

</div>