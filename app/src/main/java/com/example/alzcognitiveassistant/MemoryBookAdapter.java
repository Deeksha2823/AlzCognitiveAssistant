package com.example.alzcognitiveassistant;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import java.util.List;

public class MemoryBookAdapter extends RecyclerView.Adapter<MemoryBookAdapter.ViewHolder> {
    private final List<Person> peopleList = new ArrayList<>();

    public void setPeopleList(List<Person> list) {
        peopleList.clear();
        if (list != null) peopleList.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_person, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        Person p = peopleList.get(pos);
        h.name.setText(p.name);
        Glide.with(h.image.getContext()).load(p.photoUrl).into(h.image);
    }

    @Override public int getItemCount() { return peopleList.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image; TextView name;
        ViewHolder(View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.personImage);
            name  = itemView.findViewById(R.id.personName);
}
}
}
