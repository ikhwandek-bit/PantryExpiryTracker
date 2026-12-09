
package com.example.pantryexpirytracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.pantryexpirytracker.Dao.ItemsDao;
import com.example.pantryexpirytracker.Dao.ShoppingListDao;
import com.example.pantryexpirytracker.dialogs.ItemDialogManager;
import com.example.pantryexpirytracker.model.Item;
import com.example.pantryexpirytracker.utils.ItemStatusManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity
        implements ItemDialogManager.OnItemActionListener {

    private ListView listViewItems;
    private TextView tvEmpty;
    private FloatingActionButton fabAddItem;

    private ItemsDao itemsDao;
    private ShoppingListDao shoppingListDao;

    private List<Item> itemList;

    private final ActivityResultLauncher<Intent> addEditItemLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            loadItems();
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom);

                    return insets;
                });

        // Initialize database access objects
        itemsDao = new ItemsDao(this);
        shoppingListDao = new ShoppingListDao(this);

        listViewItems = findViewById(R.id.list_view_items);
        tvEmpty = findViewById(R.id.tv_empty);
        fabAddItem = findViewById(R.id.fab_add_item);

        // Add new pantry item
        fabAddItem.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AddEditItemActivity.class);

            addEditItemLauncher.launch(intent);
        });

        // Normal click: open item editing screen
        listViewItems.setOnItemClickListener(
                (parent, view, position, id) -> {

                    if (itemList != null && position < itemList.size()) {

                        Item item = itemList.get(position);

                        Intent intent = new Intent(
                                MainActivity.this,
                                AddEditItemActivity.class);

                        intent.putExtra(
                                AddEditItemActivity.EXTRA_ITEM_ID,
                                item.id);

                        addEditItemLauncher.launch(intent);
                    }
                });

        // Long press: display item actions
        listViewItems.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    if (itemList != null && position < itemList.size()) {

                        Item item = itemList.get(position);
                        showItemActions(item);
                    }

                    return true;
                });

        loadItems();
    }

    // Display available actions for a pantry item
    private void showItemActions(Item item) {

        String[] actions = {
                "Delete Item",
                "Add to Shopping List",
                "Mark as Used",
                "Discard Item"
        };

        new AlertDialog.Builder(this)
                .setTitle(item.name + " - Choose Action")
                .setItems(actions, (dialog, which) -> {

                    switch (which) {

                        case 0:
                            ItemDialogManager.showDeleteConfirmation(
                                    this,
                                    item.id,
                                    item.name,
                                    this);
                            break;

                        case 1:
                            ItemDialogManager.showAddToShoppingListConfirmation(
                                    this,
                                    item.id,
                                    item.name,
                                    this);
                            break;

                        case 2:
                            changeItemStatus(
                                    item,
                                    ItemsDao.STATUS_USED);
                            break;

                        case 3:
                            changeItemStatus(
                                    item,
                                    ItemsDao.STATUS_DISCARDED);
                            break;
                    }
                })
                .show();
    }

    // Handle confirmed item deletion
    @Override
    public void onDeleteConfirmed(long itemId, String itemName) {

        boolean deleted = itemsDao.delete(itemId);

        if (deleted) {

            Toast.makeText(this,
                    itemName + " deleted successfully",
                    Toast.LENGTH_SHORT).show();

            loadItems();

        } else {

            Toast.makeText(this,
                    "Unable to delete item",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Handle confirmed addition to shopping list
    @Override
    public void onAddToShoppingListConfirmed(
            long itemId, String itemName) {

        Item item = itemsDao.getById(itemId);

        if (item == null) {

            Toast.makeText(this,
                    "Item no longer exists",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        long result = shoppingListDao.add(
                item.name,
                item.quantity,
                item.id);

        if (result != -1) {

            Toast.makeText(this,
                    itemName + " added to shopping list",
                    Toast.LENGTH_SHORT).show();

        } else {

            Toast.makeText(this,
                    "Unable to add item to shopping list",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Handle item status transitions
    private void changeItemStatus(Item item, String newStatus) {

        // Validate the transition
        if (!ItemStatusManager.isValidTransition(
                item.status, newStatus)) {

            Toast.makeText(this,
                    "Invalid item status transition",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        // Update status in SQLite
        boolean updated = itemsDao.transitionStatus(
                item.id, newStatus);

        if (updated) {

            Toast.makeText(this,
                    item.name + " marked as " + newStatus,
                    Toast.LENGTH_SHORT).show();

            loadItems();

        } else {

            Toast.makeText(this,
                    "Unable to update item status",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Load and display in-stock pantry items
    private void loadItems() {

        itemList = itemsDao.getInStockSorted();

        if (itemList == null || itemList.isEmpty()) {

            tvEmpty.setVisibility(View.VISIBLE);
            listViewItems.setVisibility(View.GONE);

        } else {

            tvEmpty.setVisibility(View.GONE);
            listViewItems.setVisibility(View.VISIBLE);

            List<String> displayStrings = new ArrayList<>();

            for (Item item : itemList) {

                String unit = item.unit != null
                        ? item.unit : "pcs";

                displayStrings.add(
                        item.name + " (" + item.quantity + " "
                                + unit + ") - Expires: "
                                + item.expiryDate);
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_list_item_1,
                    displayStrings);

            listViewItems.setAdapter(adapter);
        }
    }
}
