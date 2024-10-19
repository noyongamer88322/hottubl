package com.example.earning.Activity;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.example.earning.Model.ProfileModel;
import com.example.earning.R;
import com.example.earning.SpinWheel.LuckyItem;
import com.example.earning.SpinWheel.LuckyWheelView;
import com.example.earning.fbAds.fbRewardAds;
import com.facebook.ads.RewardedVideoAd;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

public class SpinnerActivity extends AppCompatActivity {

    LuckyWheelView wheelview;
    private AppCompatButton spinBtn,watchBtn;
    TextView tv_coin,tv_spin;


    FirebaseAuth auth;
    FirebaseUser user;
    DatabaseReference reference;
    int currentSpins;

    private InterstitialAd mInterstitialAd;
    private InterstitialAd fbInterstitialAd;


    private RewardedVideoAd rewardedVideoAd;
    private RewardedAd rewardedAd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_spinner);

        wheelview = findViewById(R.id.wheelview);
        spinBtn = findViewById(R.id.spinBtn);
        tv_coin = findViewById(R.id.tv_coin);
        tv_spin = findViewById(R.id.tv_spin);
        watchBtn = findViewById(R.id.watchBtn);
        reference  = FirebaseDatabase.getInstance().getReference("users");

        ///Firebase
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        //Method cell
        loadData();
        LoadInterstitialAds();

        watchBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                fbRewardAds.showAds(getApplicationContext());
                //fbInterstialAds.showfbAds(getApplicationContext());
                int up = currentSpins + 1;

                HashMap map = new HashMap();
                map.put("spins", up);

                reference.child(user.getUid())
                        .updateChildren(map);

                //showrewardedAds();
            }
        });
        //Wheel Spin
        spinBtn.setOnClickListener(v -> {


            Random r = new Random();
            int randomNumber = r.nextInt(8);

            if (currentSpins>=1){
                wheelview.startLuckyWheelWithTargetIndex(randomNumber);
                watchBtn.setClickable(false);
                spinBtn.setClickable(true);

            }
            else if (currentSpins == 0){
                Toast.makeText(this, "You Need Watch Video and Get Spin", Toast.LENGTH_SHORT).show();

            }
            else {
                spinBtn.setClickable(false);
                watchBtn.setClickable(true);
            }


        });

        wheelview.setLuckyRoundItemSelectedListener(index -> {

            fbRewardAds.showAds(getApplicationContext());
            //fbInterstialAds.showfbAds(getApplicationContext());
            updateCash(index);

//            if (rewardedAd != null) {
//                Activity activityContext = SpinnerActivity.this;
//                rewardedAd.show(activityContext, new OnUserEarnedRewardListener() {
//                    @Override
//                    public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
//                        updateCash(index);
//                        cellBackRewardAds();
//
//                    }
//                });
//            } else if (fbInterstitialAd != null){
//                //fbInterstitialAds.loadterstitialAds(getApplicationContext());
//                updateCash(index);
//            }


        });



        List<LuckyItem> data = new ArrayList<>();
        LuckyItem item1 = new LuckyItem();

        LuckyItem luckyItem1 = new LuckyItem();
        luckyItem1.topText = "5";
        luckyItem1.secondaryText = "COINS";
        luckyItem1.textColor = Color.parseColor("#212121");
        luckyItem1.color = Color.parseColor("#eceff1");
        data.add(luckyItem1);

        LuckyItem luckyItem2 = new LuckyItem();
        luckyItem2.topText = "10";
        luckyItem2.secondaryText = "COINS";
        luckyItem2.color = Color.parseColor("#00cf00");
        luckyItem2.textColor = Color.parseColor("#ffffff");
        data.add(luckyItem2);

        LuckyItem luckyItem3 = new LuckyItem();
        luckyItem3.topText = "15";
        luckyItem3.secondaryText = "COINS";
        luckyItem3.textColor = Color.parseColor("#212121");
        luckyItem3.color = Color.parseColor("#eceff1");
        data.add(luckyItem3);

        LuckyItem luckyItem4 = new LuckyItem();
        luckyItem4.topText = "20";
        luckyItem4.secondaryText = "COINS";
        luckyItem4.color = Color.parseColor("#7f00d9");
        luckyItem4.textColor = Color.parseColor("#ffffff");
        data.add(luckyItem4);

        LuckyItem luckyItem5 = new LuckyItem();
        luckyItem5.topText = "25";
        luckyItem5.secondaryText = "COINS";
        luckyItem5.textColor = Color.parseColor("#212121");
        luckyItem5.color = Color.parseColor("#eceff1");
        data.add(luckyItem5);

        LuckyItem luckyItem6 = new LuckyItem();
        luckyItem6.topText = "30";
        luckyItem6.secondaryText = "COINS";
        luckyItem6.color = Color.parseColor("#dc0000");
        luckyItem6.textColor = Color.parseColor("#ffffff");
        data.add(luckyItem6);

        LuckyItem luckyItem7 = new LuckyItem();
        luckyItem7.topText = "35";
        luckyItem7.secondaryText = "COINS";
        luckyItem7.textColor = Color.parseColor("#212121");
        luckyItem7.color = Color.parseColor("#eceff1");
        data.add(luckyItem7);

        LuckyItem luckyItem8 = new LuckyItem();
        luckyItem8.topText = "0";
        luckyItem8.secondaryText = "COINS";
        luckyItem8.color = Color.parseColor("#008bff");
        luckyItem8.textColor = Color.parseColor("#ffffff");
        data.add(luckyItem8);


        wheelview.setData(data);
        wheelview.setRound(5);




    }
    ///Method





    private void updateCash(int index){

        int cash = 0;

        switch (index){


            case 0:
                cash = 5;
                Toast.makeText(this, "You Get 5 coins", Toast.LENGTH_SHORT).show();
                break;

            case 1:
                cash = 10;
                Toast.makeText(this, "You Get 10 coins", Toast.LENGTH_SHORT).show();
                break;

            case  2:
                cash = 15;
                Toast.makeText(this, "You Get 15 coins", Toast.LENGTH_SHORT).show();
                break;

            case  3:
                cash = 20;
                Toast.makeText(this, "You Get 20 coins", Toast.LENGTH_SHORT).show();
                break;

            case 4:
                cash = 25;
                Toast.makeText(this, "You Get 25 coins", Toast.LENGTH_SHORT).show();
                break;

            case 5:
                cash = 30;
                Toast.makeText(this, "You Get 30 coins", Toast.LENGTH_SHORT).show();
                break;

            case 6:
                cash = 40;
                Toast.makeText(this, "You Get 40 coins", Toast.LENGTH_SHORT).show();
                break;

            case 7:
                cash = 0;
                Toast.makeText(this, "You Get 0 coins", Toast.LENGTH_SHORT).show();
                break;

        }

        int currentCoins = Integer.parseInt(tv_coin.getText().toString());
        int updateCoins = currentCoins + cash;

        int updateSpins = currentSpins -1;


        HashMap<String,Object> hashMap = new HashMap<>();
        hashMap.put("coins",updateCoins);
        hashMap.put("spins",updateSpins);


        DatabaseReference reference1 = FirebaseDatabase.getInstance().getReference("users");

        reference1.child(user.getUid())
                .updateChildren(hashMap)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()){

                            Toast.makeText(SpinnerActivity.this, "Your Coin Added", Toast.LENGTH_SHORT).show();
                        }else {
                            Toast.makeText(SpinnerActivity.this, "Error"+task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });







    }

    private void loadData(){

        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("users");

        databaseReference
                .child(user.getUid())
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        ProfileModel model = snapshot.getValue(ProfileModel.class);
                        tv_coin.setText(String.valueOf(model.getCoins()));

                        currentSpins = model.getSpins();
                        String currentSpin = "Your spin: " +String.valueOf(currentSpins);
                        tv_spin.setText(currentSpin);



                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });

    }

//////////Ads/////////////////


    private void showrewardedAds(){

        if (rewardedAd != null) {
            Activity activityContext = SpinnerActivity.this;
            rewardedAd.show(activityContext, new OnUserEarnedRewardListener() {
                @Override
                public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
                    cellBackRewardAds();
                    int up = currentSpins + 1;

                    HashMap map = new HashMap();
                    map.put("spins", up);

                    reference.child(user.getUid())
                            .updateChildren(map);

                }
            });

        }

    }

    private void LoadInterstitialAds(){


        ///Reworded Ads
        AdRequest adRequest = new AdRequest.Builder().build();
        RewardedAd.load(this, "ca-app-pub-3940256099942544/5224354917",
                adRequest, new RewardedAdLoadCallback() {
                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {

                        rewardedAd = null;
                    }

                    @Override
                    public void onAdLoaded(@NonNull RewardedAd ad) {
                        rewardedAd = ad;
                    }
                });



        //Admob

       InterstitialAd.load(this,"ca-app-pub-3940256099942544/1033173712",
                adRequest,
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


    private void cellBackRewardAds(){


        rewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdClicked() {
                // Called when a click is recorded for an ad.

            }

            @Override
            public void onAdDismissedFullScreenContent() {
                LoadInterstitialAds();
                rewardedAd= null;
            }

            @Override
            public void onAdFailedToShowFullScreenContent(AdError adError) {
                // Called when ad fails to show.

            }

            @Override
            public void onAdImpression() {
                // Called when an impression is recorded for an ad.

            }

            @Override
            public void onAdShowedFullScreenContent() {
                if (rewardedAd != null) {
                    Activity activityContext = SpinnerActivity.this;
                    rewardedAd.show(activityContext, new OnUserEarnedRewardListener() {
                        @Override
                        public void onUserEarnedReward(@NonNull RewardItem rewardItem) {

                        }
                    });
                } else {
                    Toast.makeText(SpinnerActivity.this, "Error", Toast.LENGTH_SHORT).show();
                }

            }
        });



    }


}