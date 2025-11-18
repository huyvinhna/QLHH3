package com.example.qlhh.ui;

import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlhh.R;
import com.example.qlhh.data.DatabaseHelper;
import com.example.qlhh.Product;
import com.example.qlhh.ProductAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import android.widget.EditText;
import android.view.View;
import android.widget.Toast;
import android.database.Cursor;
import android.widget.Spinner;
import android.widget.ArrayAdapter;

import java.util.ArrayList;
import java.util.List;

public class ProductActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ProductAdapter adapter;
    private RecyclerView recyclerView;
    private List<Product> productList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product);

        dbHelper = new DatabaseHelper(this);

        recyclerView = findViewById(R.id.recyclerProducts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        productList = dbHelper.getAllProducts();

        // Adapter với 4 callback: click, long click, nhập, xuất
        adapter = new ProductAdapter(productList, new ProductAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Product p) {
                Toast.makeText(ProductActivity.this, "Chọn: " + p.getName(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onItemLongClick(Product p) {
                showDeleteDialog(p);
            }

            @Override
            public void onImport(Product p) {
                showQuantityDialog(p, true);   // true = Nhập (tăng số lượng)
            }

            @Override
            public void onExport(Product p) {
                showQuantityDialog(p, false);  // false = Xuất (giảm số lượng)
            }
        });

        recyclerView.setAdapter(adapter);

        FloatingActionButton btnAdd = findViewById(R.id.btnAddProduct);
        btnAdd.setOnClickListener(v -> showAddDialog());
    }

    // --------------------------------------
    //       Dialog thêm sản phẩm
    // --------------------------------------
    private void showAddDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_product, null);
        EditText edtCode = dialogView.findViewById(R.id.edtProCode);
        EditText edtName = dialogView.findViewById(R.id.edtProName);
        EditText edtInitQty = dialogView.findViewById(R.id.edtProQty);      // Số lượng ban đầu
        EditText edtCurQty  = dialogView.findViewById(R.id.edtProPrice);    // Số lượng hiện tại
        EditText edtDesc    = dialogView.findViewById(R.id.edtProDesc);     // Mô tả (nếu có)
        Spinner spnCategory = dialogView.findViewById(R.id.spnCategory);

        // 1. Lấy danh sách loại hàng từ DB
        Cursor c = dbHelper.getAllCategories();
        List<Integer> categoryIds = new ArrayList<>();
        List<String> categoryNames = new ArrayList<>();

        if (c != null) {
            while (c.moveToNext()) {
                int id = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_CAT_ID));
                String name = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_CAT_NAME));
                categoryIds.add(id);
                categoryNames.add(name);
            }
            c.close();
        }

        if (categoryIds.isEmpty()) {
            Toast.makeText(this, "Chưa có loại hàng, hãy thêm loại trước!", Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categoryNames
        );
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCategory.setAdapter(catAdapter);

        // 2. Tạo dialog thêm sản phẩm
        new AlertDialog.Builder(this)
                .setTitle("Thêm hàng hoá")
                .setView(dialogView)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String code    = edtCode.getText().toString().trim();
                    String name    = edtName.getText().toString().trim();
                    String initStr = edtInitQty.getText().toString().trim();   // ban đầu
                    String curStr  = edtCurQty.getText().toString().trim();    // hiện tại
                    String desc    = edtDesc.getText().toString().trim();

                    if (code.isEmpty() || name.isEmpty() ||
                            initStr.isEmpty() || curStr.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        double initQty = Double.parseDouble(initStr);
                        double curQty  = Double.parseDouble(curStr);

                        int selectedPos = spnCategory.getSelectedItemPosition();
                        int categoryId  = categoryIds.get(selectedPos);

                        dbHelper.insertProduct(code, name, categoryId,
                                initQty,        // số lượng ban đầu
                                curQty,         // số lượng hiện tại
                                desc);          // mô tả

                        refreshList();
                        Toast.makeText(this, "Đã thêm sản phẩm!", Toast.LENGTH_SHORT).show();
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Số lượng không hợp lệ", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }


    // --------------------------------------
    //  Dialog nhập / xuất số lượng (dùng chung)
    // --------------------------------------
    private void showQuantityDialog(Product p, boolean isImport) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_quantity, null);
        EditText edtQty = dialogView.findViewById(R.id.edtNewQuantity);

        String title = isImport ? "Nhập thêm hàng" : "Xuất hàng";

        AlertDialog dialog = new AlertDialog.Builder(ProductActivity.this)
                .setTitle(title)
                .setView(dialogView)
                .setPositiveButton("Lưu", null)     // tạo nút nhưng CHƯA gán hành động đóng
                .setNegativeButton("Hủy", (d, w) -> d.dismiss())
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {

                String qtyStr = edtQty.getText().toString().trim();
                if (qtyStr.isEmpty()) {
                    edtQty.setError("Vui lòng nhập số lượng!");
                    Toast.makeText(ProductActivity.this, "Vui lòng nhập số lượng!", Toast.LENGTH_SHORT).show();
                    return; // KHÔNG đóng dialog
                }

                try {
                    double amount = Double.parseDouble(qtyStr);
                    if (amount <= 0) {
                        edtQty.setError("Số lượng phải > 0");
                        Toast.makeText(ProductActivity.this, "Số lượng phải > 0", Toast.LENGTH_SHORT).show();
                        return;
                    }

                   // KIỂM TRA TRƯỜNG HỢP XUẤT
                    if (!isImport) {  // xuất hàng
                        if (amount > p.getCurrentQuantity()) {
                            edtQty.setError("Số lượng không đủ");
                            Toast.makeText(ProductActivity.this, "Số lượng không đủ!", Toast.LENGTH_SHORT).show();
                            return;     //  không cho đóng dialog, không trừ
                        }
                    }

                    // Nhập: +amount, Xuất: -amount
                    double delta = isImport ? amount : -amount;

                    dbHelper.changeProductQuantity(p.getId(), delta);
                    refreshList();
                    Toast.makeText(ProductActivity.this, "Đã cập nhật!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss(); // chỉ đóng khi mọi thứ OK

                } catch (NumberFormatException e) {
                    edtQty.setError("Số lượng không hợp lệ");
                    Toast.makeText(ProductActivity.this, "Số lượng không hợp lệ!", Toast.LENGTH_SHORT).show();
                }

            });
        });

        dialog.show();
    }




    // --------------------------------------
    //      Làm mới danh sách
    // --------------------------------------
    private void refreshList() {
        productList.clear();
        productList.addAll(dbHelper.getAllProducts());
        adapter.notifyDataSetChanged();
    }

    // --------------------------------------
    //        Xóa sản phẩm
    // --------------------------------------
    private void showDeleteDialog(Product p) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa sản phẩm")
                .setMessage("Bạn có chắc muốn xóa " + p.getName() + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    dbHelper.deleteProduct(p.getId());
                    refreshList();
                    Toast.makeText(this, "Đã xóa!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
