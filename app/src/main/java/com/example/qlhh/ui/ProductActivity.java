package com.example.qlhh.ui;

import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qlhh.R;
import com.example.qlhh.data.DatabaseHelper;
import com.example.qlhh.Product;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import android.widget.EditText;
import android.view.View;
import android.widget.Toast;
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
        adapter = new ProductAdapter(productList, new ProductAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Product p) {
                Toast.makeText(ProductActivity.this, "Chọn: " + p.getName(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onItemLongClick(Product p) {
                showDeleteDialog(p);
            }
        });

        recyclerView.setAdapter(adapter);

        FloatingActionButton btnAdd = findViewById(R.id.btnAddProduct);
        btnAdd.setOnClickListener(v -> showAddDialog());
    }

    private void showAddDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_product, null);
        EditText edtCode = dialogView.findViewById(R.id.edtProCode);
        EditText edtName = dialogView.findViewById(R.id.edtProName);
        EditText edtQty = dialogView.findViewById(R.id.edtProQty);
        EditText edtPrice = dialogView.findViewById(R.id.edtProPrice);

        new AlertDialog.Builder(this)
                .setTitle("Thêm hàng hoá")
                .setView(dialogView)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String code = edtCode.getText().toString().trim();
                    String name = edtName.getText().toString().trim();
                    String qtyStr = edtQty.getText().toString().trim();
                    String priceStr = edtPrice.getText().toString().trim();

                    if (!code.isEmpty() && !name.isEmpty() && !qtyStr.isEmpty() && !priceStr.isEmpty()) {
                        try {
                            double qty = Double.parseDouble(qtyStr);
                            double price = Double.parseDouble(priceStr);

                            dbHelper.insertProduct(code, name, 1, qty, qty, priceStr); // category_id tạm = 1
                            refreshList();
                            Toast.makeText(this, "Đã thêm sản phẩm!", Toast.LENGTH_SHORT).show();
                        } catch (NumberFormatException e) {
                            Toast.makeText(this, "Số lượng hoặc giá không hợp lệ", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void refreshList() {
        productList.clear();
        productList.addAll(dbHelper.getAllProducts());
        adapter.notifyDataSetChanged();
    }

    private void showDeleteDialog(Product p) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa sản phẩm")
                .setMessage("Bạn có chắc muốn xóa " + p.getName() + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    dbHelper.getWritableDatabase().delete("product", "id=?",
                            new String[]{String.valueOf(p.getId())});
                    refreshList();
                    Toast.makeText(this, "Đã xóa!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
