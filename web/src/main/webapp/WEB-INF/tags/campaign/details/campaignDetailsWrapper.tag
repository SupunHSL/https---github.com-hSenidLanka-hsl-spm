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
  ~ @Since 11/21/16 12:01 PM
  --%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="hms" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="C" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<%@ attribute name="page_level_css" fragment="true" required="true" %>
<%@ attribute name="page_level_js" fragment="true" required="true" %>
<%@ attribute name="page_level_tab_headers" fragment="true" required="true" %>
<%@ attribute name="page_level_tabs" fragment="true" required="true" %>
<%@ attribute name="page_level_modals" fragment="true" required="true" %>
<%@ attribute name="page_level_inline_js" fragment="true" required="true" %>

<hms:twrapper>
    <jsp:attribute name="set_manu_active_item">
        <c:set var="active_m_item" scope="request" value="${MENU_ITEM_CAMPAIGN_MANAGER}"/>
    </jsp:attribute>

   <jsp:attribute name="css_file_includes">
        <link href="<c:url value="/css/bootstrap-table.css" />" rel="stylesheet">
       <link href="<c:url value="/css/daterangepicker.css" />" rel="stylesheet">
       <jsp:invoke fragment="page_level_css"/>
    </jsp:attribute>

    <jsp:attribute name="js_file_includes">
        <script src="<c:url value="/js/jquery.form.js" />"></script>
        <script src="<c:url value="/js/jquery-ui.min.js" />"></script>
        <script src="<c:url value="/js/moment.min.js" />"></script>
        <script src="<c:url value="/js/daterangepicker.js" />"></script>
        <script src="<c:url value="/js/bootstrap-table.js" />"></script>
        <script src="<c:url value="/js/Chart.min.js"/>"></script>
        <jsp:invoke fragment="page_level_js"/>
    </jsp:attribute>

    <jsp:attribute name="page_heading">
        <h3 class="page-title">
                ${selectedCampaign.name} <fmt:message key="campaign.details.page.title.part"/>
            <small>View statistics & Manage Campaign</small>
        </h3>

        <input type="hidden" id="campaignId" value="${selectedCampaign.id}"/>

      <ul class="nav nav-tabs">
          <li class="active">
              <a data-toggle="tab" href="#tabSummery">
                  <fmt:message key="campaign.details.page.summary.tab.title"/>
              </a>
          </li>
          <li>
              <a data-toggle="tab" href="#tabCampStatistics">
                  Statistics
              </a>
          </li>
          <li>
              <a data-toggle="tab" href="#tabResponses">
                  <fmt:message key="campaign.details.page.responses.tab.title"/>
                  &nbsp;&nbsp;<span class="badge badge-success">${responseCount}</span>
              </a>
          </li>
          <jsp:invoke fragment="page_level_tab_headers"/>
          <li>
              <a data-toggle="tab" href="#tabBlackList">
                  <fmt:message key="campaign.details.page.blacklist.tab.title"/>
              </a>
          </li>
      </ul>
    </jsp:attribute>
    <jsp:attribute name="page_body">

      <div class="tab-content">
          <jsp:include page="/WEB-INF/pages/campaign/campaignSummeryTab.jsp"/>
          <jsp:include page="/WEB-INF/pages/campaign/campaignStatisticTab.jsp"/>
          <jsp:include page="/WEB-INF/pages/campaign/campaignResponsesTab.jsp"/>

          <jsp:invoke fragment="page_level_tabs"/>

          <jsp:include page="/WEB-INF/pages/campaign/campaignBlackListTab.jsp"/>
      </div>


    </jsp:attribute>

    <jsp:attribute name="after_page_body">
        <jsp:include page="/WEB-INF/pages/campaign/campaignResponseDeleteWarningModal.jsp"/>
        <jsp:include page="/WEB-INF/pages/campaign/blacklistDeleteConfirmModal.jsp"/>
        <jsp:include page="/WEB-INF/pages/campaign/addBlackListUserModal.jsp"/>
        <jsp:include page="/WEB-INF/pages/campaign/editBlackListUserModal.jsp"/>
        <jsp:include page="/WEB-INF/pages/confirmModal.jsp"/>
        <jsp:include page="/WEB-INF/pages/alertModal.jsp"/>

        <jsp:invoke fragment="page_level_modals"/>
    </jsp:attribute>

    <jsp:attribute name="js_inline">

            <script type="text/javascript">
                var campaignId;

                const DATE_PICKER_DEFAULT = 'Filter by date range';

                Chart.defaults.global.defaultFontFamily = '"Open Sans",sans-serif';
                Chart.defaults.global.tooltips.backgroundColor = 'rgba(0,0,0,0.6)';
                Chart.defaults.global.tooltips.cornerRadius = 0;
                Chart.defaults.global.tooltips.bodySpacing = 5;
                Chart.defaults.global.tooltips.caretSize = 0;
                Chart.defaults.global.tooltips.xPadding = 10;
                Chart.defaults.global.legend.position = 'bottom';
                Chart.defaults.global.legend.fullWidth = true;

                $(document).ready(function () {
                    campaignId = $('#campaignId').val();
                    refreshCampaignBlacklistTable();
                });

                /** tab 3 'Statistics' tab ***COMMON*** scripts */

                $('a[data-toggle="tab"]').on('shown.bs.tab', function (e) {
                    var target = $(e.target).attr("href");
                    if (target == '#tabCampStatistics') {
                        displayDailyResponseChart();
                    }
                });

                function displayDailyResponseChart() {
                    $('#response-graph-loader').show();
                    $.get('<c:url value="/campaign-manager/daily-responses/"/>' + campaignId, function (data, status) {
                        var dates = new Array();
                        var counts = new Array();

                        $.each(data, function (index, element) {
                            dates.push(element.date);
                            counts.push(element.count);
                        });

                        var dataset = {
                            label: "Total Responses",
                            backgroundColor: "rgba(255, 255, 255, 0)",
                            borderColor: 'rgba(128, 221, 215, 1)',
                            borderWidth: 1,
                            pointRadius: 4,
                            pointBorderColor: "rgba(250, 250, 250, 1)",
                            pointBackgroundColor: 'rgba(128, 221, 215, 1)',
                            pointHoverRadius: 6,
                            pointBorderWidth: 1,
                            pointHoverBorderWidth: 5,
                            pointHoverBorderColor: "rgba(240, 240, 240, 1)",
                            hoverBorderColor: "",
                            data: counts
                        };

                        var datasets = new Array();
                        datasets.push(dataset);

                        var chartData = {
                            labels: dates,
                            datasets: datasets
                        };

                        var options = {
                            legend: {
                                display: true,
                                labels: {
                                    fontSize: 13,
                                    generateLabels: function (chart) {
                                        labels = Chart.defaults.global.legend.labels.generateLabels(chart);
                                        for (var index = 0; index < labels.length; ++index) {
                                            labels[index].fillStyle = labels[index].strokeStyle;
                                        }

                                        return labels;
                                    }

                                }
                            },
                            title: {
                                display: false,
                                text: "Responses"
                            },
                            tooltips: {
                                mode: 'label'
                            },
                            responsive: true,
                            scales: {
                                xAxes: [{
                                    gridLines: {
                                        color: "rgba(255, 255, 255, 0)"
                                    },
                                    scaleLabel: {
                                        display: true,
                                        labelString: 'Date'
                                    }
                                }],
                                yAxes: [{
                                    gridLines: {
                                        color: "rgba(240, 240, 240, 0)"
                                    },
                                    ticks: {
                                        beginAtZero: true,
                                        suggestedMin: 1,
                                        suggestedMax: 5
                                    }
                                }]
                            }/*,
                             maintainAspectRatio: false*/
                        };

                        $('#response-graph-loader').hide();
                        var ctx = document.getElementById("canvas-stat").getContext("2d");
                        window.campaignTrafficChart = new Chart(ctx, {
                            type: 'line',
                            data: chartData,
                            options: options
                        });
                    });
                }

                /** end of tab 3 'Statistics' tab ***COMMON*** scripts */

                /** tab 2 'Responses' tab ***COMMON*** scripts */

                $(function () {
                    //set date picker options
                    function cb(start, end) {
                        $('#daterange span').html(start.format('MM/DD/YYYY h:mm A') + ' - ' + end.format('MM/DD/YYYY h:mm A'));
                    }

                    $('#daterange').daterangepicker({

                        autoUpdateInput: false,
                        "linkedCalendars": false,
                        "showDropdowns": true,
                        "timePicker": true,
                        "opens": "left",
                        locale: {
                            cancelLabel: 'Clear'
                        },

                        ranges: {
                            'This Hour': [moment().startOf('hour'), moment().endOf("hour")],
                            'Today': [moment().startOf('day'), moment().endOf('day')],
                            'Since Yesterday': [moment().startOf('day').subtract(1, 'days'), moment().endOf('day')],
                            'Last 7 Days': [moment().startOf('day').subtract(6, 'days'), moment().endOf('day')],
                            'Last 30 Days': [moment().startOf('day').subtract(29, 'days'), moment().endOf('day')],
                            'This Month': [moment().startOf('month'), moment().endOf('month')],
                            'Last Month': [moment().subtract(1, 'month').startOf('month'), moment().subtract(1, 'month').endOf('month')]
                        }
                    }, cb);

                    //date range reset event
                    $('#daterange').on('cancel.daterangepicker', function (ev, picker) {
                        $('#daterange').children('span').html(DATE_PICKER_DEFAULT);
                        $('#btnRefresh').hide();
                        refreshCampaignResponseTable();
                    });

                });

                //set response table actions
                function actionOperateFormatter(value, row, index) {
                    return [
                        '<a class="delete-response btn btn-xs btn-default" href="javascript:void(0)" title="Delete">',
                        '<i class="glyphicon glyphicon-trash"></i> ',
                        '</a>'
                    ].join('');
                }

                // auto update the campaign-response-table
                function autoRefreshCampaignResponseTable() {
                    $('#campaign-response-table').bootstrapTable('refresh', {fnt: true});
                }

                var timerId = setInterval(autoRefreshCampaignResponseTable, ${refreshIntervals});

                function downloadReport(type) {
                    var dateRange = document.getElementById('daterange').value;

                    if (dateRange === undefined) {
                        //toastr.warning('Please select a date range');
                        showAlert('Warning!', 'You have not select a date range');
                    } else {
                        var URL = '<c:url value="/reporting-manager/campaignReport/"/>' + type +
                                '/' + campaignId + '?dateRange=' + dateRange;
                        window.open(URL, '_blank');
                    }
                }

                /** end of tab 2 'Responses' tab ***COMMON*** scripts */

                /** 'Blacklist' tab scripts */

                function refreshCampaignBlacklistTable() {
                    $('#campaign-blacklist-table').bootstrapTable('refresh', {
                        method: 'get',
                        url: '<c:url value="/campaign-manager/blacklist/get-all/json-data/"/>' + campaignId
                    });
                }

                //set product table actions
                function blacklistTableActionOperateFormatter(value, row, index) {

                    return [
                        '<a class="edit-blacklist btn btn-xs btn-default" href="javascript:void(0)" title="Edit">',
                        '<i class="glyphicon glyphicon-edit"></i> ',
                        '</a>&nbsp&nbsp',
                        '<a class="delete-blacklist btn btn-xs btn-default" href="javascript:void(0)" title="Remove">',
                        '<i class="glyphicon glyphicon-trash"></i> ',
                        '</a>'
                    ].join('');
                }

                var blacklistId;

                window.blacklistTableActionOperateEvents = {
                    'click .edit-blacklist': function (e, value, row, index) {
                        //console.log(value, row, index);
                        $('#editBlacklistedUser').modal('show');

                        $('#idEdit').val(row.id);
                        $('#msisdnEdit').val(row.msisdn);
                        $('#remarksEdit').val(row.remark);
                    },
                    'click .delete-blacklist': function (e, value, row, index) {
                        //console.log(value, row, index);
                        blacklistId = row.id;
                        showConfirmBox('Confirm remove blacklist',
                                'This action will remove blacklist user',
                                '<c:url value="/campaign-manager/blacklist/delete/"/>' + blacklistId,
                                'Delete',
                                onDeleteConfirmBlacklist,
                                null
                        );
                    }
                };

                function preSubmitFormAddBlacklist(formData, jqForm, options) {
                    showLoading();
                }

                function postSubmitFormAddBlacklist(responseText, statusText, xhr, $form) {
                    setResultMessage(responseText);
                    refreshCampaignBlacklistTable();
                    $('#addBlacklistedUserModal').modal('hide');
                    hideLoading();
                }

                var optionsFormAddBlacklist = {
                    beforeSubmit: preSubmitFormAddBlacklist,  // pre-submit callback
                    success: postSubmitFormAddBlacklist,  // post-submit callback
                    clearForm: true,        // clear all form fields after successful submit
                    resetForm: true        // reset the form after successful submit
                };

                $('#formAddBlacklist').ajaxForm(optionsFormAddBlacklist);

                function preSubmitFormUpdateBlacklist(formData, jqForm, options) {
                    showLoading();
                }

                function postSubmitFormUpdateBlacklist(responseText, statusText, xhr, $form) {
                    setResultMessage(responseText);
                    refreshCampaignBlacklistTable();
                    $('#editBlacklistedUser').modal('hide');
                    hideLoading();
                }

                var optionsFormUpdateBlacklist = {
                    beforeSubmit: preSubmitFormUpdateBlacklist,  // pre-submit callback
                    success: postSubmitFormUpdateBlacklist,  // post-submit callback
                    clearForm: true,        // clear all form fields after successful submit
                    resetForm: true        // reset the form after successful submit
                };

                $('#formEditBlacklist').ajaxForm(optionsFormUpdateBlacklist);

                function onDeleteConfirmBlacklist() {
                    refreshCampaignBlacklistTable();
                }

                /** end of 'Blacklist' tab scripts */

            </script>

        <jsp:invoke fragment="page_level_inline_js"/>

    </jsp:attribute>

</hms:twrapper>
