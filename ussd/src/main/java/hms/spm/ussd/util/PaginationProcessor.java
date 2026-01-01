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

package hms.spm.ussd.util;

import hms.spm.ussd.menu.UssdPage;
import hms.spm.ussd.menu.model.UssdMenuItem;
import hms.spm.ussd.menu.model.UssdScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Created by kusala on 1/21/16.
 */
public class PaginationProcessor {
    private static final Logger logger = LoggerFactory.getLogger(PaginationProcessor.class);
    private final static String NEXT_OPTION = "91 -Next\n";
    private final static String BACK_OPTION = "99 -Back\n";

    public static List<UssdPage> paginate(final UssdScreen ussdScreen, final List<UssdMenuItem> menuItems,
                                          final int maxUssdCharacters) {
        List<UssdPage> pageList = new ArrayList<>();

        if (menuItems == null || menuItems.isEmpty()) {
            UssdPage ussdPage = prepareCurrentPage(ussdScreen, menuItems, 1);
            pageList.add(ussdPage);

            return pageList;
        }

        Collections.sort(menuItems, UssdMenuItem.menuItemComparator);

        String fixedMessage = ussdScreen.getMessage();

        int nextCount = NEXT_OPTION.length();
        int backCount = BACK_OPTION.length();
        int fixedCount = (fixedMessage.trim() + "\n\n\n").length() + backCount;

        int currentPageStartIndex = 0;
        int currentPageLastIndex = 0;
        int pageNo = 0;
        UssdPage ussdPage;

        UssdMenuItem itemDto;
        String menuItemString;

        boolean hasMorePages = true;

        int fixedCountWithNext = fixedCount + nextCount;
        int fixedCountWithoutNext = fixedCount;
        int menuId = 0;
        int dynamicCount = 0;
        int maxFittingIndex = 0;
        int menuItemLength = 0;

        UssdMenuItem nextMenuItem = new UssdMenuItem(0, "91", "Next");
        UssdMenuItem backMenuItem = new UssdMenuItem(0, "99", "Back");

        if (fixedCountWithNext >= maxUssdCharacters) {
            logger.error("Static page content length [{}] exceeds max length [{}]", fixedCountWithNext,
                    maxUssdCharacters);
            return pageList;
        }

        while (hasMorePages) {

            List<UssdMenuItem> selectedItems = new ArrayList<>();

            for (int j = currentPageStartIndex; j < menuItems.size(); j++) {

                if (fixedCountWithoutNext + dynamicCount > maxUssdCharacters) {
                    logger.error("Menu item length with fixed header [{}] exceeds max page length [{}]",
                            fixedCountWithoutNext + dynamicCount, maxFittingIndex);
                    hasMorePages = false;
                }

                itemDto = menuItems.get(j);
                menuId = j + 1;
                menuItemString = menuId + " -" + itemDto.getLabel().trim() + "\n";

                menuItemLength = menuItemString.length();
                if (menuItemLength >= maxUssdCharacters) {
                    maxFittingIndex = j;
                    continue;
                }

                dynamicCount += menuItemLength;
                if (fixedCountWithNext + dynamicCount <= maxUssdCharacters) {
                    currentPageLastIndex = j;
                    maxFittingIndex = j;

                    selectedItems.add(menuItems.get(j));
                    continue;
                }

                if (fixedCountWithoutNext + dynamicCount <= maxUssdCharacters) {
                    maxFittingIndex = j;
                    if (maxFittingIndex == menuItems.size() - 1) {
                        selectedItems.add(menuItems.get(j));
                    } else {
                        break;
                    }
                } else {
                    break;
                }
            }

            if (maxFittingIndex == menuItems.size() - 1) {
                currentPageLastIndex = maxFittingIndex;
                hasMorePages = false;
            } else {
                selectedItems.add(nextMenuItem);
            }

            pageNo++;
            if (ussdScreen.getId() != 1 || pageNo != 1) { // do not add back item to first screen
                selectedItems.add(backMenuItem);
            }
            ussdPage = prepareCurrentPage(ussdScreen, selectedItems, pageNo);
            pageList.add(ussdPage);

            currentPageStartIndex = currentPageLastIndex + 1;

            dynamicCount = 0;
        }

        return pageList;
    }

    private static UssdPage prepareCurrentPage(UssdScreen ussdScreen, List<UssdMenuItem> selectedItems, int pageNo) {
        UssdPage ussdPage = new UssdPage();
        ussdPage.setMessage(ussdScreen.getMessage());
        ussdPage.setName(ussdScreen.getName() + "_page-" + pageNo);
        ussdPage.setPageNo(pageNo);

        ussdPage.setMenuItems(selectedItems);

        return ussdPage;
    }

}
