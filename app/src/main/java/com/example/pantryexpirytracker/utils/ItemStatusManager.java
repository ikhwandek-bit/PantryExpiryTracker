
package com.example.pantryexpirytracker.utils;

import com.example.pantryexpirytracker.Dao.ItemsDao;

public class ItemStatusManager {

    // Check whether a status transition is allowed
    public static boolean isValidTransition(
            String currentStatus,
            String newStatus) {

        if (ItemsDao.STATUS_IN_STOCK.equals(currentStatus)) {

            return ItemsDao.STATUS_USED.equals(newStatus)
                    || ItemsDao.STATUS_DISCARDED.equals(newStatus);
        }

        return false;
    }

    // Return the new status if valid
    public static String updateStatus(
            String currentStatus,
            String newStatus) {

        if (isValidTransition(currentStatus, newStatus)) {
            return newStatus;
        }

        return currentStatus;
    }
}
