package com.example.earning.Activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.earning.Model.ProfileModel;
import com.example.earning.R;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;

public class InviteActivity extends AppCompatActivity {

    private TextView referCodeTv;
    private AppCompatButton shareBtn,redeemBtn;


    private FirebaseAuth auth;
    private FirebaseUser user;
    private DatabaseReference reference;
    private String oppositeUID;

    //Admob Ads
    private InterstitialAd mInterstitialAd;
    private com.facebook.ads.InterstitialAd fbInterstitialAd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invite);

        referCodeTv=findViewById(R.id.referCodeTv);
        shareBtn=findViewById(R.id.shareBtn);
        redeemBtn=findViewById(R.id.redeemBtn);

        ///Firebase
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        reference = FirebaseDatabase.getInstance().getReference().child("users");

        //Method Celll
        loadData();
        redeemAvailability();
        LoadInterstitialAds();

        ////ClcikListener

        shareBtn.setOnClickListener(v -> {

            String referCode = referCodeTv.getText().toString();
            String shareBody = "Hey i'm using best earning app.Join use My refer code.You get 100"+"coins.My invite code is "+referCode
                    +"\n"+"Download from playstore\n"+"https://play.google.com/store/apps/details?id="+getPackageName();

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT,shareBody);
            startActivity(intent);

        });




        redeemBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                EditText editText = new EditText(InviteActivity.this);
                editText.setHint("abc12");

                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                );
                editText.setLayoutParams(layoutParams);

                AlertDialog.Builder alertDialog = new AlertDialog.Builder(InviteActivity.this);
                alertDialog.setTitle("Redeem Code");
                alertDialog.setView(editText);

                alertDialog.setPositiveButton("Redeem", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                        String inputCode = editText.getText().toString();

                        if (TextUtils.isEmpty(inputCode)){

                            Toast.makeText(InviteActivity.this, "Give Valid Redeem", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (inputCode.equals(referCodeTv.getText().toString())){
                            Toast.makeText(InviteActivity.this, "You Cannot Input Your Own Refer Code", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        redeemQuary(inputCode,dialog);

                    }


                }).setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                        dialog.dismiss();
                    }
                });
                alertDialog.show();



            }
        });

    }


    ///Method Start
    private void loadData() {


        reference.child(user.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String referCode = snapshot.child("referCode").getValue(String.class);
                        referCodeTv.setText(referCode);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(InviteActivity.this, "Error: "+error.getMessage(), Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });

    }

    /////
    private void redeemQuary(String inputCode, final DialogInterface dialog) {

        Query query = reference.orderByChild("referCode").equalTo(inputCode);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                for (DataSnapshot dataSnapshot : snapshot.getChildren()){
                    oppositeUID = dataSnapshot.getKey();

                    reference.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            ProfileModel model = snapshot.child(oppositeUID).getValue(ProfileModel.class);
                            ProfileModel mymodel = snapshot.child(user.getUid()).getValue(ProfileModel.class);


                            int coins = model.getCoins();
                            int updateCoin = coins+100;

                            int myCoin = mymodel.getCoins();
                            int myUpdatecoin = myCoin+100;

                            HashMap<String,Object> map = new HashMap<>();
                            map.put("coins",updateCoin);

                            HashMap<String,Object> mymap = new HashMap<>();
                            mymap.put("coins",myUpdatecoin);
                            mymap.put("redeemed",false);

                            reference.child(oppositeUID).updateChildren(map);

                            reference.child(user.getUid()).updateChildren(mymap)
                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {
                                            dialog.dismiss();
                                            Toast.makeText(InviteActivity.this, "Congratulation", Toast.LENGTH_SHORT).show();

                                        }
                                    });




                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {

                        }
                    });
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });


    }


    ///
    private void redeemAvailability() {

        reference.child(user.getUid())
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        if (snapshot.exists() && snapshot.hasChild("redeemed")) {

                            boolean isAvailable = snapshot.child("redeemed").getValue(Boolean.class);

                            if (isAvailable) {

                                redeemBtn.setVisibility(View.VISIBLE);
                                redeemBtn.setEnabled(false);
                            } else {
                                redeemBtn.setEnabled(true);
                                redeemBtn.setVisibility(View.GONE);


                            }
                        }

                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });


    }

    ///Ads//

    private void LoadInterstitialAds(){


        //Admob
        AdRequest adRequest = new AdRequest.Builder().build();
        com.google.android.gms.ads.interstitial.InterstitialAd.load(this,"ca-app-pub-3940256099942544/1033173712", adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull com.google.android.gms.ads.interstitial.InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        mInterstitialAd = interstitialAd;

                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error

                        mInterstitialAd = null;
                    }
                });



    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();


//        if (fbInterstitialAd == null) {
//            fbInterstitialAds.loadterstitialAds(getApplicationContext());
//        }
//        else if (mInterstitialAd != null) {
//            mInterstitialAd.show(this);
//
//            mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
//                @Override
//                public void onAdDismissedFullScreenContent() {
//                    super.onAdDismissedFullScreenContent();
//                    finish();
//                }
//            });
//
//        }


    }
}