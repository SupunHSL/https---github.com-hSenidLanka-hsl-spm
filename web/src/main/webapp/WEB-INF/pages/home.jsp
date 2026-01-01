<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<t:twrapper>
    <jsp:attribute name="set_manu_active_item">
        <c:set var="active_m_item" scope="request" value="${MENU_ITEM_DASHBOARD}"/>
        <c:set var="show_notifications" scope="request" value="true"/>
    </jsp:attribute>

    <jsp:attribute name="js_file_includes">
        <script src="<c:url value="/js/Chart.min.js"/>"></script>
    </jsp:attribute>

    <jsp:attribute name="page_heading">
        <h3 class="page-title">
            Dashboard
            <small>dashboard & statistics</small>
        </h3>
        <div class="page-bar">
            <ul class="page-breadcrumb">
                <li>
                    <i class="fa fa-home"></i>
                    <a href="<c:url value="/home"/>">Home</a>
                    <i class="fa fa-angle-right"></i>
                </li>
                <li>
                    <a href="<c:url value="/home"/>">Dashboard</a>
                </li>
            </ul>
            <div class="page-toolbar">
                <!--<div id="dashboard-report-range" class="pull-right tooltips btn btn-fit-height grey-salt" data-placement="top" data-original-title="Change dashboard date range">
                    <i class="icon-calendar"></i>&nbsp; <span class="thin uppercase visible-lg-inline-block"></span>&nbsp; <i class="fa fa-angle-down"></i>
                </div>-->
            </div>
        </div>
    </jsp:attribute>
    <jsp:attribute name="page_body">

        <div class="row">
            <div class="col-lg-4 col-md-4 col-sm-6 col-xs-12 margin-bottom-10">
                <div class="dashboard-stat blue-madison">
                    <div class="visual">
                        <i class="fa fa-wpforms fa-icon-medium"></i>
                    </div>
                    <div class="details">
                        <div class="number">
                            0<%--TODO: Fetch from database and display--%>
                        </div>
                        <div class="desc">
                            Active Campaigns
                        </div>
                    </div>
                    <a class="more" href="<c:url value="/campaign-manager/"/>">
                        View more <i class="m-icon-swapright m-icon-white"></i>
                    </a>
                </div>
            </div>
            <div class="col-lg-4 col-md-4 col-sm-6 col-xs-12">
                <div class="dashboard-stat red-intense">
                    <div class="visual">
                        <i class="fa fa-bars"></i>
                    </div>
                    <div class="details">
                        <div class="number">
                            0<%--TODO: Fetch from database and display--%>
                        </div>
                        <div class="desc">
                            Active USSD Voting Promos
                        </div>
                    </div>
                    <a class="more" href="<c:url value="/promo-manager/"/>">
                        View more <i class="m-icon-swapright m-icon-white"></i>
                    </a>
                </div>
            </div>
            <div class="col-lg-4 col-md-4 col-sm-6 col-xs-12">
                <div class="dashboard-stat green-haze">
                    <div class="visual">
                        <i class="fa fa-group fa-icon-medium"></i>
                    </div>
                    <div class="details">
                        <div class="number">
                            0<%--TODO: Fetch from database and display--%>
                        </div>
                        <div class="desc">
                            Total Responses
                        </div>
                    </div>
                    <a class="more" href="<c:url value="/campaign-manager/"/>">
                        View more <i class="m-icon-swapright m-icon-white"></i>
                    </a>
                </div>
            </div>
        </div>

        <div class="row">


            <div class="col-md-8">
                <div class="portlet solid bordered grey-cararra">
                    <div class="portlet-title">
                        <div class="caption">
                            <i class="fa fa-bar-chart-o"></i>Trending campaigns in this week
                        </div>
                        <div class="actions">
                            <div class="btn-group" data-toggle="buttons">
                                <label class="btn grey-steel btn-sm active">
                                    <input name="ct-options" class="toggle" value="ct-option1" id="ct-option1" type="radio">Top 5</label>
                                <label class="btn grey-steel btn-sm">
                                    <input name="ct-options" class="toggle" value="ct-option2" id="ct-option2" type="radio">All</label>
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
                        <canvas id="chart-daily-matches" style="width: 100%; height: 300px">
                        </canvas>
                        <div id="legend"></div>
                    </div>
                    <span id="campaign-chart-warn" class="text-info"></span>
                </div>
            </div>


        </div>

    </jsp:attribute>

    <jsp:attribute name="js_inline">

    <script>

        var notificationIds = new Array();
        var hasNotificationsSeen = false;

        Chart.defaults.global.defaultFontFamily = '"Open Sans",sans-serif';
        Chart.defaults.global.tooltips.backgroundColor = 'rgba(0,0,0,0.6)';
        Chart.defaults.global.tooltips.cornerRadius = 0;
        Chart.defaults.global.tooltips.bodySpacing = 5;
        Chart.defaults.global.tooltips.caretSize = 0;
        Chart.defaults.global.tooltips.xPadding = 10;
        Chart.defaults.global.legend.position = 'bottom';
        Chart.defaults.global.legend.fullWidth = true;

        $(document).ready(function () {
            displayCampaignResponseChart();
            popUpNotifications();
        });

        $('input:radio[name="ct-options"]').change(function () {
            if ($(this).is(':checked') && $(this).val() == 'ct-option1') {
                displayCampaignResponseChart();
            } else {
                displayDailyResponseChart();
            }
        });

        $('#ct-option1').click(function () {
            displayCampaignResponseChart();
        });

        $('#ct-option2').click(function () {
            displayDailyResponseChart();
        });

        var chartData;
        var is_ctx_init = true;

        function displayCampaignResponseChart() {

            $('#response-graph-loader').show();
            $.get('<c:url value="/dashboard/campaign-traffic"/>', function (data, status) {

                var colorArray = ["rgba(221, 189, 92, 1)", "rgba(137, 196, 244, 1)", "rgba(248, 159, 159, 1)", "rgba(128, 221, 215, 1)", "rgba(194, 179, 219, 1)"];

                var dates = data.dates;
                var campaignData = data.campaignStats;

                if (campaignData.length == 0) {
                    $('#campaign-chart-warn').html('No campaigns had active usage in last week.');
                }

                var datasets = new Array();

                $.each(campaignData, function (index, element) {
                    var dataset = {
                        label: element.campaignName,
                        backgroundColor: "rgba(255, 255, 255, 0)",
                        borderColor: colorArray[index],
                        borderWidth: 1,
                        pointRadius: 4,
                        pointBorderColor: "rgba(250, 250, 250, 1)",
                        pointBackgroundColor: colorArray[index],
                        pointHoverRadius: 6,
                        pointBorderWidth: 1,
                        pointHoverBorderWidth: 5,
                        pointHoverBorderColor: "rgba(240, 240, 240, 1)",
                        hoverBorderColor: "",
                        data: element.responseCount
                    };
                    datasets.push(dataset);
                });

                if (is_ctx_init) {
                    chartData = {
                        labels: dates,
                        datasets: datasets
                    };

                    var ctx = document.getElementById("chart-daily-matches").getContext("2d");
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
                    window.campaignTrafficChart = new Chart(ctx, {
                        type: 'line',
                        data: chartData,
                        options: options
                    });
                    is_ctx_init = false;
                } else {
                    chartData.datasets = datasets;
                    $('#response-graph-loader').hide();
                    window.campaignTrafficChart.update();
                }

            });
        }

        function displayDailyResponseChart() {
            $('#response-graph-loader').show();
            $.get('<c:url value="/dashboard/system-traffic"/>', function (data, status) {
                var dates = new Array();
                var counts = new Array();

                $.each(data, function (index, element) {
                    dates.push(element.date);
                    counts.push(element.count);
                });

                var dataset = {
                    label: "Total Responses",
                    backgroundColor: "rgba(255, 255, 255, 0)",
                    borderColor: '#578ebe',
                    borderWidth: 1,
                    pointRadius: 4,
                    pointBorderColor: "rgba(250, 250, 250, 1)",
                    pointBackgroundColor: '#578ebe',
                    pointHoverRadius: 6,
                    pointBorderWidth: 1,
                    pointHoverBorderWidth: 5,
                    pointHoverBorderColor: "rgba(240, 240, 240, 1)",
                    hoverBorderColor: "",
                    data: counts
                };

                var datasets = new Array();
                datasets.push(dataset);

                chartData.datasets = datasets;

                $('#response-graph-loader').hide();
                window.campaignTrafficChart.update();
            });
        }

        function popUpNotifications() {
            var count = 0;

            $.get('<c:url value="/dashboard/get-notifications" />', function (data) {
                //var data = $.parseJSON(data);

                count = data.length;

                $.each(data, function (index, element) {
                    var notification = '';
                    notificationIds.push(element.id);
                    if (element.type == 'CAMPAIGN_START') {
                        notification = '<li><a href="javascript:void(0)"><span class="label label-sm label-icon label-danger"><i class="fa fa-play"></i>';
                    } else if (element.type == 'CAMPAIGN_EXPIRE') {
                        notification = '<li><a href="javascript:void(0)"><span class="label label-sm label-icon label-warning"><i class="fa fa-ban"></i>';
                    }

                    notification += '</span>' + element.message + ' <span class="time">' + element.timeAgo + '</span></a></li>';

                    $('#notification-dropdown').append(notification);
                });

                $('.notification-count').html(count);

                if (count == 0) {
                    $('#notification-count').hide();
                }
            });
        }

        $('#header_notification_bar a').mouseenter(function () {
            notified();
        });

        function notified() {
            if (hasNotificationsSeen == false && notificationIds.length > 0) {
                hasNotificationsSeen = true;
                $.post('<c:url value="/dashboard/mark-notification-seen" />',
                        {
                            ids: notificationIds.join(',')
                        },
                        function (data, status) {
                            var logMsg = 'Notifications: ' + data;
                            Console.log(logMsg);
                        });
            }
        }

    </script>

    </jsp:attribute>

</t:twrapper>