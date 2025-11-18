package com.example.qlhh.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlhh.Product;
import com.example.qlhh.ProductAdapter;
import com.example.qlhh.R;
import com.example.qlhh.data.DatabaseHelper;

import java.util.List;

public class LowStockActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<Product> lowStockList;
    private TextView txtEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_low_stock);

        recyclerView = findViewById(R.id.recyclerLowStock);
        txtEmpty = findViewById(R.id.txtEmpty);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new DatabaseHelper(this);

        // 🔹 Lấy danh sách sản phẩm có số lượng < 2
        lowStockList = dbHelper.getLowStockProducts(2.0);

        // 🔹 Nếu danh sách trống -> hiện TextView, ẩn RecyclerView
        if (lowStockList.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            txtEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }


        adapter = new ProductAdapter(lowStockList, new ProductAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Product p) {
                Toast.makeText(LowStockActivity.this,
                        "Hàng: " + p.getName(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onItemLongClick(Product p) {
                // Có thể thêm chức năng sau
            }

            @Override
            public void onImport(Product p) {
                Toast.makeText(LowStockActivity.this,
                        "Nhập/xuất chỉ thực hiện ở màn HÀNG HÓA", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onExport(Product p) {
                Toast.makeText(LowStockActivity.this,
                        "Nhập/xuất chỉ thực hiện ở màn HÀNG HÓA", Toast.LENGTH_SHORT).show();
            }
        });

        recyclerView.setAdapter(adapter);
    }
}
