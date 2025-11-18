package com.example.qlhh;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class GroupedProductAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_CATEGORY = 0;
    private static final int TYPE_PRODUCT  = 1;

    public static class RowItem {
        public boolean isCategory;
        public String categoryName;
        public Product product;

        public RowItem(String categoryName) {
            this.isCategory = true;
            this.categoryName = categoryName;
        }

        public RowItem(Product product) {
            this.isCategory = false;
            this.product = product;
        }
    }

    private List<RowItem> items = new ArrayList<>();

    public GroupedProductAdapter(List<RowItem> items) {
        this.items = items;
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).isCategory ? TYPE_CATEGORY : TYPE_PRODUCT;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inf = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_CATEGORY) {
            View v = inf.inflate(R.layout.item_category_header, parent, false);
            return new CategoryVH(v);
        } else {
            View v = inf.inflate(R.layout.item_product_in_group, parent, false);
            return new ProductVH(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        RowItem item = items.get(position);
        if (item.isCategory) {
            CategoryVH h = (CategoryVH) holder;
            h.tvHeader.setText("Loại: " + item.categoryName);
        } else {
            ProductVH h = (ProductVH) holder;
            h.tvName.setText(item.product.getName());
            h.tvQty.setText("Số lượng hiện tại: " + item.product.getCurrentQuantity());
        }
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class CategoryVH extends RecyclerView.ViewHolder {
        TextView tvHeader;
        CategoryVH(View itemView) {
            super(itemView);
            tvHeader = itemView.findViewById(R.id.tvCategoryHeader);
        }
    }

    static class ProductVH extends RecyclerView.ViewHolder {
        TextView tvName, tvQty;
        ProductVH(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvProdName);
            tvQty  = itemView.findViewById(R.id.tvProdQty);
        }
    }
}
