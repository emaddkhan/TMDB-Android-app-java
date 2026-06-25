package com.themovie.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class CastAdapter extends RecyclerView.Adapter<CastAdapter.CastViewHolder> {
    private List<CreditsResponse.Cast> castList;

    public CastAdapter(List<CreditsResponse.Cast> castList) {
        this.castList = castList;
    }

    @NonNull
    @Override
    public CastViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.cast_item, parent, false);
        return new CastViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CastViewHolder holder, int position) {
        CreditsResponse.Cast cast = castList.get(position);
        holder.name.setText(cast.getName());
        holder.character.setText(cast.getCharacter());
        Glide.with(holder.itemView.getContext())
                .load(cast.getProfilePath())
                .placeholder(R.drawable.ic_person)
                .into(holder.image);
    }

    @Override
    public int getItemCount() {
        return castList != null ? castList.size() : 0;
    }

    public static class CastViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name;
        TextView character;

        public CastViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.ivCastImage);
            name = itemView.findViewById(R.id.tvCastName);
            character = itemView.findViewById(R.id.tvCastCharacter);
        }
    }
}
