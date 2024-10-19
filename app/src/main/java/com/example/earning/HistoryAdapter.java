package com.example.earning;



import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.earning.Model.HistoryModel;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryHolder> {


    private List<HistoryModel>list;

    public HistoryAdapter(List<HistoryModel> list) {
        this.list = list;

    }

    @NonNull
    @Override
    public HistoryAdapter.HistoryHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.history_item,parent,false);
        return new HistoryHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryAdapter.HistoryHolder holder, int position) {


        HistoryModel model = list.get(position);

        holder.status_tv.setText(model.getStatus());
        holder.phone_tv.setText(model.getPhone());


        Glide.with(holder.itemView.getContext().getApplicationContext())
                .load(list.get(position).getImage())
                .into(holder.image);

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class HistoryHolder extends RecyclerView.ViewHolder{
        private CircleImageView image;
        private TextView status_tv,phone_tv;
        public HistoryHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.image);
            status_tv = itemView.findViewById(R.id.status_tv);
            phone_tv = itemView.findViewById(R.id.phone_tv);



        }
    }
}
