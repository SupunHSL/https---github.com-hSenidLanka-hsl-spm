function setResultMessage(jsonResponse) {
    try {
        var obj;
        if(typeof jsonResponse !='object') {
            obj = jQuery.parseJSON(jsonResponse);
        } else {
            obj = jsonResponse;
        }

        if(checkErrors(obj)) {
            return;
        }

        if (obj.message.length > 50) {
            toastr.options = {
                "closeButton": true,
                "debug": false,
                "positionClass": "toast-top-full-width",
                "onclick": null,
                "showDuration": "1000",
                "hideDuration": "1000",
                "timeOut": "15000",
                "extendedTimeOut": "1000",
                "showEasing": "swing",
                "hideEasing": "linear",
                "showMethod": "fadeIn",
                "hideMethod": "fadeOut"
            };
        } else {
            toastr.options = {
                "closeButton": true,
                "debug": false,
                "positionClass": "toast-top-right",
                "onclick": null,
                "showDuration": "1000",
                "hideDuration": "1000",
                "timeOut": "10000",
                "extendedTimeOut": "1000",
                "showEasing": "swing",
                "hideEasing": "linear",
                "showMethod": "fadeIn",
                "hideMethod": "fadeOut"
            };
        }


        if(obj.type == 'ERROR') {
            toastr.error(obj.message);
            return false;
        } else if(obj.type == 'SUCCESS') {
            toastr.success(obj.message);
            return true;
        }
    } catch (e) {
        console.log(e + ' in response ' + jsonResponse);
    }
}

function checkErrors(obj) {
    if(obj.errorMessage !== undefined) {
        if (obj.errorMessage == 'server_error') {
            toastr.error('500 error occurred in server. Please contact administrator.');
        } else if(obj.errorMessage == 'access_denied') {
            toastr.warning('Access denied. Please request permission from administrator.');
        } else if(obj.errorMessage == 'authenticate_first') {
            toastr.warning('Please login again.');
            setTimeout(function() {
                window.location.reload();
            }, 1000);
        }
        return true;
    }
    return false;
}

/**
 * To use this method modal confirmModal.jsp should be included to the page
 */
function showConfirmBox(title, details, confirmUrl, buttonText, onConfirm, onCancel) {
    var confirm_button_element = $("#btnConfirm");
    var cancel_button_element = $("#btnCancelConfirm");
    $('#confirmTitle').html(title);
    $('#confirmText').html(details);
    if (buttonText != null) {
        confirm_button_element.html(buttonText);
    } else {
        confirm_button_element.html('Confirm');
    }
    $('#confirmModal').modal('show');

    confirm_button_element.unbind('click');
    confirm_button_element.click(function () {
        showLoading();
        $.get(confirmUrl, function (data, status) {
            setResultMessage(data);
            typeof onConfirm === 'function' && onConfirm();
            hideLoading();
        });
    });
    cancel_button_element.unbind('click');
    cancel_button_element.click(function () {
        typeof onCancel === 'function' && onCancel();
    });
}
/**
 * To use this method modal alertModal.jsp should be included to the page
 */
function showAlert(title, message) {
    $('#alertTitle').html(title);
    $('#alertText').html(message);
    $('#alertModal').modal('show');
}

/**
 * reusable class can be used to make avoid text box from typing.
 */
$('.no-typing').on('keydown',function(e) {
    return false;
});

/**
 * reusable class can be used to make text box numeric
 */
$('.numeric').on('keydown',function(e) {
    if ($.inArray(e.keyCode, [46, 8, 9, 27, 13, 110]) !== -1 ||
            // Allow: Ctrl+A
        (e.keyCode == 65 && e.ctrlKey === true) ||
            // Allow: Ctrl+C
        (e.keyCode == 67 && e.ctrlKey === true) ||
            // Allow: Ctrl+X
        (e.keyCode == 88 && e.ctrlKey === true) ||
            // Allow: home, end, left, right
        (e.keyCode >= 35 && e.keyCode <= 39)) {
        return;
    }
    // Ensure that it is a number and stop the key press
    if ((e.shiftKey || (e.keyCode < 48 || e.keyCode > 57)) && (e.keyCode < 96 || e.keyCode > 105)) {
        e.preventDefault();
    }
});
function showLoading() {
    $('#loading-element').show();
}
function hideLoading() {
    $('#loading-element').hide();
}