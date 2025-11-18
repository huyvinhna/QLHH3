package com.example.qlhh.ui;

import android.database.Cursor;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlhh.CategoryAdapter;
import com.example.qlhh.R;
import com.example.qlhh.data.DatabaseHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

public class CategoryActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private CategoryAdapter adapter;
    private RecyclerView recyclerView;
    private Cursor cursor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        dbHelper = new DatabaseHelper(this);

        recyclerView = findViewById(R.id.recyclerCategory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        cursor = dbHelper.getAllCategories();

        adapter = new CategoryAdapter(cursor, new CategoryAdapter.OnCategoryClickListener() {
            @Override
            public void onEditCategory(int id, String name, String desc) {
                showEditDialog(id, name, desc);
            }

            @Override
            public void onDeleteCategory(int id) {
                showDeleteDialog(id);
            }
        });

        recyclerView.setAdapter(adapter);

        FloatingActionButton btnAdd = findViewById(R.id.btnAddCategory);
        btnAdd.setOnClickListener(v -> showAddDialog());
    }

    //       THÊM LOẠI
    private void showAddDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_category, null);

        EditText edtCode = view.findViewById(R.id.edtCatCode);
        EditText edtName = view.findViewById(R.id.edtCatName);
        EditText edtDesc = view.findViewById(R.id.edtCatDesc);

        new AlertDialog.Builder(this)
                .setTitle("Thêm loại hàng")
                .setView(view)
                .setPositiveButton("Lưu", (d, w) -> {
                    String code = edtCode.getText().toString().trim();
                    String name = edtName.getText().toString().trim();
                    String desc = edtDesc.getText().toString().trim();

                    if (code.isEmpty() || name.isEmpty()) {
                        Toast.makeText(this, "Không được bỏ trống mã và tên", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    dbHelper.insertCategory(code, name, desc);
                    refresh();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
    //        SỬA LOẠI
    private void showEditDialog(int id, String oldName, String oldDesc) {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_category, null);

        // không sửa mã loại trong dialog sửa, chỉ sửa tên & mô tả
        EditText edtName = view.findViewById(R.id.edtCatName);
        EditText edtDesc = view.findViewById(R.id.edtCatDesc);

        edtName.setText(oldName);
        edtDesc.setText(oldDesc);

        new AlertDialog.Builder(this)
                .setTitle("Sửa loại hàng")
                .setView(view)
                .setPositiveButton("Lưu", (d, w) -> {
                    String name = edtName.getText().toString().trim();
                    String desc = edtDesc.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(this, "Tên không được bỏ trống", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    dbHelper.updateCategory(id, name, desc);
                    refresh();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
    //        XÓA LOẠI
    private void showDeleteDialog(int id) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa loại hàng")
                .setMessage("Bạn có chắc muốn xóa loại hàng này?")
                .setPositiveButton("Xóa", (d, w) -> {
                    dbHelper.deleteCategory(id);
                    refresh();
                    Toast.makeText(this, "Đã xóa!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
    //   REFRESH LẠI DANH SÁCH
    private void refresh() {
        cursor = dbHelper.getAllCategories();
        adapter.swapCursor(cursor);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cursor != null) cursor.close();
        if (dbHelper != null) dbHelper.close();
    }
}
