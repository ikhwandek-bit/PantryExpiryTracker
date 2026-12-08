package com.example.pantryexpirytracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.pantryexpirytracker.Dao.ItemsDao;
import com.example.pantryexpirytracker.model.Item;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ListView listViewItems;
    private TextView tvEmpty;
    private FloatingActionButton fabAddItem;
    private ItemsDao itemsDao;
    private List<Item> itemList;

    private final ActivityResultLauncher<Intent> addEditItemLauncher = registerForActivityResult(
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

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        itemsDao = new ItemsDao(this);

        listViewItems = findViewById(R.id.list_view_items);
        tvEmpty = findViewById(R.id.tv_empty);
        fabAddItem = findViewById(R.id.fab_add_item);

        fabAddItem.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditItemActivity.class);
            addEditItemLauncher.launch(intent);
        });

        listViewItems.setOnItemClickListener((parent, view, position, id) -> {
            if (itemList != null && position < itemList.size()) {
                Item item = itemList.get(position);
                Intent intent = new Intent(MainActivity.this, AddEditItemActivity.class);
                intent.putExtra(AddEditItemActivity.EXTRA_ITEM_ID, item.id);
                addEditItemLauncher.launch(intent);
            }
        });

        loadItems();
    }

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
                String unit = item.unit != null ? item.unit : "pcs";
                displayStrings.add(item.name + " (" + item.quantity + " " + unit + ") - Expires: " + item.expiryDate);
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_list_item_1, displayStrings);
            listViewItems.setAdapter(adapter);
        }
    }
}