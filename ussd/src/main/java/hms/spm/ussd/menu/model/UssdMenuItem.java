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

import org.apache.commons.lang.StringUtils;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlValue;
import java.util.Comparator;
import java.util.Objects;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "ussdMenuItem")
public class UssdMenuItem {

    @XmlAttribute(name = "id")
    private long id;

    @XmlAttribute(name = "menuId")
    private String menuId;

    @XmlValue
    private String label;

    @XmlAttribute(name = "nextScreenId")
    private long nextScreenId;

    public UssdMenuItem() {
    }

    public UssdMenuItem(long id, String menuId, String label) {
        this.id = id;
        this.menuId = menuId;
        this.label = label;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getMenuId() {
        return menuId;
    }

    public void setMenuId(String menuId) {
        this.menuId = menuId;
    }

    public static Comparator<UssdMenuItem> getMenuItemComparator() {
        return menuItemComparator;
    }

    public static void setMenuItemComparator(Comparator<UssdMenuItem> menuItemComparator) {
        UssdMenuItem.menuItemComparator = menuItemComparator;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public long getNextScreenId() {
        return nextScreenId;
    }

    public void setNextScreenId(long nextScreenId) {
        this.nextScreenId = nextScreenId;
    }

    /**
     * Comparator for sorting menu items based on the menu id. String will be added to the top and numeric values to the
     * bottom in ascending order
     */
    public static Comparator<UssdMenuItem> menuItemComparator = new Comparator<UssdMenuItem>() {
        public int compare(UssdMenuItem s1, UssdMenuItem s2) {
            String menuId1 = s1.getMenuId().trim();
            String menuId2 = s2.getMenuId().trim();

            menuId1 = "00".equals(menuId1) ? "90" : menuId1;
            menuId2 = "00".equals(menuId2) ? "90" : menuId2;

            if (StringUtils.isNumeric(menuId1) && StringUtils.isNumeric(menuId2)) {
                return Integer.parseInt(menuId1) - Integer.parseInt(menuId2);
            } else if (StringUtils.isNumeric(menuId1) && !StringUtils.isNumeric(menuId2)) {
                return menuId2.compareTo(menuId1);
            } else if (!StringUtils.isNumeric(menuId1) && StringUtils.isNumeric(menuId2)) {
                return menuId2.compareTo(menuId1);
            } else {//Strings
                return menuId1.compareTo(menuId2);
            }
        }
    };

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        UssdMenuItem that = (UssdMenuItem) o;
        return Objects.equals(menuId, that.menuId) && Objects.equals(label, that.label);
    }

}
