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
  ~ @Since 11/18/16 5:03 PM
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
             <a data-toggle="tab" href="#tabProducts">
                 <fmt:message key="campaign.details.page.products.tab.title"/>
             </a>
         </li>
    </jsp:attribute>

    <jsp:attribute name="page_level_tabs">
      <jsp:include page="campaignProductTab.jsp"/>
    </jsp:attribute>

    <jsp:attribute name="page_level_modals">
        <jsp:include page="addCampaignProductModal.jsp"/>
        <jsp:include page="editCampaignProductModal.jsp"/>
        <jsp:include page="campaignProductRemoveWarningModal.jsp"/>
        <jsp:include page="productStateChangeWarningModal.jsp"/>
        <jsp:include page="productBulkUploadModal.jsp"/>
    </jsp:attribute>

    <jsp:attribute name="page_level_inline_js">
<script type="text/javascript">

    /** tab 2 'Responses' tab scripts */
    var dateRange;
    var isSearch;
    var responseId;
    var refreshResponseTb;
    var selections = [];

    $(document).ready(function () {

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

    /** tab 4 'Campaign Products' tab scripts */

    var productId;
    var isEnabled;

    //init exp date date picker add modal
    $(document).ready(function () {
        $('#expDate').daterangepicker({
            autoUpdateInput: false,
            singleDatePicker: true,
            "timePicker": true
        });

        //init exp date date picker edit modal
        $('#txtExpDateEditForm').daterangepicker({
            autoUpdateInput: false,
            singleDatePicker: true,
            "timePicker": true
        });

        //date select event add modal exp date date picker
        $('#expDate').on('apply.daterangepicker', function (ev, picker) {
            $('input[name="expDate"]').val(picker.startDate.format('MM/DD/YYYY h:mm A'));
        });

        //date select event edit modal exp date date picker
        $('#txtExpDateEditForm').on('apply.daterangepicker', function (ev, picker) {
            $('input[name="expDate"]').val(picker.startDate.format('MM/DD/YYYY h:mm A'));
        });

        //clear add product form on modal load
        $('#createCampaignProductModal').on('show.bs.modal', function (event) {
            clearAddForm();
        });

        campaignId = $('#campaignId').val();

        refreshCampaignProductTable(campaignId);

        var optionsFormAddCampaignProduct = {
            beforeSubmit: preSubmitFormAddCampaignProduct,  // pre-submit callback
            success: postSubmitFormAddCampaignProduct  // post-submit callback
            //clearForm: true,        // clear all form fields after successful submit
            //resetForm: true        // reset the form after successful submit
        };

        var optionsFormEditCampaignProduct = {
            beforeSubmit: preSubmitFormEditCampaignProduct,  // pre-submit callback
            success: postSubmitFormEditCampaignProduct  // post-submit callback
            //clearForm: true,        // clear all form fields after successful submit
            //resetForm: true        // reset the form after successful submit
        };

        //submit add and edit forms using ajax
        $('#formAddCampaignProduct').ajaxForm(optionsFormAddCampaignProduct);

        $('#formEditCampaignProduct').ajaxForm(optionsFormEditCampaignProduct);

        window.productTableActionOperateEvents = {
            'click .edit-product': function (e, value, row, index) {
                //console.log(value, row, index);
                $('#editCampaignProductModal').modal('show');

                $('#productIdEditForm').val(row.id);
                $('#txtCodeEditForm').val(row.code);
                $('#txtExpDateEditForm').val(row.expireDateString);
            },
            'click .delete-product': function (e, value, row, index) {
                //console.log(value, row, index);
                productId = row.id;
                $('#campaignProductRemoveWarningModal').modal('show');
            },
            'click .enable-product': function (e, value, row, index) {
                //console.log(value, row, index);
                productId = row.id;
                isEnabled = false;
                $('#spanProductStateChangeTitle').html('<fmt:message key="campaign.product.tab.modal.enable.confirm.title"/>');
                $('#spanProductStateChangeText').html('<fmt:message key="campaign.product.tab.modal.enable.confirm.text"/>');
                $('#campaignProductStateChangeWarningModal').modal('show');
            },
            'click .disable-product': function (e, value, row, index) {
                //console.log(value, row, index);
                productId = row.id;
                isEnabled = true;
                $('#spanProductStateChangeTitle').html('<fmt:message key="campaign.product.tab.modal.disable.confirm.title"/>');
                $('#spanProductStateChangeText').html('<fmt:message key="campaign.product.tab.modal.disable.confirm.text"/>');
                $('#campaignProductStateChangeWarningModal').modal('show');
            }
        };
    });

    $('#btnCampaignProductDelete').click(function () {
        showLoading();
        $('#campaignProductRemoveWarningModal').modal('hide');
        $.ajax({
            url: '<c:url value="/campaign-manager/code-verify-campaign/products/delete/"/>' + campaignId + "/" + productId,
            success: function (result) {
                setResultMessage(result);
                refreshCampaignProductTable(campaignId);
                hideLoading();
            }
        });
    });

    $('#btnCampaignProductChangeState').click(function () {
        showLoading();
        $('#campaignProductStateChangeWarningModal').modal('hide');

        if (isEnabled) {
            $.ajax({
                url: '<c:url value="/campaign-manager/code-verify-campaign/products/disable/"/>' + campaignId + "/" + +productId,
                success: function (result) {
                    setResultMessage(result);
                    refreshCampaignProductTable(campaignId);
                    hideLoading();
                }
            });
        } else {
            $.ajax({
                url: '<c:url value="/campaign-manager/code-verify-campaign/products/enable/"/>' + campaignId + "/" + +productId,
                success: function (result) {
                    setResultMessage(result);
                    refreshCampaignProductTable(campaignId);
                    hideLoading();
                }
            });
        }
    });

    // add form pre-submit callback
    function preSubmitFormAddCampaignProduct(formData, jqForm, options) {
        showLoading();
        return true;
    }

    // add form post-submit callback
    function postSubmitFormAddCampaignProduct(responseText, statusText, xhr, $form) {
        setResultMessage(responseText);
        refreshCampaignProductTable(campaignId);
        $('#createCampaignProductModal').modal('hide');
        hideLoading();
    }

    // edit form pre-submit callback
    function preSubmitFormEditCampaignProduct(formData, jqForm, options) {
        showLoading();
        return true;
    }

    // edit form post-submit callback
    function postSubmitFormEditCampaignProduct(responseText, statusText, xhr, $form) {
        setResultMessage(responseText);
        refreshCampaignProductTable(campaignId);
        $('#editCampaignProductModal').modal('hide');
        hideLoading();
    }

    //table data refresh function
    function refreshCampaignProductTable(campaignId) {
        $('#campaign-product-table').bootstrapTable('refresh', {
            method: 'get',
            url: '<c:url value="/campaign-manager/code-verify-campaign/products/json-data/"/>' + campaignId
        });
    }

    function clearAddForm() {
        $('#code').val('');
        $('#expDate').val('');
    }

    //set product table actions
    function productTableActionOperateFormatter(value, row, index) {

        if (row.productStatus == 'ACTIVE') {
            return [
                '<a class="disable-product btn btn-xs btn-default" href="javascript:void(0)" title="Disable">',
                '<i class="glyphicon glyphicon-ban-circle"></i> ',
                '</a>&nbsp&nbsp',
                '<a class="edit-product btn btn-xs btn-default" href="javascript:void(0)" title="Edit">',
                '<i class="glyphicon glyphicon-edit"></i> ',
                '</a>&nbsp&nbsp',
                '<a class="delete-product btn btn-xs btn-default" href="javascript:void(0)" title="Delete">',
                '<i class="glyphicon glyphicon-trash"></i> ',
                '</a>'
            ].join('');
        } else if (row.productStatus == 'INACTIVE') {
            return [
                '<a class="enable-product btn btn-xs btn-default" href="javascript:void(0)" title="Enable">',
                '<i class="glyphicon glyphicon-check"></i> ',
                '</a>&nbsp&nbsp',
                '<a class="edit-product btn btn-xs btn-default" href="javascript:void(0)" title="Edit">',
                '<i class="glyphicon glyphicon-edit"></i> ',
                '</a>&nbsp&nbsp',
                '<a class="delete-product btn btn-xs btn-default" href="javascript:void(0)" title="Delete">',
                '<i class="glyphicon glyphicon-trash"></i> ',
                '</a>'
            ].join('');
        }
    }

    (function () {

        $('#formUploadCSV').ajaxForm({
            beforeSend: function () {
                var percentVal = '0%';
                $('.progress-bar').width(percentVal);
                $('#divUploadStatus').show();
                $('#divUploadResult').html('');
                $('#spanUploadStatus').html('Uploading the file..');
            },
            uploadProgress: function (event, position, total, percentComplete) {
                var percentVal = percentComplete + '%';
                $('.progress-bar').width(percentVal);
                if (percentComplete == 100) {
                    $('#spanUploadStatus').html('Server processing the file..');
                    $('.progress-bar').html(percentVal);
                }
            },
            success: function () {
                var percentVal = '100%';
                $('.progress-bar').width(percentVal);
            },
            complete: function (xhr) {
                document.getElementById("formUploadCSV").reset();
                $('.file-input-name').html('');
                setResultMessage(xhr.responseText);
                refreshCampaignProductTable(campaignId);
                $('#divUploadStatus').fadeOut(1000);
            }
        });

    })();

    //clear add product form on modal load
    $('#uploadProductCSVModal').on('show.bs.modal', function (event) {
        document.getElementById("formUploadCSV").reset();
        $('.file-input-name').html('');
        $('#divUploadResult').html('');
    });

    document.getElementById("productCSVUpload").onchange = function () {
        document.getElementById("uploadFile").value = this.value;
    };

    document.getElementById("productCSVUpload").onchange = function () {
        document.getElementById("uploadFile").value = this.value.replace(/^.*\\/, "");
    };

    function productTableStatusOperateFormatter(value, row, index) {

        if (value == "ACTIVE") {
            return [
                '<span class="label label-active">',
                value,
                '</span>'
            ].join('');
        } else if (value == "INACTIVE") {
            return [
                '<span class="label label-inactive">',
                value,
                '</span>'
            ].join('');
        }
    }
    /** end of tab 4 'Campaign Products' tab scripts */
</script>
    </jsp:attribute>

</t:campaignDetailsWrapper>