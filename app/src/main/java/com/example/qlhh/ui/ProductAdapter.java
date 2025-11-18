package com.example.qlhh;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> productList;
    private OnItemClickListener listener;

    // 👉 Interface callback cho Activity
    public interface OnItemClickListener {
        void onItemClick(Product p);        // click bình thường trên item
        void onItemLongClick(Product p);    // giữ lâu để xóa
        void onImport(Product p);           // bấm nút "Nhập"
        void onExport(Product p);           // bấm nút "Xuất"
    }

    public ProductAdapter(List<Product> productList, OnItemClickListener listener) {
        this.productList = productList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product p = productList.get(position);
        if (p == null) return;

        holder.txtName.setText(p.getName());
        //  Hiển thị RÕ là “Số lượng hiện tại”
        holder.txtQty.setText("Số lượng hiện tại: " + p.getCurrentQuantity());

        // Click vào item
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(p);
            }
        });

        // Long click để xóa
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onItemLongClick(p);
            }
            return true;
        });

        // Nút Nhập
        holder.btnImport.setOnClickListener(v -> {
            if (listener != null) {
                listener.onImport(p);
            }
        });

        // Nút Xuất
        holder.btnExport.setOnClickListener(v -> {
            if (listener != null) {
                listener.onExport(p);
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList != null ? productList.size() : 0;
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {

        TextView txtName, txtQty;
        Button btnImport, btnExport;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName   = itemView.findViewById(R.id.txtName);
            txtQty    = itemView.findViewById(R.id.txtQty);
            btnImport = itemView.findViewById(R.id.btnImport);
            btnExport = itemView.findViewById(R.id.btnExport);
        }
    }
}
