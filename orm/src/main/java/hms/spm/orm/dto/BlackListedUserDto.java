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
 * @Since 10/18/16 1:54 PM
 */

package hms.spm.orm.dto;


public class BlackListedUserDto {

    private long id;
    private String msisdn;
    private String remark;

    public BlackListedUserDto(long id, String msisdn, String remark) {
        this.id = id;
        this.msisdn = msisdn;
        this.remark = remark;
    }

    public long getId() {
        return id;
    }

    public String getMsisdn() {
        return msisdn;
    }

    public String getRemark() {
        return remark;
    }
}
