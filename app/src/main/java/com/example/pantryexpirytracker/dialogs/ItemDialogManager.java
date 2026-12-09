
package com.example.pantryexpirytracker.dialogs;

import android.app.AlertDialog;
import android.content.Context;

public class ItemDialogManager {

    // Interface for communicating with Activity
    public interface OnItemActionListener {

        void onDeleteConfirmed(long itemId, String itemName);

        void onAddToShoppingListConfirmed(
                long itemId, String itemName);
    }

    // Delete confirmation dialog
    public static void showDeleteConfirmation(
            Context context,
            long itemId,
            String itemName,
            OnItemActionListener listener) {

        new AlertDialog.Builder(context)
                .setTitle("Delete Item?")
                .setMessage("Are you sure you want to delete "
                        + itemName + " from your pantry?")

                .setPositiveButton("Delete", (dialog, which) -> {
                    listener.onDeleteConfirmed(itemId, itemName);
                })

                .setNegativeButton("Cancel", null)
                .show();
    }

    // Add to shopping list confirmation dialog
    public static void showAddToShoppingListConfirmation(
            Context context,
            long itemId,
            String itemName,
            OnItemActionListener listener) {

        new AlertDialog.Builder(context)
                .setTitle("Add to Shopping List?")
                .setMessage("Do you want to add "
                        + itemName + " to your shopping list?")

                .setPositiveButton("Add", (dialog, which) -> {
                    listener.onAddToShoppingListConfirmed(
                            itemId, itemName);
                })

                .setNegativeButton("Cancel", null)
                .show();
    }
}
