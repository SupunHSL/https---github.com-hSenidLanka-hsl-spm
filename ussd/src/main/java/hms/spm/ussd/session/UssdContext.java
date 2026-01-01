/*
 *  (C) Copyright 2015 hSenid Mobile Solutions (Pvt) Limited.
 *  All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 */

package hms.spm.ussd.session;

import hms.spm.orm.model.UssdPromo;
import hms.spm.ussd.menu.UssdPage;
import hms.spm.ussd.menu.model.UssdScreen;

import java.util.List;

public class UssdContext {

    private String msisdn;
    private UssdPromo ussdPromo;
    private String coreRelationId;
    private UssdMoMessage moMessage;
    private UssdScreen lastScreen;
    private int lastPageNo;

    private UssdScreen nextScreen;
    private UssdPage nextPage;
    private List<UssdPage> nextUssdPages;
    private int nextPageNo;
    private String seriviceCode;

    private String errorMsg;


    public String getMsisdn() {
        return msisdn;
    }

    public void setMsisdn(String msisdn) {
        this.msisdn = msisdn;
    }

    public UssdPromo getUssdPromo() {
        return ussdPromo;
    }

    public void setUssdPromo(UssdPromo ussdPromo) {
        this.ussdPromo = ussdPromo;
    }

    public String getCoreRelationId() {
        return coreRelationId;
    }

    public void setCoreRelationId(String coreRelationId) {
        this.coreRelationId = coreRelationId;
    }

    public UssdMoMessage getMoMessage() {
        return moMessage;
    }

    public void setMoMessage(UssdMoMessage moMessage) {
        this.moMessage = moMessage;
    }

    public UssdScreen getLastScreen() {
        return lastScreen;
    }

    public void setLastScreen(UssdScreen lastScreen) {
        this.lastScreen = lastScreen;
    }

    public int getLastPageNo() {
        return lastPageNo;
    }

    public void setLastPageNo(int lastPageNo) {
        this.lastPageNo = lastPageNo;
    }

    public UssdScreen getNextScreen() {
        return nextScreen;
    }

    public void setNextScreen(UssdScreen nextScreen) {
        this.nextScreen = nextScreen;
    }

    public UssdPage getNextPage() {
        return nextPage;
    }

    public void setNextPage(UssdPage nextPage) {
        this.nextPage = nextPage;
    }

    public List<UssdPage> getNextUssdPages() {
        return nextUssdPages;
    }

    public void setNextUssdPages(List<UssdPage> nextUssdPages) {
        this.nextUssdPages = nextUssdPages;
    }

    public int getNextPageNo() {
        return nextPageNo;
    }

    public void setNextPageNo(int nextPageNo) {
        this.nextPageNo = nextPageNo;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public String getSeriviceCode() {
        return seriviceCode;
    }

    public void setSeriviceCode(String seriviceCode) {
        this.seriviceCode = seriviceCode;
    }
}
