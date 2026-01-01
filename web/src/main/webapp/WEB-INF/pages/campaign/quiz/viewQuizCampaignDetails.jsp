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
  ~ @Since 11/19/16 12:47 PM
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
    <a data-toggle="tab" href="#tabQuestions">
        Questions
    </a>
</li>
          <li>
              <a data-toggle="tab" href="#tabWinnerDetail">
                  Winner Details
              </a>
          </li>
  </jsp:attribute>

  <jsp:attribute name="page_level_tabs">
<jsp:include page="quizQuestionTab.jsp"/>
          <jsp:include page="quizWinnerDetailTab.jsp"/>
  </jsp:attribute>

  <jsp:attribute name="page_level_modals">
      <jsp:include page="addQuestionModal.jsp"/>
      <jsp:include page="editQuestionModal.jsp"/>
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

    /** start of tab 6 'Campaign Questions' tab scripts */
    const Q_TYPE_TRUE_FALSE = 'TRUE_FALSE';
    const Q_TYPE_MCQ = 'MULTI_CHOICE';
    const Q_TYPE_OPEN_ENDED = 'OPEN_ENDED';

    const maxAnswersForQuestion = ${maxAnswersPerQuestion};
    var mcqAnswerCount = 0;
    var oeAnswerCount = 0;
    var questionId;
    var isQuestionTableLoad;
    var qType;

    $(document).ready(function () {
        refreshQuestionTable();
    });

    $('#cmbQuestionType').change(function () {
        changeAnswerType();
    });

    function changeAnswerType() {
        var event_sender = $('#cmbQuestionType');
        qType = event_sender.val();
        switch (event_sender.val()) {
            case Q_TYPE_TRUE_FALSE:
                setAnswerTypeTFQ();
                break;
            case Q_TYPE_MCQ:
                setAnswerTypeMCQ();
                break;
            case Q_TYPE_OPEN_ENDED:
                setAnswerTypeOEQ();
                break;
            default:
                alert('error!');
        }
    }

    function destroyTFAnsBox() {
        var element = $('#sectionAddModalTFQuestions');
        element.html('');
        element.hide();
    }

    function destroyMCQAnsBox() {
        $('#sectionAddModalMCQAnswers').html('');
        $('#sectionAddModalMCQuestions').hide();
    }

    function destroyOEAnsBox() {
        $('#sectionAddModalOEQAnswers').html('');
        $('#sectionAddModalOEQuestions').hide();
    }

    function setAnswerTypeTFQ() {
        destroyMCQAnsBox();
        destroyOEAnsBox();
        createQuestionTFAnswer();
        $('#sectionAddModalTFQuestions').show();
    }

    function setAnswerTypeMCQ() {
        mcqAnswerCount = 0;
        destroyTFAnsBox();
        destroyOEAnsBox();
        createQuestionMCQAnswer();
        createQuestionMCQAnswer();
        $('#sectionAddModalMCQuestions').show();
    }

    function setAnswerTypeOEQ() {
        oeAnswerCount = 0;
        destroyTFAnsBox();
        destroyMCQAnsBox();
        createQuestionOEAnswer();
        $('#sectionAddModalOEQuestions').show();
    }

    function createQuestionTFAnswer() {
        var append_element = $('#sectionAddModalTFQuestions');
        mcqAnswerCount++;

        var answer_box = '<div class="form-group">';
        answer_box = answer_box + '<label for="cmbQuestionType">Answer</label>';
        answer_box = answer_box + '<select class="form-control" id="cmbTFAnswer" name="answer">';
        answer_box = answer_box + '<option selected="true" disabled="true" value="">Select Answer</option>';
        answer_box = answer_box + '<option value="true">True</option>';
        answer_box = answer_box + '<option value="false">False</option>';
        answer_box = answer_box + '</select>';
        answer_box = answer_box + '</div>';
        answer_box = answer_box + '<div class="form-group">';
        answer_box = answer_box + '<label for="txtTFCorrectResponse">True Response</label>';
        answer_box = answer_box + '<input type="text" class="form-control input-sm" id="txtTFCorrectResponse" name="correctResponse" required="true" maxlength="20">';
        answer_box = answer_box + '</div>';
        answer_box = answer_box + '<div class="form-group">';
        answer_box = answer_box + '<label for="txtTFIncorrectResponse">False Response</label>';
        answer_box = answer_box + '<input type="text" class="form-control input-sm" id="txtTFIncorrectResponse" name="incorrectResponse" required="true" maxlength="20">';
        answer_box = answer_box + '</div>';
        answer_box = answer_box + '</div>';

        append_element.append(answer_box);
    }

    function editQuestionTFAnswer(answer, trueResponse, falseResponse) {
        var append_element = $('#sectionEditModalTFQuestions');
        mcqAnswerCount++;

        var answer_box = '<div class="form-group">';
        answer_box = answer_box + '<label for="cmbQuestionType">Answer</label>';
        answer_box = answer_box + '<select class="form-control" id="cmbTFAnswer" name="answer">';
        if (answer) {
            answer_box = answer_box + '<option selected value="true">True</option>';
            answer_box = answer_box + '<option value="false">False</option>';
        } else {
            answer_box = answer_box + '<option value="true">True</option>';
            answer_box = answer_box + '<option selected value="false">False</option>';
        }
        answer_box = answer_box + '</select>';
        answer_box = answer_box + '</div>';
        answer_box = answer_box + '<div class="form-group">';
        answer_box = answer_box + '<label for="txtEditTFCorrectResponse">True Response</label>';
        answer_box = answer_box + '<input type="text" class="form-control input-sm" id="txtEditTFCorrectResponse" name="correctResponse" required="true" maxlength="20" value="' + trueResponse + '">';
        answer_box = answer_box + '</div>';
        answer_box = answer_box + '<div class="form-group">';
        answer_box = answer_box + '<label for="txtTFIncorrectResponse">False Response</label>';
        answer_box = answer_box + '<input type="text" class="form-control input-sm" id="txtEditTFIncorrectResponse" name="incorrectResponse" required="true" maxlength="20" value="' + falseResponse + '">';
        answer_box = answer_box + '</div>';
        answer_box = answer_box + '</div>';

        $('#txtEditTFCorrectResponse').val(answer);

        append_element.append(answer_box);
    }

    function createQuestionMCQAnswer() {
        var append_element = $('#sectionAddModalMCQAnswers');
        mcqAnswerCount++;

        var answer_box = '<div class="mcqAnswer quiz-answer-box">';
        answer_box = answer_box + '<button type="button" class="close cls-mcq-ad-box">&times;</button>';
        answer_box = answer_box + '<div class="row row-1">';
        answer_box = answer_box + '<div class="col-md-1">';
        answer_box = answer_box + '<span id="a-pos-' + mcqAnswerCount + '">' + mcqAnswerCount + '</span>';
        answer_box = answer_box + '</div><div class="col-md-3">';
        answer_box = answer_box + '<input type="text" class="form-control mcq-ans-code" name="ac-' + mcqAnswerCount + '" required maxLength="20" placeholder="Reply Code [Required]">';
        answer_box = answer_box + '</div><div class="col-md-7">';
        answer_box = answer_box + '<input type="text" class="form-control mcq-ans" name="at-' + mcqAnswerCount + '" required maxLength="100" placeholder="Answer [Required]">';
        answer_box = answer_box + '</div></div>';
        answer_box = answer_box + '<div class="row"><div class="col-md-4"></div>';
        answer_box = answer_box + '<div class="col-md-4"><label class="checkbox-inline"><input type="checkbox"name="ans-correct-' + mcqAnswerCount + '" >Correct Answer</label>';
        answer_box = answer_box + '</div>';
        answer_box = answer_box + '<input type="hidden" name="as-' + mcqAnswerCount + '" value="on" />';
        answer_box = answer_box + '</div>';
        append_element.append(answer_box);

        if (maxAnswersForQuestion == mcqAnswerCount) {
            $('#addMoreMCQAnswer').hide();
        }
    }

    function editQuestionMCQAnswer(id, code, answer, isCorrect, status, closable) {
        var append_element = $('#sectionEditModalMCQAnswers');
        mcqAnswerCount++;

        var enabled_cb_value = '';
        var is_correct_cb_value = '';
        if (status == 'ENABLED') {
            enabled_cb_value = 'checked';
        }
        if (isCorrect) {
            is_correct_cb_value = 'checked';
        }

        var answer_box = '<div class="mcqAnswer quiz-answer-box">';
        if(closable) {
            answer_box = answer_box + '<button type="button" class="close cls-mcq-edit-box">&times;</button>';
        }
        answer_box = answer_box + '<div class="row row-1">';
        if (id != null) {
            answer_box = answer_box + '<input type="hidden" name="ai-' + mcqAnswerCount + '" value="' + id + '">';
        }
        answer_box = answer_box + '<div class="col-md-1">';
        answer_box = answer_box + '<span id="a-pos-edit-' + mcqAnswerCount + '">' + mcqAnswerCount + '</span>';
        answer_box = answer_box + '</div><div class="col-md-3">';
        answer_box = answer_box + '<input type="text" class="form-control mcq-ans-code" name="ac-' + mcqAnswerCount + '" required maxLength="20" placeholder="Reply Code [Required]" value="' + code + '">';
        answer_box = answer_box + '</div><div class="col-md-7">';
        answer_box = answer_box + '<input type="text" class="form-control mcq-ans" name="at-' + mcqAnswerCount + '" required maxLength="100" placeholder="Answer [Required]" value="' + answer + '">';
        answer_box = answer_box + '</div></div>';
        answer_box = answer_box + '<div class="row"><div class="col-md-4"></div>';
        answer_box = answer_box + '<div class="col-md-4"><label><input type="checkbox" name="ans-correct-' + mcqAnswerCount + '" ' + is_correct_cb_value + '>Correct Answer</label></div>';
        answer_box = answer_box + '<div class="col-md-4"><label><input type="checkbox" name="as-' + mcqAnswerCount + '" ' + enabled_cb_value + '>Enabled</label></div>';
        answer_box = answer_box + '</div>';
        answer_box = answer_box + '</div>';
        append_element.append(answer_box);

        if (maxAnswersForQuestion == mcqAnswerCount) {
            $('#addEditMCQAnswer').hide();
        }
    }

    $('#addMoreMCQAnswer').click(function () {
        createQuestionMCQAnswer();
    });

    $('#sectionAddModalMCQAnswers').on('click', '.cls-mcq-ad-box', function () {
        if (mcqAnswerCount >= 3) {
            var rmPosition = $(this).parent().children('.row-1').children('.col-md-1').children('span').html();

            $(this).parent().remove();
            mcqAnswerCount--;

            reArrangePositionsOnMCQCreate(rmPosition, mcqAnswerCount);

            if (mcqAnswerCount == maxAnswersForQuestion - 1) {
                $('#addMoreMCQAnswer').show();
            }
        }
    });

    function reArrangePositionsOnMCQCreate(from, to) {
        for (i = from; i <= to + 1; i++) {
            var newIndex = i - 1;
            $('#a-pos-' + i).html(newIndex);
            $('#a-pos-' + i).attr('id', 'a-pos-' + newIndex);
            $('input[name=ac-' + i + ']').attr('name', 'ac-' + newIndex);
            $('input[name=ans-correct-' + i + ']').attr('name', 'ans-correct-' + newIndex);
            $('input[name=as-' + i + ']').attr('name', 'as-' + newIndex);
        }
    }

    $('#sectionEditModalMCQAnswers').on('click', '.cls-mcq-edit-box', function () {
        if (mcqAnswerCount >= 3) {
            var rmPosition = $(this).parent().children('.row-1').children('.col-md-1').children('span').html();

            $(this).parent().remove();
            mcqAnswerCount--;

            reArrangePositionsOnMCQEdit(rmPosition, mcqAnswerCount);

            if (mcqAnswerCount == maxAnswersForQuestion - 1) {
                $('#addEditMCQAnswer').show();
            }
        }
    });

    function reArrangePositionsOnMCQEdit(from, to) {
        for (i = from; i <= to + 1; i++) {
            var newIndex = i - 1;
            $('#a-pos-edit-' + i).html(newIndex);
            $('#a-pos-edit-' + i).attr('id', 'a-pos-edit-' + newIndex);
            $('input[name=ai-' + i + ']').attr('name', 'ai-' + newIndex);
            $('input[name=ac-' + i + ']').attr('name', 'ac-' + newIndex);
            $('input[name=ans-correct-' + i + ']').attr('name', 'ans-correct-' + newIndex);
            $('input[name=as-' + i + ']').attr('name', 'as-' + newIndex);
        }
    }

    function createQuestionOEAnswer() {
        var append_element = $('#sectionAddModalOEQAnswers');
        oeAnswerCount++;

        var answer_box = '<div class="mcqAnswer quiz-answer-box">';
        answer_box = answer_box + '<button type="button" class="close cls-oe-ad-box">&times;</button>';
        answer_box = answer_box + '<div class="row row-1"> <div id="oe-pos-' + oeAnswerCount + '" class="col-md-1">' + oeAnswerCount + '</div>';
        answer_box = answer_box + '<div class="col-md-9"><input type="text" class="form-control mcq-ans" name="at-' + oeAnswerCount + '" required maxLength="100" placeholder="Answer [Required]"></div>';
        answer_box = answer_box + '</div>';
        answer_box = answer_box + '<input type="hidden"name="as-' + oeAnswerCount + '" value="on"/>';
        answer_box = answer_box + '</div>';

        append_element.append(answer_box);

        if (oeAnswerCount == maxAnswersForQuestion) {
            $('#addMoreOEAnswer').hide();
        }
    }

    function editQuestionOEAnswer(id, answer, status, closable) {
        var append_element = $('#sectionEditModalOEQAnswers');
        oeAnswerCount++;

        var enabled_cb_value = '';
        if (status == 'ENABLED') {
            enabled_cb_value = 'checked';
        }
        var answer_box = '<div class="mcqAnswer quiz-answer-box">';
        if(closable) {
            answer_box = answer_box + '<button type="button" class="close cls-oe-edit-box">&times;</button>';
        }
        answer_box = answer_box + '<div class="row row-1"> <div id="oe-pos-edit-' + oeAnswerCount + '" class="col-md-1">' + oeAnswerCount + '</div>';
        if (id != null) {
            answer_box = answer_box + '<input type="hidden" name="ai-' + oeAnswerCount + '" value="' + id + '">';
        }
        answer_box = answer_box + '<div class="col-md-9"><input type="text" class="form-control mcq-ans" name="at-' + oeAnswerCount + '" required maxLength="100" placeholder="Answer [Required]" value="' + answer + '"></div>';
        answer_box = answer_box + '</div>';
        answer_box = answer_box + '<div class="row">';
        if (id != null) {
            answer_box = answer_box + '<div class="col-md-4"><label class="checkbox-inline"><input type="checkbox"name="as-' + mcqAnswerCount + '" ' + enabled_cb_value + '>Enabled</label></div>';
        } else {
            answer_box = answer_box + '<input type="hidden"name="as-' + oeAnswerCount + '" value="on">';
        }
        answer_box = answer_box + '</div>';
        answer_box = answer_box + '</div>';

        append_element.append(answer_box);

        if (oeAnswerCount == maxAnswersForQuestion) {
            $('#addEditOEAnswer').hide();
        }
    }

    $('#addMoreOEAnswer').click(function () {
        createQuestionOEAnswer();
    });

    $('#sectionAddModalOEQAnswers').on('click', '.cls-oe-ad-box', function () {
        if (oeAnswerCount >= 2) {
            var rmPosition = $(this).parent().children('.row-1').children('.col-md-1').html();

            $(this).parent().remove();
            oeAnswerCount--;

            reArrangePositionsOnOECreate(rmPosition, oeAnswerCount);
            if (oeAnswerCount == maxAnswersForQuestion - 1) {
                $('#addMoreOEAnswer').show();
            }
        }
    });

    function reArrangePositionsOnOECreate(from, to) {
        for (i = from; i <= to + 1; i++) {
            var newIndex = i - 1;
            $('#oe-pos-' + i).html(newIndex);
            $('#oe-pos-' + i).attr('id', 'oe-pos-' + newIndex);
            $('input[name=at-' + i + ']').attr('name', 'at-' + newIndex);
            $('input[name=as-' + i + ']').attr('name', 'as-' + newIndex);
        }
    }

    $('#sectionEditModalOEQAnswers').on('click', '.cls-oe-edit-box', function () {
        if (oeAnswerCount >= 2) {
            var rmPosition = $(this).parent().children('.row-1').children('.col-md-1').html();

            $(this).parent().remove();
            oeAnswerCount--;

            reArrangePositionsOnOEEdit(rmPosition, oeAnswerCount);
            if (oeAnswerCount == maxAnswersForQuestion - 1) {
                $('#addEditOEAnswer').show();
            }
        }
    });

    function reArrangePositionsOnOEEdit(from, to) {
        for (i = from; i <= to + 1; i++) {
            var newIndex = i - 1;
            $('#oe-pos-edit-' + i).html(newIndex);
            $('#oe-pos-edit-' + i).attr('id', 'oe-pos-edit-' + newIndex);
            $('input[name=at-' + i + ']').attr('name', 'at-' + newIndex);
            $('input[name=as-' + i + ']').attr('name', 'as-' + newIndex);
        }
    }

    $('#createQuestionModal').on('show.bs.modal', function (event) {
        $('#txtQuestion').val('');
        $('#txtDateRange').val('');
        $('#cmbQuestionType').prop('selectedIndex', 0);
        destroyTFAnsBox();
        destroyMCQAnsBox();
        destroyOEAnsBox();
    });

    function refreshQuestionTable() {
        isQuestionTableLoad = true;
        $('#campaign-question-table').bootstrapTable('refresh', {
            method: 'get',
            url: '<c:url value="/campaign-manager/quiz-campaign/questions/json-data/"/>' + campaignId
        });
    }

    var optionsFormAddQuestion = {
        beforeSubmit: preSubmitFormAddQuestion,
        success: postSubmitFormAddQuestion,
        clearForm: true,
        resetForm: true
    };

    $('#formAddQuestion').ajaxForm(optionsFormAddQuestion);

    function preSubmitFormAddQuestion(formData, jqForm, options) {
        if (typeof(validateDatePicker) == "function") {
            if (!validateDatePicker()) {
                return false;
            }
        }
        return true;
    }

    function postSubmitFormAddQuestion(responseText, statusText, xhr, $form) {
        setResultMessage(responseText);
        refreshQuestionTable();
        $('#createQuestionModal').modal('hide');
        $('.loading').hide();
    }

    var optionsFormUpdateQuestion = {
        beforeSubmit: preSubmitFormUpdateQuestion,
        success: postSubmitFormUpdateQuestion,
        clearForm: true,
        resetForm: true
    };

    $('#formEditTFQuestion').ajaxForm(optionsFormUpdateQuestion);

    function preSubmitFormUpdateQuestion(formData, jqForm, options) {
        return true;
    }

    function postSubmitFormUpdateQuestion(responseText, statusText, xhr, $form) {
        if (setResultMessage(responseText)) {
            refreshQuestionTable();
            $('#ediQuestionModal').modal('hide');
        }
    }

    window.questionTableActionOperateEvents = {
        'click .edit-question': function (e, value, row, index) {
            editQuestion(row);
        },
        'click .delete-question': function (e, value, row, index) {
            questionId = row.id;
            deleteQuestion();
        }
    };

    function editQuestion(row) {
        questionId = row.id;

        $.get('<c:url value="/campaign-manager/quiz-campaign/question-answers/json-data/"/>' + questionId,
                function (data, status) {
                    if(checkErrors(data)) {
                        hideLoading();
                        return;
                    }

                    $('#qIdEdit').val(row.id);
                    $('#txtQuestionEdit').val(row.question);

                    if (typeof(setDatePickerEditValue) == "function") {
                        setDatePickerEditValue($('#txtDateRangeTF'), row.duration);
                    }
                    clearEditAnswers();

                    switch (row.questionType) {
                        case Q_TYPE_TRUE_FALSE:
                            $('#questionEditTitle').html('Edit True False Question');
                            var answer = data[0].answer;
                            var correctResponse = data[0].correctResponse;
                            var incorrectResponse = data[0].incorrectResponse;

                            editQuestionTFAnswer(answer, correctResponse, incorrectResponse);
                            break;
                        case Q_TYPE_MCQ:
                            mcqAnswerCount = 0;
                            $('#sectionEditModalMCQuestion').show();
                            $('#questionEditTitle').html('Edit Multi Choice Question');
                            $.each(data, function (index, element) {
                                editQuestionMCQAnswer(element.id, element.choiceCode, element.choice, element.isCorrect, element.status, false);
                            });
                            break;
                        case Q_TYPE_OPEN_ENDED:
                            oeAnswerCount = 0;
                            $('#sectionEditModalOEQuestion').show();
                            $('#questionEditTitle').html('Edit Open Ended Question');
                            $.each(data, function (index, element) {
                                editQuestionOEAnswer(element.id, element.answer, element.status, false);
                            });
                            break;
                        default:
                            alert('error!');
                    }
                    $('#ediQuestionModal').modal('show');
                });
    }

    function clearEditAnswers() {
        $('#sectionEditModalTFQuestions').html('');
        $('#sectionEditModalMCQAnswers').html('');
        $('#sectionEditModalOEQAnswers').html('');
        $('#sectionEditModalMCQuestion').hide();
        $('#sectionEditModalOEQuestion').hide();
    }

    function setEditAnswerTypeMCQ() {

    }

    function setEditAnswerTypeOE() {

    }

    $('#addEditMCQAnswer').click(function () {
        editQuestionMCQAnswer(null, '', '', false, 'ENABLED', true);
    });

    $('#addEditOEAnswer').click(function () {
        editQuestionOEAnswer(null, '', 'ENABLED', true);
    });

    function deleteQuestion() {
        showConfirmBox('Confirm delete',
                'This action will delete the question.',
                '<c:url value="/campaign-manager/quiz-campaign/questions/delete/"/>' + campaignId + '/' + questionId,
                'Delete', deleteOnSuccess, null);
    }

    function deleteOnSuccess() {
        // $('.loading').hide();
        refreshQuestionTable();
    }

    $('#btnSelectWinner').click(function () {
        $.get('<c:url value="/campaign-manager/quiz-campaign/get-winner/"/>' + campaignId,
                function (data, status) {
                    if (data == 'null') {
                        $('#winnerSelectionError').html('Not enough responses received to select the position');
                        $('#sectionWinnerSelectionError').slideDown(200);
                        return;
                    }
                    $('#sectionWinnerDetail').slideDown(200);
                    var parsedData = $.parseJSON(data);
                    $('#winnerDetailMsisdn').html(parsedData.phoneNumber);
                    $('#winnerDetailMessage').html(parsedData.response);
                    $('#winnerDetailTime').html(parsedData.receivedTime);
                });
    });

    function questionTableActionOperateFormatter(value, row, index) {
        return [
            '<a class="edit-question btn btn-xs btn-default" href="javascript:void(0)" title="Edit" >',
            '<i class="glyphicon glyphicon-edit"></i> ',
            '</a>',
            '<a class="delete-question btn btn-xs btn-default" href="javascript:void(0)" title="Remove" >',
            '<i class="glyphicon glyphicon-trash"></i> ',
            '</a>'
        ].join('');
    }

    <c:choose>
    <c:when test="${selectedCampaign.activeQuestionSetting == 'SELECT_MANUALLY'}">
    <c:choose>
    <c:when test="${selectedCampaign.activeQuestion.id != null}">
    var activeQuestionId = ${selectedCampaign.activeQuestion.id};
    </c:when>
    <c:otherwise>
    var activeQuestionId = null;
    </c:otherwise>
    </c:choose>

    $('#campaign-question-table').on('check.bs.table', function (e, row) {
        if (!isQuestionTableLoad) {
            showConfirmBox('Set active question',
                    'Are you sure want to set this question as active question?',
                    '<c:url value="/campaign-manager/quiz-campaign/set-active-question/"/>' + campaignId + '/' + row.id,
                    'Set Active',
                    function () {
                        activeQuestionId = row.id
                    },
                    onCancelQActivation);
        }
    });

    function onCancelQActivation() {
        $('#campaign-question-table').bootstrapTable("checkBy", {field: "id", values: [activeQuestionId]});
    }

    $('#campaign-question-table').on('load-success.bs.table', function (e, data) {
        $('#campaign-question-table').bootstrapTable("checkBy", {field: "id", values: [activeQuestionId]});
        isQuestionTableLoad = false;
    });
    </c:when>
    <c:when test="${selectedCampaign.activeQuestionSetting == 'SCHEDULED'}">
    var isValidDateRange;
    var minDate = new Date(${campaignStartTime});
    var maxDate = new Date(${campaignEndTime});

    var time_picker_element = $('input[name="qTimeRange"]');
    var warn_element_date_range_add = $('#date-range-availability-warn');
    time_picker_element.daterangepicker({
        minDate: minDate,
        maxDate: maxDate,
        autoUpdateInput: false,
        "linkedCalendars": false,
        "showDropdowns": true,
        "timePicker": true,
        locale: {
            cancelLabel: 'Clear'
        }
    });

    time_picker_element.on('apply.daterangepicker', function (ev, picker) {
        time_picker_element.val(picker.startDate.format('MM/DD/YYYY h:mm A') + ' - '
        + picker.endDate.format('MM/DD/YYYY h:mm A'));
        checkTimeRangeAvailability(time_picker_element);
        $('#date-range-warn').html('');
    });

    time_picker_element.on('cancel.daterangepicker', function (ev, picker) {
        time_picker_element.val('');
        $('#date-range-warn').html('Please select campaign running period');
    });

    function checkTimeRangeAvailability(element) {
        $.post('<c:url value="/campaign-manager/quiz-campaign/question/duration/check"/>',
                {
                    duration: element.val(),
                    campaignId: campaignId
                },
                function (data, status) {
                    if (data == 'true') {
                        warn_element_date_range_add.html('');
                        isValidDateRange = true;
                    } else {
                        warn_element_date_range_add.html('Date range is not available');
                        isValidDateRange = false;
                    }
                });
    }

    function validateDatePicker() {
        if (time_picker_element.val() == '') {
            warn_element_date_range_add.html('Please select active duration');
            e.preventDefault();
            return false;
        } else if (!isValidDateRange) {
            e.preventDefault();
            return false;
        }
        return true;
    }

    function setDatePickerEditValue(element, value) {
        element.val(value);
    }

    </c:when>
    </c:choose>

    /**
     *
     * TODO question validations should added
     * question answers - uniqueness front end back end
     * mcq correct answer validation - should be at least one correct answer
     * reset date pickers modal on show
     * Save winner
     *
     * /

     /** end of tab 5 'Campaign Questions' tab scripts */

    function downloadReport(type) {
        var dateRange = document.getElementById('daterange').value;
        var URL = '<c:url value="/reporting-manager/campaignReport/"/>' + type +
                '/' + campaignId + '?dateRange=' + dateRange;
        window.open(URL, '_blank');
    }
</script>
  </jsp:attribute>

</t:campaignDetailsWrapper>