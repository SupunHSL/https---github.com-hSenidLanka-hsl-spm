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
  ~ @Since 11/19/16 10:17 AM
  --%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags/campaign/details" %>
<%@ taglib prefix="security" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="C" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<t:campaignDetailsWrapper>

  <jsp:attribute name="page_level_css">

  </jsp:attribute>

  <jsp:attribute name="page_level_js">
      <script src="<c:url value="/js/lodash.min.js"/>"></script>
  </jsp:attribute>

  <jsp:attribute name="page_level_tab_headers">
<li>
    <a data-toggle="tab" href="#tabSelectedResponses">
        <fmt:message key="campaign.details.page.selected.tab.title"/>
    </a>
</li>
  </jsp:attribute>

  <jsp:attribute name="page_level_tabs">
<jsp:include page="campaignSelectedResponsesTab.jsp"/>
  </jsp:attribute>

  <jsp:attribute name="page_level_modals">

  </jsp:attribute>

  <jsp:attribute name="page_level_inline_js">
<script type="text/javascript">

    /** tab 2 'Responses' tab scripts */
    var dateRange;
    var isSearch;
    var campaignId;
    var responseId;
    var refreshResponseTb;
    var selections = [];

    $(document).ready(function () {
        campaignId = $('#campaignId').val();

        refreshCampaignResponseTable();

        $('#btnRefresh').click(function () {
            refreshCampaignResponseTable();
            $('#btnRefresh').hide();
            $('#daterange').children('span').html(DATE_PICKER_DEFAULT);
        });

        //response delete confirm button click event
        $('#btnResponseDeleteConfirm').click(function () {
            showLoading();
            $.get('<c:url value="/campaign-manager/remove/"/>' + campaignId + '/' + responseId + '/', function (data, status) {
                $('#responseWarningModal').modal('hide');
                if (refreshResponseTb == 'SUCCESS_RESPONSE') {
                    setResultMessage(data);
                    responseOnDeleteSuccessHandler();
                } else if (refreshResponseTb == 'SELECTED_RESPONSE') {
                    selectedOnDeleteSuccessHandler(data);
                }
                hideLoading();
            });
        });

        //response table delete button click event
        window.actionOperateEvents = {
            'click .delete-response': function (e, value, row, index) {
                //console.log(value, row, index);
                refreshResponseTb = 'SUCCESS_RESPONSE';
                $('#responseWarningModal').modal('show');

                responseId = row.id;
            }
        };
    });

    function responseOnDeleteSuccessHandler() {
        if (isSearch) {
            searchResponsesforDateRange();
        } else {
            refreshCampaignResponseTable();
        }
    }

    //response table data refresh function
    function refreshCampaignResponseTable() {
        isSearch = false;
        $('#campaign-response-table').bootstrapTable('refresh', {
            method: 'get',
            url: '<c:url value="/campaign-manager/responses/json-data/"/>' + campaignId
        });
    }

    //response table data search function
    function searchResponsesforDateRange() {
        isSearch = true;
        $('#campaign-response-table').bootstrapTable('refresh', {
            method: 'get',
            url: '<c:url value="/campaign-manager/search?id="/>' + campaignId + '&daterange=' + dateRange
        });
    }

    //responses tab daterange pick event
    $('#daterange').on('apply.daterangepicker', function (ev, picker) {
        $('#daterange').val(picker.startDate.format('MM/DD/YYYY h:mm A') + ' - '
        + picker.endDate.format('MM/DD/YYYY h:mm A'));

        var pickerValue = $('#daterange').children('span').html();
        if (pickerValue != DATE_PICKER_DEFAULT) {
            dateRange = pickerValue;
        }
        $('#btnRefresh').show();
        searchResponsesforDateRange();
    });

    /** following scripts are responsible for feedback campaigns **/

        //select responses from the campaign
    $('#btnSelectResponses').click(function () {
        $('.loading').show();
        $.get('<c:url value="/campaign-manager/feedback-campaign/select/"/>' + campaignId + '/' + selections + '/', function (data, status) {
            refreshTwoResponseTables();
            $('.loading').hide();
        });
        selections = [];
    });

    // maintain the state of the checkbox during refresh
    $(function () {
        $('#campaign-response-table').on('check.bs.table check-all.bs.table ' +
        'uncheck.bs.table uncheck-all.bs.table', function (e, rows) {
            var ids = $.map(!$.isArray(rows) ? [rows] : rows, function (row) {
                        return row.id;
                    }),
                    func = $.inArray(e.type, ['check', 'check-all']) > -1 ? 'union' : 'difference';
            selections = _[func](selections, ids);
        });
    });


    function getIdSelections() {
        return $.map($('#campaign-response-table').bootstrapTable('getSelections'), function (row) {
            return row.id
        });
    }

    function responseHandler(res) {
        $.each(res.rows, function (i, row) {
            row.state = $.inArray(row.id, selections) !== -1;
        });
        return res;
    }

    $('#campaign-response-table').on('load-success.bs.table', function (e, data) {
        if ($('#campaign-response-table').bootstrapTable('getOptions').totalRows == 0) {
            $('#btnSelectResponses').hide();
        } else {
            $('#btnSelectResponses').show();
        }
    });

    /** end of tab 2 'Responses' tab scripts */

    /** tab 3 'Selected List' tab scripts */

    var dateRangeSelected;
    var isSelectedSearch;

    $(document).ready(function () {

        refreshCampaignSelectedResponseTable();

        $('#btnRefreshSelectedResponse').click(function () {
            refreshCampaignSelectedResponseTable();
            $('#btnRefreshSelectedResponse').hide();
            $('#daterangeSelectedResponse').children('span').html(DATE_PICKER_DEFAULT);
        });

        // remove all from selected list
        $('#btnDeselectAllResponses').click(function () {
            $('.loading').show();
            $('#btnDeselectAllResponses').hide();
            $.get('<c:url value="/campaign-manager/feedback-campaign/deselect_all/"/>' + campaignId + '/', function (data, status) {
                refreshTwoResponseTables();
                $('.loading').hide();
                $(this).hide();
            });
        });

        //selected response table delete button click event
        window.SelectedResponseActionOperateEvents = {
            'click .delete-selected-response': function (e, value, row, index) {
                //console.log(value, row, index);
                refreshResponseTb = 'SELECTED_RESPONSE';
                $('#responseWarningModal').modal('show');
                responseId = row.id;
            },
            'click .deselect-response': function (e, value, row, index) {
                //console.log(value, row, index);
                responseId = row.id;
                removeFromSelected();
            }
        };
    });

    // remove a response from the selected-response table
    function removeFromSelected() {
        $('.loading').show();
        $.get('<c:url value="/campaign-manager/feedback-campaign/deselect/"/>' + campaignId + '/' + responseId + '/', function (data, status) {
            refreshTwoResponseTables();
            $('.loading').hide();
        });
    }

    function refreshCampaignSelectedResponseTable() {
        isSelectedSearch = false;
        $('#campaign-selected-response-table').bootstrapTable('refresh', {
            method: 'get',
            url: '<c:url value="/campaign-manager/feedback-campaign/selected_responses/json-data/"/>' + campaignId
        });
    }

    function searchSelectedResponsesforDateRange() {
        isSelectedSearch = true;
        $('#campaign-selected-response-table').bootstrapTable('refresh', {
            method: 'get',
            url: '<c:url value="/campaign-manager/feedback-campaign/search_selected?id="/>' + campaignId + '&daterange=' + dateRangeSelected
        });
    }

    $('#campaign-selected-response-table').on('load-success.bs.table', function (e, data) {
        if ($('#campaign-selected-response-table').bootstrapTable('getOptions').totalRows == 0) {
            $('#btnDeselectAllResponses').hide();
        } else {
            $('#btnDeselectAllResponses').show();
        }
    });

    function refreshTwoResponseTables() {
        if (isSelectedSearch) {
            searchSelectedResponsesforDateRange();
        } else {
            refreshCampaignSelectedResponseTable();
        }
        if (isSearch) {
            searchResponsesforDateRange();
        } else {
            refreshCampaignResponseTable();
        }
    }

    function selectedOnDeleteSuccessHandler(data) {
        setResultMessage(data);
        if (isSelectedSearch) {
            searchSelectedResponsesforDateRange();
        } else {
            refreshCampaignSelectedResponseTable();
        }
    }

    $(function () {
        //set date picker options
        function cb(start, end) {
            $('#daterangeSelectedResponse span').html(start.format('MM/DD/YYYY h:mm A') + ' - ' + end.format('MM/DD/YYYY h:mm A'));
        }

        $('#daterangeSelectedResponse').daterangepicker({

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

        //selectedlist tab daterange pick event
        $('#daterangeSelectedResponse').on('apply.daterangepicker', function (ev, picker) {
            $('#daterangeSelectedResponse').val(picker.startDate.format('MM/DD/YYYY h:mm A') + ' - '
            + picker.endDate.format('MM/DD/YYYY h:mm A'));

            var pickerValue = $('#daterangeSelectedResponse').children('span').html();
            if (pickerValue != DATE_PICKER_DEFAULT) {
                dateRangeSelected = pickerValue;
            }
            $('#btnRefreshSelectedResponse').show();
            searchSelectedResponsesforDateRange();
        });

        //date range reset event
        $('#daterangeSelectedResponse').on('cancel.daterangepicker', function (ev, picker) {
            $('#daterangeSelectedResponse').children('span').html(DATE_PICKER_DEFAULT);
            $('#btnRefreshSelectedResponse').hide();
            refreshCampaignSelectedResponseTable();
        });
    });
    //set selected-response table actions
    function SelectedResponseActionOperateFormatter(value, row, index) {
        return [
            '<a class="deselect-response btn btn-xs btn-default" href="javascript:void(0)" title="Remove" >',
            '<i class="glyphicon glyphicon-remove"></i> ',
            '</a>',
            '<a class="delete-selected-response btn btn-xs btn-default" href="javascript:void(0)" title="Delete">',
            '<i class="glyphicon glyphicon-trash"></i> ',
            '</a>'
        ].join('');
    }
    /** end of 'Selected List' tab scripts */

    function downloadReport(type) {
        var dateRange = document.getElementById('daterange').value;
        var URL = '<c:url value="/reporting-manager/campaignReport/"/>' + type +
                '/' + campaignId + '?dateRange=' + dateRange;
        window.open(URL, '_blank');
    }
</script>
  </jsp:attribute>
</t:campaignDetailsWrapper>