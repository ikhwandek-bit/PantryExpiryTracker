package com.example.pantryexpirytracker;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.pantryexpirytracker.Dao.CategoriesDao;
import com.example.pantryexpirytracker.Dao.ItemsDao;
import com.example.pantryexpirytracker.model.Category;
import com.example.pantryexpirytracker.model.Item;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddEditItemActivity extends AppCompatActivity {

    public static final String EXTRA_ITEM_ID = "com.example.pantryexpirytracker.EXTRA_ITEM_ID";

    private MaterialToolbar toolbar;
    private TextInputLayout tilItemName, tilQuantity, tilUnit, tilExpiryDate;
    private TextInputEditText etItemName, etQuantity, etUnit, etExpiryDate;
    private Spinner spinnerCategory, spinnerStorage;
    private MaterialButton btnSave;

    private CategoriesDao categoriesDao;
    private ItemsDao itemsDao;
    private List<Category> categoryList;
    private long itemId = -1;
    private boolean isEditMode = false;
    private Calendar calendar;
    private SimpleDateFormat dateFormat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_item);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.addEditItem), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        categoriesDao = new CategoriesDao(this);
        itemsDao = new ItemsDao(this);
        calendar = Calendar.getInstance();
        dateFormat = new SimpleDateFormat(ItemsDao.DATE_PATTERN, Locale.US);

        initViews();
        setupToolbar();
        loadCategories();
        setupStorageSpinner();
        setupDatePicker();
        checkIntentAndSetupMode();

        btnSave.setOnClickListener(v -> saveItem());
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tilItemName = findViewById(R.id.til_item_name);
        tilQuantity = findViewById(R.id.til_quantity);
        tilUnit = findViewById(R.id.til_unit);
        tilExpiryDate = findViewById(R.id.til_expiry_date);
        etItemName = findViewById(R.id.et_item_name);
        etQuantity = findViewById(R.id.et_quantity);
        etUnit = findViewById(R.id.et_unit);
        etExpiryDate = findViewById(R.id.et_expiry_date);
        spinnerCategory = findViewById(R.id.spinner_category);
        spinnerStorage = findViewById(R.id.spinner_storage);
        btnSave = findViewById(R.id.btn_save);
    }

    private void setupToolbar() {
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadCategories() {
        categoryList = categoriesDao.getAll();
        List<String> categoryNames = new ArrayList<>();
        for (Category cat : categoryList) {
            categoryNames.add(cat.name);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categoryNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupStorageSpinner() {
        String[] storageLocations = {"Pantry", "Fridge", "Freezer"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, storageLocations);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStorage.setAdapter(adapter);
    }

    private void setupDatePicker() {
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            etExpiryDate.setText(dateFormat.format(calendar.getTime()));
            tilExpiryDate.setError(null);
        };

        View.OnClickListener openDatePicker = v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    AddEditItemActivity.this,
                    dateSetListener,
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        };

        etExpiryDate.setOnClickListener(openDatePicker);
        tilExpiryDate.setEndIconOnClickListener(openDatePicker);
    }

    private void checkIntentAndSetupMode() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(EXTRA_ITEM_ID)) {
            itemId = intent.getLongExtra(EXTRA_ITEM_ID, -1);
            if (itemId != -1) {
                isEditMode = true;
                toolbar.setTitle(R.string.edit_item_title);
                btnSave.setText(R.string.btn_save_update);
                loadItemData(itemId);
            }
        }

        if (!isEditMode) {
            toolbar.setTitle(R.string.add_item_title);
            btnSave.setText(R.string.btn_save_add);
        }
    }

    private void loadItemData(long id) {
        Item item = itemsDao.getById(id);
        if (item != null) {
            etItemName.setText(item.name);
            etQuantity.setText(String.valueOf(item.quantity));
            etUnit.setText(item.unit != null ? item.unit : "pcs");
            etExpiryDate.setText(item.expiryDate);

            // Select storage location
            if (item.storage != null) {
                String[] locations = {"Pantry", "Fridge", "Freezer"};
                for (int i = 0; i < locations.length; i++) {
                    if (locations[i].equalsIgnoreCase(item.storage)) {
                        spinnerStorage.setSelection(i);
                        break;
                    }
                }
            }

            // Set date calendar instance to item's date
            try {
                Date date = dateFormat.parse(item.expiryDate);
                if (date != null) {
                    calendar.setTime(date);
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }

            // Select category in spinner by categoryId
            if (categoryList != null) {
                for (int i = 0; i < categoryList.size(); i++) {
                    if (categoryList.get(i).id == item.categoryId) {
                        spinnerCategory.setSelection(i);
                        break;
                    }
                }
            }
        }
    }

    private void saveItem() {
        // Clear previous errors
        tilItemName.setError(null);
        tilQuantity.setError(null);
        tilExpiryDate.setError(null);

        String name = etItemName.getText() != null ? etItemName.getText().toString().trim() : "";
        String quantityStr = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "";
        String unit = etUnit.getText() != null ? etUnit.getText().toString().trim() : "pcs";
        String expiryDate = etExpiryDate.getText() != null ? etExpiryDate.getText().toString().trim() : "";
        String storage = spinnerStorage.getSelectedItem() != null ? spinnerStorage.getSelectedItem().toString() : "Pantry";

        int selectedCategoryPosition = spinnerCategory.getSelectedItemPosition();
        long categoryId = -1;
        if (categoryList != null && selectedCategoryPosition >= 0 && selectedCategoryPosition < categoryList.size()) {
            categoryId = categoryList.get(selectedCategoryPosition).id;
        }

        boolean isValid = true;

        // Validation 1: Item Name required
        if (TextUtils.isEmpty(name)) {
            tilItemName.setError(getString(R.string.err_item_name_empty));
            isValid = false;
        }

        // Validation 2: Quantity required and > 0
        int quantity = 0;
        if (TextUtils.isEmpty(quantityStr)) {
            tilQuantity.setError(getString(R.string.err_quantity_invalid));
            isValid = false;
        } else {
            try {
                quantity = Integer.parseInt(quantityStr);
                if (quantity <= 0) {
                    tilQuantity.setError(getString(R.string.err_quantity_invalid));
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                tilQuantity.setError(getString(R.string.err_quantity_invalid));
                isValid = false;
            }
        }

        // Validation 3: Category selected
        if (categoryId == -1) {
            Toast.makeText(this, R.string.err_category_empty, Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        // Validation 4: Expiry Date required & must be today or future date
        if (TextUtils.isEmpty(expiryDate)) {
            tilExpiryDate.setError(getString(R.string.err_date_empty));
            isValid = false;
        } else {
            try {
                Date selectedDate = dateFormat.parse(expiryDate);
                // Zero out time for today's date comparison
                Calendar todayCal = Calendar.getInstance();
                todayCal.set(Calendar.HOUR_OF_DAY, 0);
                todayCal.set(Calendar.MINUTE, 0);
                todayCal.set(Calendar.SECOND, 0);
                todayCal.set(Calendar.MILLISECOND, 0);

                if (selectedDate != null && selectedDate.before(todayCal.getTime())) {
                    tilExpiryDate.setError(getString(R.string.err_date_past));
                    isValid = false;
                }
            } catch (ParseException e) {
                tilExpiryDate.setError(getString(R.string.err_date_empty));
                isValid = false;
            }
        }

        if (!isValid) {
            return;
        }

        if (isEditMode) {
            Item item = new Item(itemId, categoryId, name, quantity, unit, storage, expiryDate, ItemsDao.STATUS_IN_STOCK);
            int rows = itemsDao.update(item);
            if (rows > 0) {
                Toast.makeText(this, R.string.msg_item_updated, Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Failed to update item", Toast.LENGTH_SHORT).show();
            }
        } else {
            Item item = new Item(categoryId, name, quantity, unit, storage, expiryDate, ItemsDao.STATUS_IN_STOCK);
            long newId = itemsDao.insert(item);
            if (newId != -1) {
                Toast.makeText(this, R.string.msg_item_added, Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Failed to add item", Toast.LENGTH_SHORT).show();
            }
        }
    }
}