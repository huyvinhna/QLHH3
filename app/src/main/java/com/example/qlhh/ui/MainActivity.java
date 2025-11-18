package com.example.qlhh;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.qlhh.ui.LowStockActivity;
import com.example.qlhh.ui.ProductActivity;
import com.example.qlhh.ui.CategoryActivity;
import com.example.qlhh.ui.ProductsGroupedActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnProduct = findViewById(R.id.btnProduct);
        Button btnCategory = findViewById(R.id.btnCategory);
        Button btnProductsByCategory = findViewById(R.id.btnProductsByCategory);
        Button btnLowStock = findViewById(R.id.btnLowStock);

        btnProduct.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ProductActivity.class)));

        btnCategory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CategoryActivity.class)));

        btnProductsByCategory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ProductsGroupedActivity.class)));
        btnLowStock.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, LowStockActivity.class)));
    }
}
