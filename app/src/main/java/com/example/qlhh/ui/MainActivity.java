package com.example.qlhh.ui;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

import com.example.qlhh.Product;
import com.example.qlhh.R;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnProduct = findViewById(R.id.btnProduct);
        Button btnCategory = findViewById(R.id.btnCategory);

        btnProduct.setOnClickListener(v -> {
            startActivity(new Intent(this, ProductActivity.class));
        });

        btnCategory.setOnClickListener(v -> {
            startActivity(new Intent(this, CategoryActivity.class));
        });
    }
}
