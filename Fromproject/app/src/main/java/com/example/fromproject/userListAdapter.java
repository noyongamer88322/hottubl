package com.example.fromproject;

import android.content.Context;
import android.content.Intent;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.view.ContentInfo;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Random;

public class userListAdapter extends RecyclerView.Adapter<userListAdapter.userViewHolder> {

    Context context;
    List<UserModel> userModelList;

    public userListAdapter(Context context, List<UserModel> userModelList) {
        this.context = context;
        this.userModelList = userModelList;
    }

    @NonNull
    @Override
    public userViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new userViewHolder(LayoutInflater.from(context).inflate(R.layout.users_card,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull userViewHolder holder, int position) {

        UserModel userModel = userModelList.get(position);

        holder.nameTv.setText("Name : "+userModel.getFristname());
        holder.emailTv.setText("Gmail : "+userModel.getGmail());
        holder.userTime.setText(userModel.getTime());

        // Load drawable array
        TypedArray backgrounds = context.getResources().obtainTypedArray(R.array.random_backgrounds);

        // Random index
        int randomIndex = new Random().nextInt(backgrounds.length());

        // Get drawable resource ID
        int drawableRes = backgrounds.getResourceId(randomIndex, -1);

        // Set background to card
        holder.mainCard.setBackgroundResource(drawableRes);

        backgrounds.recycle();


        holder.mainCard.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            Intent intent = new Intent(context,DetailsActivity.class);
            intent.putExtra("fname",userModel.getFristname());

            intent.putExtra("gmail",userModel.getGmail());
            intent.putExtra("number",userModel.getNumber());
            intent.putExtra("hottub",userModel.getHottub());
            intent.putExtra("postcode",userModel.getPostcode());
            intent.putExtra("where_delivary",userModel.getWhere_delivary());
            intent.putExtra("prefer",userModel.getPrefer());
            intent.putExtra("happen",userModel.getHappen());
            intent.putExtra("quote",userModel.getQuote());
            intent.putExtra("time",userModel.getTime());
            intent.putExtra("option",userModel.getOption());
            context.startActivity(intent);

            Animation animation = AnimationUtils.loadAnimation(context, R.anim.arrow_animation);

                    holder.arrowIcon.startAnimation(animation);




        }
    });



    }

    @Override
    public int getItemCount() {
        return userModelList.size();
    }

    public static  class userViewHolder extends RecyclerView.ViewHolder {

        TextView nameTv,emailTv,userTime;
        CardView mainCard;
        ImageView  arrowIcon ;


        public userViewHolder(@NonNull View itemView) {
            super(itemView);

            nameTv=itemView.findViewById(R.id.username);
            emailTv=itemView.findViewById(R.id.usergmail);
            mainCard=itemView.findViewById(R.id.mainCard);
            arrowIcon=itemView.findViewById(R.id.arrowIcon);
            userTime=itemView.findViewById(R.id.userTime);


        }
    }








}
