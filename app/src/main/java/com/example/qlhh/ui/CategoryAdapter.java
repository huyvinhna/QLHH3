package com.example.qlhh;

import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlhh.data.DatabaseHelper;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private Cursor cursor;
    private OnCategoryClickListener listener;

    // 👉 Interface cho click & long click
    public interface OnCategoryClickListener {
        void onEditCategory(int id, String name, String desc);  // click để sửa
        void onDeleteCategory(int id);                          // long click để xóa
    }

    public CategoryAdapter(Cursor cursor, OnCategoryClickListener listener) {
        this.cursor = cursor;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        if (!cursor.moveToPosition(position)) return;


        int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CAT_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CAT_NAME));
        String desc = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CAT_DESC));

        holder.tvName.setText(name);
        holder.tvDesc.setText(desc);

        // Click: sửa
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditCategory(id, name, desc);
            }
        });

        // Long click: xóa
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onDeleteCategory(id);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return (cursor != null) ? cursor.getCount() : 0;
    }

    public void swapCursor(Cursor newCursor) {
        if (cursor != null) cursor.close();
        cursor = newCursor;
        notifyDataSetChanged();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDesc;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCatName);
            tvDesc = itemView.findViewById(R.id.tvCatDesc);
        }
    }
}
