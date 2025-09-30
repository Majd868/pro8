package com.example.m11;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ImageView;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;

public class MainActivity extends AppCompatActivity {

    ListView myListView;
    ImageView bottomImage;
    TextView bottomName, bottomNote;
    Button btnAdd;

    // بيانات ديناميكية قابلة للإضافة/الحذف
    ArrayList<String> names = new ArrayList<>(Arrays.asList("تفاح", "موز", "برتقال", "عنب"));
    ArrayList<Integer> images = new ArrayList<>(Arrays.asList(
            R.drawable.apple, R.drawable.banana, R.drawable.orange, R.drawable.grape
    ));

    // خيارات صور للإضافة عبر الـ Dialog
    String[] imageNames = {"تفاح", "موز", "برتقال", "عنب", "فراولة"};
    int[] imageResList = {R.drawable.apple, R.drawable.banana, R.drawable.orange, R.drawable.grape, R.drawable.strawberry};

    MyAdapter adapter;

    private static final String KEY_SELECTED_INDEX = "selected_index";
    int selectedIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        myListView  = findViewById(R.id.myListView);
        bottomImage = findViewById(R.id.bottomImage);
        bottomName  = findViewById(R.id.bottomName);
        bottomNote  = findViewById(R.id.bottomNote);
        btnAdd      = findViewById(R.id.btnAdd);

        adapter = new MyAdapter(this, names, images);
        myListView.setAdapter(adapter);

        if (savedInstanceState != null) {
            selectedIndex = savedInstanceState.getInt(KEY_SELECTED_INDEX, -1);
            if (selectedIndex >= 0 && selectedIndex < names.size()) {
                updateBottomPanel(selectedIndex);
            }
        }

        // ضغط عادي: تحديث اللوحة السفلية
        myListView.setOnItemClickListener((parent, view, position, id) -> {
            selectedIndex = position;
            updateBottomPanel(position);
        });

        // ضغط مطوّل: حوار تأكيد حذف
        myListView.setOnItemLongClickListener((parent, view, position, id) -> {
            showDeleteConfirmDialog(position);
            return true;
        });

        // زر الإضافة: يفتح Dialog لإضافة عنصر جديد
        btnAdd.setOnClickListener(v -> showAddItemDialog());
    }

    private void updateBottomPanel(int position) {
        bottomImage.setImageResource(images.get(position));
        bottomName.setText("الاسم: " + names.get(position));
        bottomNote.setText("ملاحظة: index = " + position);
    }

    private void showDeleteConfirmDialog(int position) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_title_delete))
                .setMessage(getString(R.string.dialog_msg_delete, names.get(position)))
                .setPositiveButton(getString(R.string.yes), (dialog, which) -> {
                    names.remove(position);
                    images.remove(position);
                    adapter.notifyDataSetChanged();

                    if (selectedIndex == position) {
                        bottomImage.setImageResource(0);
                        bottomName.setText(getString(R.string.placeholder_dash));
                        bottomNote.setText(getString(R.string.placeholder_dash));
                        selectedIndex = -1;
                    } else if (selectedIndex > position) {
                        selectedIndex--;
                    }

                    Toast.makeText(this, getString(R.string.toast_deleted), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(getString(R.string.no), (dialog, which) -> dialog.dismiss())
                .show();
    }

    // حوار إضافة عنصر جديد
    private void showAddItemDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_item, null, false);
        EditText etName = dialogView.findViewById(R.id.etName);
        Spinner spinner = dialogView.findViewById(R.id.spinnerImages);

        // ملء الـ Spinner بأسماء الصور
        ArrayAdapter<String> spinAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, imageNames
        );
        spinAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinAdapter);

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_title_add))
                .setView(dialogView)
                .setPositiveButton(getString(R.string.add), (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, getString(R.string.name_required), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int pos = spinner.getSelectedItemPosition();
                    int resId = imageResList[pos];

                    // أضف للبيانات وحدث القائمة
                    names.add(name);
                    images.add(resId);
                    adapter.notifyDataSetChanged();

                    // اختيارياً: اعرضه فورًا في اللوحة السفلية
                    selectedIndex = names.size() - 1;
                    updateBottomPanel(selectedIndex);
                })
                .setNegativeButton(getString(R.string.cancel), (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_INDEX, selectedIndex);
    }}