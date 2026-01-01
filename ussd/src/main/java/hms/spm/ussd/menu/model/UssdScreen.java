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

package hms.spm.ussd.menu.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlRootElement;
import java.util.List;
import java.util.Objects;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "ussdScreen")
public class UssdScreen {

    @XmlAttribute(name = "id")
    private long id;

    private String name;

    private String message;

    private String dynamicMenuClass;

    private long nextScreenId;

    @XmlElementWrapper(name = "ussdMenuItems")
    @XmlElement(name = "ussdMenuItem")
    private List<UssdMenuItem> ussdMenuItems;

    public UssdScreen() {
    }

    public UssdScreen(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDynamicMenuClass() {
        return dynamicMenuClass;
    }

    public void setDynamicMenuClass(String dynamicMenuClass) {
        this.dynamicMenuClass = dynamicMenuClass;
    }

    public long getNextScreenId() {
        return nextScreenId;
    }

    public void setNextScreenId(long nextScreenId) {
        this.nextScreenId = nextScreenId;
    }

    public List<UssdMenuItem> getUssdMenuItems() {
        return ussdMenuItems;
    }

    public void setUssdMenuItems(List<UssdMenuItem> ussdMenuItems) {
        this.ussdMenuItems = ussdMenuItems;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        UssdScreen that = (UssdScreen) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(nextScreenId, that.nextScreenId) &&
               Objects.equals(name, that.name) &&
               Objects.equals(message, that.message) &&
               Objects.equals(dynamicMenuClass, that.dynamicMenuClass);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, message, dynamicMenuClass, nextScreenId);
    }
}
