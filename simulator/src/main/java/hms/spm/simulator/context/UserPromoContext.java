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

package hms.spm.simulator.context;


public class UserPromoContext {

    private String sender;
    private String shortCode;

    public UserPromoContext(String sender, String shortCode) {
        this.sender = sender;
        this.shortCode = shortCode;
    }

    public String getSender() {
        return sender;
    }

    public String getShortCode() {
        return shortCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        UserPromoContext that = (UserPromoContext) o;

        if (!sender.equals(that.sender)) return false;
        return shortCode.equals(that.shortCode);

    }

    @Override
    public int hashCode() {
        int result = sender.hashCode();
        result = 31 * result + shortCode.hashCode();
        return result;
    }
}
