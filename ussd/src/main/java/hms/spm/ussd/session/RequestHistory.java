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
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RequestHistory extends ConcurrentHashMap<String, Object> {

    public void addLastRequestData(String msisdn, UssdScreen ussdScreen, List<UssdPage> pageList, int pageNo) {
        if (this.containsKey(msisdn)) {
            UssdRequest ussdRequest = (UssdRequest) this.get(msisdn);
            ussdRequest.setLastUssdScreen(ussdScreen);
            ussdRequest.setLastPageList(pageList);
            ussdRequest.setLastPageNo(pageNo);
        } else {
            UssdRequest ussdRequest = new UssdRequest(System.currentTimeMillis());
            ussdRequest.setLastUssdScreen(ussdScreen);
            ussdRequest.setLastPageList(pageList);
            ussdRequest.setLastPageNo(pageNo);
            this.put(msisdn, ussdRequest);
        }
    }

    public void addLastRequestData(String msisdn, String serviceCode, UssdPromo ussdPromo, UssdScreen ussdScreen,
                                   List<UssdPage> pageList, int pageNo) {
        if (this.containsKey(msisdn)) {
            UssdRequest ussdRequest = (UssdRequest) this.get(msisdn);
            ussdRequest.setUssdPromo(ussdPromo);
            ussdRequest.setLastUssdScreen(ussdScreen);
            ussdRequest.setLastPageList(pageList);
            ussdRequest.setLastPageNo(pageNo);
        } else {
            UssdRequest ussdRequest = new UssdRequest(System.currentTimeMillis());
            ussdRequest.setUssdPromo(ussdPromo);
            ussdRequest.setLastUssdScreen(ussdScreen);
            ussdRequest.setLastPageList(pageList);
            ussdRequest.setLastPageNo(pageNo);
            this.put(msisdn, ussdRequest);
        }
    }

    public void resetRequestHistory(String msisdn) {
        this.remove(msisdn);
    }

    public void resetScreenStack(String msisdn) {
        if (this.containsKey(msisdn)) {
            UssdRequest ussdRequest = (UssdRequest) this.get(msisdn);
            ussdRequest.getScreenStack().clear();
        }
    }

    public void resetDataMap(String msisdn) {
        if (this.containsKey(msisdn)) {
            UssdRequest ussdRequest = (UssdRequest) this.get(msisdn);
            ussdRequest.getDataMap().clear();
        }
    }

    public UssdPromo getUssdPromo(String msisdn) {
        if (this.containsKey(msisdn)) {
            return ((UssdRequest)this.get(msisdn)).getUssdPromo();
        } else {
            return null;
        }
    }

    public UssdScreen getLastUssdScreen(String msisdn) {
        if (this.containsKey(msisdn)) {
            return ((UssdRequest) this.get(msisdn)).getLastUssdScreen();
        } else {
            return null;
        }
    }

    public List<UssdPage> getLastPages(String msisdn) {
        if (this.containsKey(msisdn)) {
            return ((UssdRequest) this.get(msisdn)).getLastPageList();
        } else {
            return null;
        }
    }

    public UssdPage getLastPage(String msisdn) {
        if (this.containsKey(msisdn)) {
            UssdRequest session = (UssdRequest) this.get(msisdn);

            return session.getLastPageList().get(session.getLastPageNo() - 1);
        } else {
            return null;
        }
    }

    public void addInputData(String msisdn, String key, Object value) {
        UssdRequest ussdRequest;
        Map<String, Object> dataMap;

        if (this.containsKey(msisdn)) {
            ussdRequest = (UssdRequest) this.get(msisdn);
            dataMap = ussdRequest.getDataMap();
            dataMap.put(key, value);
        } else {
            ussdRequest = new UssdRequest(System.currentTimeMillis());
            dataMap = ussdRequest.getDataMap();
            dataMap.put(key, value);
            this.put(msisdn, ussdRequest);
        }
    }

    public Map<String, Object> getDataMap(String msisdn) {
        if (this.containsKey(msisdn)) {
            return ((UssdRequest) this.get(msisdn)).getDataMap();
        } else {
            return null;
        }
    }

    public int getLastPageNo(String msisdn) {
        if (this.containsKey(msisdn)) {
            return ((UssdRequest) this.get(msisdn)).getLastPageNo();
        } else {
            return 0;
        }
    }

    public Deque<UssdScreen> getScreenStack(String msisdn) {
        if (this.containsKey(msisdn)) {
            return ((UssdRequest) this.get(msisdn)).getScreenStack();
        } else {
            return null;
        }
    }

    public void pushToScreenStack(String msisdn, UssdScreen ussdScreen) {
        if (this.containsKey(msisdn)) {
            UssdRequest lastUssdRequest = (UssdRequest) this.get(msisdn);
            Deque<UssdScreen> ussdScreens = lastUssdRequest.getScreenStack();
            ussdScreens.add(ussdScreen);
        } else {
            UssdRequest ussdRequest = new UssdRequest(System.currentTimeMillis());
            Deque<UssdScreen> ussdScreens = ussdRequest.getScreenStack();
            ussdScreens.add(ussdScreen);
            ussdRequest.setScreenStack(ussdScreens);
            this.put(msisdn, ussdRequest);
        }
    }

    public UssdScreen popScreenStack(String msisdn) {
        if (this.containsKey(msisdn)) {
            UssdRequest lastUssdRequest = (UssdRequest) this.get(msisdn);
            Deque<UssdScreen> ussdScreens = lastUssdRequest.getScreenStack();
            return ussdScreens.pollLast();
        } else {
            return null;
        }
    }

    public UssdScreen peekScreenStack(String msisdn) {
        if (this.containsKey(msisdn)) {
            UssdRequest lastUssdRequest = (UssdRequest) this.get(msisdn);
            Deque<UssdScreen> ussdScreens = lastUssdRequest.getScreenStack();
            return ussdScreens.peekLast();
        } else {
            return null;
        }
    }

    public void prepareContext(UssdContext ussdContext){
        UssdRequest ussdRequest = (UssdRequest) this.get(ussdContext.getMsisdn());
        UssdPromo ussdPromo = ussdRequest.getUssdPromo();
        if(ussdPromo != null){
            ussdContext.setSeriviceCode(ussdRequest.getUssdPromo().getUssdServiceCode());
            ussdContext.setUssdPromo(ussdRequest.getUssdPromo());
        }
        ussdContext.setLastScreen(ussdRequest.getLastUssdScreen());
        ussdContext.setLastPageNo(ussdRequest.getLastPageNo());
    }

    private class UssdRequest {
        private UssdPromo ussdPromo;
        private UssdScreen lastUssdScreen;
        private List<UssdPage> lastPageList;
        private int lastPageNo;
        private Map<String, Object> dataMap;
        private long requestStart;
        private Deque<UssdScreen> screenStack;

        public UssdRequest(long requestStart) {
            this.requestStart = requestStart;
            this.dataMap = new HashMap<>(10);
            this.screenStack = new ArrayDeque<>(10);
            this.lastPageList = new ArrayList<>(10);
        }

        public UssdPromo getUssdPromo() {
            return ussdPromo;
        }

        public void setUssdPromo(UssdPromo ussdPromo) {
            this.ussdPromo = ussdPromo;
        }

        public UssdScreen getLastUssdScreen() {
            return lastUssdScreen;
        }

        public void setLastUssdScreen(UssdScreen lastUssdScreen) {
            this.lastUssdScreen = lastUssdScreen;
        }

        public Map<String, Object> getDataMap() {
            return dataMap;
        }

        public void setDataMap(Map<String, Object> dataMap) {
            this.dataMap = dataMap;
        }

        public long getRequestStart() {
            return requestStart;
        }

        public void setRequestStart(long requestStart) {
            this.requestStart = requestStart;
        }

        public Deque<UssdScreen> getScreenStack() {
            return screenStack;
        }

        public void setScreenStack(Deque<UssdScreen> screenStack) {
            this.screenStack = screenStack;
        }

        public List<UssdPage> getLastPageList() {
            return lastPageList;
        }

        public void setLastPageList(List<UssdPage> lastPageList) {
            this.lastPageList = lastPageList;
        }

        public int getLastPageNo() {
            return lastPageNo;
        }

        public void setLastPageNo(int lastPageNo) {
            this.lastPageNo = lastPageNo;
        }

        public void clearRequestHistory() {
            lastUssdScreen = null;
            dataMap.clear();
            screenStack.clear();
        }
    }
}
