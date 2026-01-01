/*
 * (C) Copyright 2016 hSenid Mobile Solutions (Pvt) Limited.
 * All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 * @Author Yasitha Thilakaratne
 * @Since 2/14/17 11:36 AM
 */

package hms.spm.simulator.dto;

public class ResponseDto {

    private ResponseStatus status;
    private String message;

    public static ResponseDto getSuccessResponse(String message) {
        ResponseDto obj = new ResponseDto();
        obj.setStatus(ResponseStatus.SUCCESS);
        obj.setMessage(message);
        return obj;
    }

    public static ResponseDto getFailResponse(String message) {
        ResponseDto obj = new ResponseDto();
        obj.setStatus(ResponseStatus.ERROR);
        obj.setMessage(message);
        return obj;
    }

    public ResponseStatus getStatus() {
        return status;
    }

    public void setStatus(ResponseStatus status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public enum ResponseStatus{
        SUCCESS,
        ERROR
    }
}
