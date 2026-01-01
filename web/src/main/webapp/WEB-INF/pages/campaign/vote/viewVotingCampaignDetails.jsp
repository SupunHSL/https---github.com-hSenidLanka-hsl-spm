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
  ~ @Since 11/19/16 1:36 PM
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
  </jsp:attribute>

  <jsp:attribute name="page_level_tab_headers">
      <li>
          <a data-toggle="tab" href="#tabFailVoteResponses">Invalid Responses</a>
      </li>
      <li>
          <a data-toggle="tab" href="#tabStatistics">Statistics</a>
      </li>
  </jsp:attribute>

  <jsp:attribute name="page_level_tabs">
<jsp:include page="voteCamapignFailResponseTab.jsp"/>
          <jsp:include page="voteStatisticTab.jsp"/>
  </jsp:attribute>

  <jsp:attribute name="page_level_modals">
<jsp:include page="responseAnalyzeModal.jsp"/>
        <jsp:include page="responseAssignModal.jsp"/>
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
                } else if (refreshResponseTb == 'FAIL_RESPONSE') {
                    failVROnOperationSuccessHandler(data);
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

    /** end of tab 2 'Responses' tab scripts */

    <c:if test="${selectedCampaign.campaignType == 'VOTE'}">

    /** start of tab 5 'Campaign Fail Responses' tab scripts */

    var isFailedVRSearch;
    var failedVRDateRange;

    $(document).ready(function () {
        refreshCampaignFailVoteResponsesTable();
    });

    $('#btnRefreshFailedVR').click(function () {
        refreshCampaignFailVoteResponsesTable();
        $('#btnRefreshFailedVR').hide();
        $('#failedVRDateRange').children('span').html(DATE_PICKER_DEFAULT);
    });

    //table data refresh function
    function refreshCampaignFailVoteResponsesTable() {
        isFailedVRSearch = false;
        $('#campaign-fail-response-table').bootstrapTable('refresh', {
            method: 'get',
            url: '<c:url value="/campaign-manager/vote-campaign/fail-vote-responses/json-data/"/>' + campaignId
        });
    }

    function searchFailVoteResponsesForDateRange() {
        isFailedVRSearch = true;
        $('#campaign-fail-response-table').bootstrapTable('refresh', {
            method: 'get',
            url: '<c:url value="/campaign-manager/vote-campaign/failed-votes-search"/>?id=' + campaignId + '&daterange=' + failedVRDateRange
        });
    }

    // auto update the campaign-response-table
    function autoRefreshFailVoteResponseTable() {
        $('#campaign-fail-response-table').bootstrapTable('refresh', {silent: true});
    }

    var timerId = setInterval(autoRefreshFailVoteResponseTable, ${refreshIntervals});

    function failVROnOperationSuccessHandler(data) {
        setResultMessage(data);
        if (isFailedVRSearch) {
            searchFailVoteResponsesForDateRange();
        } else {
            refreshCampaignFailVoteResponsesTable();
        }
    }

    $(function () {
        //set date picker options
        function cb(start, end) {
            $('#failedVRDateRange span').html(start.format('MM/DD/YYYY h:mm A') + ' - ' + end.format('MM/DD/YYYY h:mm A'));
        }

        $('#failedVRDateRange').daterangepicker({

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

        //fail response tab date range reset event
        $('#failedVRDateRange').on('cancel.daterangepicker', function (ev, picker) {
            $('#failedVRDateRange').children('span').html(DATE_PICKER_DEFAULT);
            $('#btnRefreshFailedVR').hide();
            refreshCampaignFailVoteResponsesTable();
        });
    });
    //fail response tab date range pick event
    $('#failedVRDateRange').on('apply.daterangepicker', function (ev, picker) {
        $('#failedVRDateRange').val(picker.startDate.format('MM/DD/YYYY h:mm A') + ' - '
        + picker.endDate.format('MM/DD/YYYY h:mm A'));

        var pickerValue = $('#failedVRDateRange').children('span').html();
        if (pickerValue != DATE_PICKER_DEFAULT) {
            failedVRDateRange = pickerValue;
        }
        $('#btnRefreshFailedVR').show();
        searchFailVoteResponsesForDateRange();
    });

    //fail voteresponse table delete button click event
    window.failedVResponseActionOperateEvents = {
        'click .delete-fail-vote-response': function (e, value, row, index) {
            //console.log(value, row, index);
            refreshResponseTb = 'FAIL_RESPONSE';
            $('#responseWarningModal').modal('show');
            responseId = row.id;
        }, 'click .assign-fail-vote-response': function (e, value, row, index) {
            //console.log(value, row, index);
            $('#assignInvalidVotesModal').modal('show');
            $('#btnMarkVote2').hide();
            responseId = row.id;
            $('#assignModalResponse').html(row.response);
            $('#assignModalMsisdn').html(row.phoneNumber);
        }, 'click .analyze-fail-vote-response': function (e, value, row, index) {
            //console.log(value, row, index);
            $('#analyzeInvalidVotesModal').modal('show');
            $('#analyzeModalResponse').html(row.response);
            $('#analyzeModalMsisdn').html(row.phoneNumber);
            responseId = row.id;
            analyzeInvalidVotesForResponse();
        }
    };

    function analyzeInvalidVotesForResponse() {
        $('#analyzeTitle').html('Analyzing');
        $('#btnMarkVote1').hide();
        $('#analyzeResponseProgressBar').show();
        $('#sectionVoteSuggestions').hide();
        $.get('<c:url value="/campaign-manager/vote-campaign/analyze/invalid-votes/"/>' +
        campaignId + '?responseId=' + responseId, function (data, status) {
            $('#analyzeTitle').html('Analyzed Result');
            if (data.rows.length == 0) {
                $('#spanMatches').html('No matches found');
            } else {
                $('#spanMatches').html('Matches found');
            }

            $('#voteSuggestions').html('');
            $.each(data.rows, function (index, element) {
                var responseId = element.responseId;
                var responseText = element.responseMsg;
                var msisdn = element.msisdn;

                $.each(element.voteOptions, function (index, innerElement) {
                    var voteId = innerElement.id;
                    var op = innerElement.voteOption;
                    var displayValue = innerElement.displayValue;
                    var description = innerElement.description;
                    $('#voteSuggestions').append('<tr> <td><input type="radio" value="' +
                    responseId + '_' + voteId + '" class=form-control" name="voteOps"></td><td>' + op +
                    '</td> <td>' + displayValue + '</td><td>' + description + '</td> </tr>');
                });
            });

            $('#analyzeResponseProgressBar').hide();
            $('#sectionVoteSuggestions').slideDown();
        });
    }

    $('#voteSuggestions').on('change', '[name=voteOps]', function () {
        $('#btnMarkVote1').show();
    });

    $('#btnMarkVote1').click(function () {
        var selected = $('input[name=voteOps]:checked').val();
        if (selected) {
            sendResponseVoteAssignRequest(selected);
            $('#analyzeInvalidVotesModal').modal('hide');
        }
    });

    $('#selAssignVote').change(function () {
        if ($(this).val() == 'select') {
            $('#btnMarkVote2').hide();
        } else {
            $('#btnMarkVote2').fadeIn(100);
        }
    });

    $('#btnMarkVote2').click(function () {
        var selected = $('#selAssignVote').val();
        if (selected) {
            var responseVoteString = responseId + '_' + selected;
            sendResponseVoteAssignRequest(responseVoteString);
            $('#assignInvalidVotesModal').modal('hide');
        }
    });

    function sendResponseVoteAssignRequest(post_data) {
        $('.loading').show();
        $.post('<c:url value="/campaign-manager/vote-campaign/assign/"/>' + campaignId,
                {
                    data: post_data
                },
                function (data, status) {
                    failVROnOperationSuccessHandler(data);
                    responseOnDeleteSuccessHandler();
                    $('.loading').hide();
                });
    }

    //set selected-response table actions
    function failedVResponseActionOperateFormatter(value, row, index) {
        return [
            '<a class="analyze-fail-vote-response btn btn-xs btn-default" href="javascript:void(0)" title="Find Matches" >',
            '<i class="glyphicon glyphicon-flash"></i> ',
            '</a>&nbsp;&nbsp;',
            '<a class="assign-fail-vote-response btn btn-xs btn-default" href="javascript:void(0)" title="Assign" >',
            '<i class="glyphicon glyphicon-log-in"></i> ',
            '</a>&nbsp;&nbsp;',
            '<a class="delete-fail-vote-response btn btn-xs btn-default" href="javascript:void(0)" title="Remove" >',
            '<i class="glyphicon glyphicon-trash"></i> ',
            '</a>'
        ].join('');
    }

    $('#btnAnalyzeAll').click(function () {
        $('#analyzeAllResponseProgressBar').show();
        analyzeInvalidResponsesOfCamp(1, 10, true);
    });

    function analyzeInvalidResponsesOfCamp(offset, limit, is_init) {
        if (!is_init) {
            $('#analyzeAllResponsePaginationProgressBar').show();
        }
        $.get('<c:url value="/campaign-manager/vote-campaign/analyze/invalid-votes/"/>' +
        campaignId + '?offset=' + offset + '&limit=' + limit, function (data, status) {
            if (data.rows.length == 0) {
                $('#spanAllMatches').html('No matches found');
            } else {
                $('#spanAllMatches').html('Matches found');
            }

            $('#analyzeAllResponseProgressBar').hide();
            $('#failVoteResponsesTableDiv').hide();
            $('#failAnalyticalResultDiv').show();

            $('#results').html('');

            $('#results').append('<li class="list-group-item"><div class="row"><div class="col-md-2 pad-10"><strong>' +
            'MSISDN</strong></div><div class="col-md-4 pad-10"><strong>Response</strong></div><div class="col-md-6 pad-10">' +
            '<strong>Suggestions</strong></div> </div> </li>');

            $.each(data.rows, function (index, element) {
                var responseId = element.responseId;
                var responseText = element.responseMsg;
                var msisdn = element.msisdn;

                var innerHTML = '';

                innerHTML = innerHTML + '<li class="list-group-item"><div class="row"><div class="col-md-2 pad-10">' +
                msisdn + '</div><div class="col-md-4 pad-10">' + responseText + '</div><div class="col-md-6">' +
                '<input type="hidden" class="response-selector" value="' + responseId + '"/>';

                $.each(element.voteOptions, function (index, innerElement) {
                    var voteId = innerElement.id;
                    var op = innerElement.voteOption;
                    var displayValue = innerElement.displayValue;
                    var description = innerElement.description;
                    innerHTML = innerHTML + '<div class="radio"> <label><input type="radio" name="vop' +
                    responseId + '" class="voteRadios" value="' + voteId + '">' + op + '</label> </div>';
                });

                innerHTML = innerHTML + '</div> </div> </li>';
                $('#results').append(innerHTML);
            });

            if (!is_init) {
                $('#analyzeAllResponsePaginationProgressBar').hide();
            }
            $('#failedAnalyzedResultPaginationList').html('');
            var noOfPages = parsedData.total / 10;
            if (parsedData.total % 10 > 0) {
                noOfPages = noOfPages + 1;
            }
            for (i = 1; i <= noOfPages; i++) {
                $('#failedAnalyzedResultPaginationList').append('<li><a class="analytic-page" href="javascript:void(0)">' + i + '</a></li>');
            }

            $('#analyzeResponseProgressBar').hide();
            $('#sectionVoteSuggestions').slideDown();
        });
    }

    $('#btnAssignSelected').click(function () {
        assignSelectedVoteOptions();
    });

    function assignSelectedVoteOptions() {
        var responseVotes = '';
        var selectedCount = 0;
        $('.response-selector').each(function (i, obj) {
            var responseId = $(this).val();
            var selected = $(this).parent('div').children('div').children().children('input[name=vop' + responseId + ']:checked').val();
            if (!selected) {
                //
            } else {
                selectedCount++;
                responseVotes = responseVotes + responseId + '_' + selected + ',';
            }
        });

        if (selectedCount > 0) {
            $.post('<c:url value="/campaign-manager/vote-campaign/assign/"/>' + campaignId,
                    {
                        data: responseVotes
                    },
                    function (data, status) {
                        $('#failVoteResponsesTableDiv').show();
                        $('#failAnalyticalResultDiv').hide();
                        failVROnOperationSuccessHandler(data);
                        responseOnDeleteSuccessHandler();
                    });
        }
    }

    $('.pagination').on('click', '.analytic-page', function () {
        var page_no = $(this).html();
        var max_bound = page_no * 10;
        var min_bound = max_bound - 9;
        analyzeInvalidResponsesOfCamp(min_bound, max_bound, false);
    });

    $('#results').on('change', '.voteRadios', function () {
        $('#btnAssignSelected').show();
    });

    $('#btnFailAnalyticalResultBack').click(function () {
        $('#failVoteResponsesTableDiv').fadeIn(100);
        $('#failAnalyticalResultDiv').hide();
    });

    /** end of tab 5 'Campaign Fail Responses' tab scripts */

    /** start of tab 6 'Campaign Statistics' tab scripts */

    var barChartData;
    var ctx;

    var isChartLoaded = false;

    $('a[data-toggle="tab"]').on('shown.bs.tab', function (e) {
        var target = $(e.target).attr("href");
        if (target == '#tabStatistics') {
            loadChartAndTable();
        }
    });

    function loadChartAndTable() {

        var voteOptions = new Array();
        var voteDisplayValues = new Array();
        var votes = new Array();
        $.get('<c:url value="/campaign-manager/vote-campaign/votes/"/>' + campaignId, function (data, status) {
            var maxVotes = 0;
            var totalVotes = 0;
            $.each(data, function (index, element) {
                voteOptions.push(element.voteOption);
                voteDisplayValues.push(element.displayValue);
                votes.push(element.votes);
                totalVotes = totalVotes + element.votes;

                if (maxVotes < element.votes) {
                    maxVotes = element.votes;
                }

            });

            $('#voteSummeryTableBody').html('');

            var colorArray = new Array();

            for (i = 0; i < votes.length; i++) {
                var percentage;
                if (totalVotes == 0) {
                    percentage = 0;
                } else {
                    percentage = Math.round(votes[i] * 100 / totalVotes);
                }

                if (votes[i] == maxVotes) {
                    colorArray.push('red');
                    $('#voteSummeryTableBody').append('<tr><td>' + voteDisplayValues[i] + '</td>' +
                    '<td>' + votes[i] + '</td><td><span class="badge bg-stat-highlight">' + percentage +
                    '%</span></td></tr>');
                } else {
                    colorArray.push('silver');
                    $('#voteSummeryTableBody').append('<tr><td>' + voteDisplayValues[i] + '</td>' +
                    '<td>' + votes[i] + '</td><td><span class="badge bg-stat">' + percentage +
                    '%</span></td></tr>');
                }
            }
            $('#voteSummeryTableBody').append('<tr style="font-weight:600"><td>Total</td><td>' + totalVotes +
            '</td><td></td></tr>');

            if (!isChartLoaded) {
                createChart(colorArray, voteDisplayValues, votes);
                isChartLoaded = true;
            } else {
                refreshChart(colorArray, votes);
            }
        });
    }

    function createChart(colorArray, label, dataArray) {
        barChartData = {
            labels: label,
            datasets: [{
                label: 'Votes for option',
                backgroundColor: colorArray,
                data: dataArray
            }]
        };

        ctx = document.getElementById("canvas").getContext("2d");
        window.barChartVotes = new Chart(ctx, {
            type: 'bar',
            data: barChartData,
            options: {
                title: {
                    display: false,
                    text: "Responses for Options"
                },
                tooltips: {
                    mode: 'label'
                },
                responsive: true,
                scales: {
                    xAxes: [{
                        gridLines: {
                            color: "rgba(240, 240, 240, 0)"
                        },
                        stacked: true,
                        scaleLabel: {
                            display: true,
                            labelString: 'Vote Option'
                        }
                    }],
                    yAxes: [{
                        gridLines: {
                            color: "rgba(240, 240, 240, 0)"
                        },
                        stacked: true,
                        ticks: {
                            beginAtZero: true
                        },
                        stacked: true,
                        scaleLabel: {
                            display: true,
                            labelString: 'Number of Votes'
                        }
                    }]
                }
            }
        });
    }

    function refreshChart(colorArray, votes) {
        barChartData.datasets[0].backgroundColor = colorArray;
        barChartData.datasets[0].data = votes;
        window.barChartVotes.update();
    }

    $('#refreshLink').click(function () {
        loadChartAndTable();
    });

    $('#exportLink').click(function () {
        var URL = '<c:url value="/reporting-manager/votes/"/>' + campaignId;
        window.open(URL, '_blank');
    });

    function download() {
        var canvas = document.getElementById("canvas");
        var dt = canvas.toDataURL('image/jpeg');
        this.href = dt;
    }
    ;
    var downloadLnk = document.getElementById("downloadLnk");
    downloadLnk.addEventListener('click', download, false);

    $('#btnDownloadGraph').click(function () {
        downloadLnk.click();
    });
    /** end of tab 6 'Campaign Statistics' tab scripts */
    </c:if>

    function downloadReport(type) {
        var dateRange = document.getElementById('daterange').value;
        var URL = '<c:url value="/reporting-manager/campaignReport/"/>' + type +
                '/' + campaignId + '?dateRange=' + dateRange;
        window.open(URL, '_blank');
    }
</script>
  </jsp:attribute>

</t:campaignDetailsWrapper>