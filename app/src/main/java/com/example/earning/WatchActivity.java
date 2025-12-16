package com.example.earning;





import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.earning.Model.ProfileModel;
import com.facebook.ads.Ad;
import com.facebook.ads.AdError;
import com.facebook.ads.RewardedVideoAd;
import com.facebook.ads.RewardedVideoAdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;


import java.util.HashMap;

public class WatchActivity extends AppCompatActivity {

    private InterstitialAd mInterstitialAd;
    public com.facebook.ads.InterstitialAd fbInterstitialAd;

    private com.facebook.ads.RewardedVideoAd fbRewardedVideoAds;

    private Toolbar toolBar;
    private TextView coin_TV,tv1,tv2,tv3,tv4,tv5,tv6;
    private LinearLayout monetagReword,monetaInter,admobReword,admobeInters,faceInters,startInters;
    private DatabaseReference reference;

    ///timer
    private BroadcastReceiver timerReceiver;
    private long endTime;
    private boolean isTimerRunning;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_watch_ans_earn);
        init();
        LoadInterstitialAds();



        loadData();


        ////Timer
        SharedPreferences prefs = getSharedPreferences("TimerPrefs", MODE_PRIVATE);
        endTime = prefs.getLong("endTime", 0);
        isTimerRunning = prefs.getBoolean("isTimerRunning", false);
        if (isTimerRunning) {
            startCountdown(endTime);
        }

        clikListener();


        timerReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                isTimerRunning = false;
                startInters.setEnabled(true);
                tv1.setText("Click Now");
            }
        };
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            registerReceiver(timerReceiver, new IntentFilter("TIMER_FINISHED"), Context.RECEIVER_NOT_EXPORTED);
        }


        ///Firebase
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();




    }


    private void loadData(){
        DatabaseReference watchreference= FirebaseDatabase.getInstance().getReference().child("users");

        if (watchreference != null){
            watchreference.child(FirebaseAuth.getInstance().getUid()).addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {

                    ProfileModel model = snapshot.getValue(ProfileModel.class);
                    coin_TV.setText(String.valueOf(model.getCoins()));


                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                    Toast.makeText(WatchActivity.this, "Error: "+error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }else {
            Toast.makeText(this, "Database Load Failed", Toast.LENGTH_SHORT).show();
        }


    }

    private void updateDataFirebase(){

        int currentCoins = Integer.parseInt(coin_TV.getText().toString());
        int updateCoin = currentCoins + 5;
        HashMap hashMap =  new HashMap();
        hashMap.put("coins",updateCoin);

        reference.updateChildren(hashMap)
                .addOnCompleteListener(task ->
                        Toast.makeText(WatchActivity.this, "Coins Added Successfully.....",
                                Toast.LENGTH_SHORT).show());

    }

    private void init(){

        toolBar = findViewById(R.id.toolBar);
        coin_TV = findViewById(R.id.coin_TV);

        monetagReword = findViewById(R.id.monetagReword);
        monetaInter = findViewById(R.id.monetaInter);
        admobReword = findViewById(R.id.admobReword);
        admobeInters = findViewById(R.id.admobeInters);
        faceInters = findViewById(R.id.faceInters);
        startInters = findViewById(R.id.startInters);

        tv1 = findViewById(R.id.tv1);
        tv2 = findViewById(R.id.tv2);
        tv3 = findViewById(R.id.tv3);
        tv4 = findViewById(R.id.tv4);
        tv5 = findViewById(R.id.tv5);
        tv6 = findViewById(R.id.tv6);


        setSupportActionBar(toolBar);
        if (getSupportActionBar()!= null){
            getSupportActionBar().setTitle("Watch And Earn");
        }

    }

    private void clikListener(){


        startInters.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                LoadInterstitialAds();
                buttonSetTimer();
                //fbInterstitialAds.loadterstitialAds(getApplicationContext());
            }
        });



    }




    //////////Ads


    private void LoadInterstitialAds(){


        //Admob
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(this,"ca-app-pub-3940256099942544/1033173712", adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {

                        if (mInterstitialAd!=null){
                            mInterstitialAd.show(WatchActivity.this);

                        }else {
                            Toast.makeText(WatchActivity.this, "Please Wait", Toast.LENGTH_SHORT).show();
                        }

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


        if (fbInterstitialAd == null) {
            //fbInterstitialAds.loadterstitialAds(getApplicationContext());
        }
        else if (mInterstitialAd != null) {
            mInterstitialAd.show(this);

            mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    super.onAdDismissedFullScreenContent();
                    finish();
                }
            });

        }


    }


    //timer methods

    private void startTimer(long duration) {
        endTime = System.currentTimeMillis() + duration;

        // Save endTime in SharedPreferences
        SharedPreferences.Editor editor = getSharedPreferences("TimerPrefs", MODE_PRIVATE).edit();
        editor.putLong("endTime", endTime);
        editor.putBoolean("isTimerRunning", true);
        editor.apply();

        // Schedule a WorkManager task
        WorkManager.getInstance(this).enqueue(OneTimeWorkRequest.from(TimerWorker.class));

        startCountdown(endTime);
    }

    private void startCountdown(long endTime) {
        startInters.setEnabled(false);
        isTimerRunning = true;

        new CountDownTimer(endTime - System.currentTimeMillis(), 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tv1.setText(String.valueOf(millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() {
                startInters.setEnabled(true);
                isTimerRunning = false;
            }
        }.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(timerReceiver);
    }


    private void buttonSetTimer(){


        String timeInputValue = String.valueOf(100000);
        if (!timeInputValue.isEmpty()) {
            long inputTimeInSeconds = Long.parseLong(timeInputValue) * 1000; // Convert to milliseconds
            startTimer(inputTimeInSeconds);
        } else {
            Toast.makeText(WatchActivity.this, "Please enter a valid time in seconds", Toast.LENGTH_SHORT).show();
        }

    }

}




