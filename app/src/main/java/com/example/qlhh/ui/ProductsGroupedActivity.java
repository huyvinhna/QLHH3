package com.example.qlhh.ui;

import android.database.Cursor;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlhh.GroupedProductAdapter;
import com.example.qlhh.Product;
import com.example.qlhh.R;
import com.example.qlhh.data.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class ProductsGroupedActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private GroupedProductAdapter adapter;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products_grouped);

        recyclerView = findViewById(R.id.recyclerGrouped);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db = new DatabaseHelper(this);

        List<GroupedProductAdapter.RowItem> items = buildGroupedList();
        adapter = new GroupedProductAdapter(items);
        recyclerView.setAdapter(adapter);
    }

    private List<GroupedProductAdapter.RowItem> buildGroupedList() {
        List<GroupedProductAdapter.RowItem> items = new ArrayList<>();

        Cursor c = db.getAllCategories();
        if (c != null && c.moveToFirst()) {
            do {
                int catId = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_CAT_ID));
                String catName = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_CAT_NAME));

                // Thêm header loại
                items.add(new GroupedProductAdapter.RowItem(catName));

                // Thêm các product thuộc loại này
                List<Product> products = db.getProductsByCategory(catId);
                for (Product p : products) {
                    items.add(new GroupedProductAdapter.RowItem(p));
                }
            } while (c.moveToNext());
            c.close();
        }

        return items;
    }
}
