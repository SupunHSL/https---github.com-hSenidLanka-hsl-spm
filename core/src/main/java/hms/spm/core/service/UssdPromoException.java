package hms.spm.core.service;

import hms.spm.core.service.error.handling.ErrorCode;

/**
 * Created by yasitha on 6/7/16.
 */
public class UssdPromoException extends Exception {
    ErrorCode errorCode;

    public UssdPromoException(Throwable cause, ErrorCode errorCode) {
        super(cause);
        this.errorCode = errorCode;
    }

    public UssdPromoException(ErrorCode errorCode) {
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(ErrorCode errorCode) {
        this.errorCode = errorCode;
    }
}
