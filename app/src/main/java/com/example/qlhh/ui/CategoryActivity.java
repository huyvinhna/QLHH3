package com.example.qlhh.ui;

import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlhh.R;
import com.example.qlhh.data.DatabaseHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import android.widget.EditText;
import android.view.View;
import android.widget.Toast;
import android.database.Cursor;

public class CategoryActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private CategoryAdapter adapter;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerCategories);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new CategoryAdapter(this, dbHelper.getAllCategories());
        recyclerView.setAdapter(adapter);

        FloatingActionButton btnAdd = findViewById(R.id.btnAddCategory);
        btnAdd.setOnClickListener(v -> showAddDialog());
    }

    private void showAddDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_category, null);
        EditText edtCode = dialogView.findViewById(R.id.edtCatCode);
        EditText edtName = dialogView.findViewById(R.id.edtCatName);
        EditText edtDesc = dialogView.findViewById(R.id.edtCatDesc);

        new AlertDialog.Builder(this)
                .setTitle("Thêm loại hàng")
                .setView(dialogView)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String code = edtCode.getText().toString().trim();
                    String name = edtName.getText().toString().trim();
                    String desc = edtDesc.getText().toString().trim();
                    if (!code.isEmpty() && !name.isEmpty()) {
                        dbHelper.insertCategory(code, name, desc);
                        adapter.swapCursor(dbHelper.getAllCategories());
                        Toast.makeText(this, "Đã thêm!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
