package com.example.earning;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.annotation.SuppressLint;


import android.app.ProgressDialog;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;


import com.example.earning.Activity.InviteActivity;
import com.example.earning.Activity.ProfileActivity;
import com.example.earning.Activity.SpinnerActivity;
import com.example.earning.Model.ProfileModel;
import com.facebook.ads.Ad;
import com.facebook.ads.AdError;
import com.facebook.ads.InterstitialAdListener;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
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
import com.google.firebase.database.ValueEventListener;



import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;


import cn.pedant.SweetAlert.SweetAlertDialog;
import de.hdodenhof.circleimageview.CircleImageView;



public class MainActivity extends AppCompatActivity {


    private CardView dailyChekCard,spinCard,taskCard,referCard,withdrowCard,aboutCard,watchCard,profilecard;
    private CircleImageView profileImage;
    private TextView coinTv,emailTv,nameTv;

    DatabaseReference reference;
    private FirebaseUser user;
    FirebaseAuth auth;

    private ProgressDialog dialog;
    Internet internet;

    ///Admob

    private InterstitialAd mInterstitialAd;
    private AdView adView;
    private static final String TAG = "MainActivity";
    private static final String AD_UNIT_ID = "ca-app-pub-3940256099942544/9214589741";
    private LinearLayout adContainerView;

    //facebook
    private com.facebook.ads.InterstitialAd interstitialAd;


    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        adContainerView = findViewById(R.id.adContainerView);
        ///Facebook init
        interstitialAd = new com.facebook.ads.InterstitialAd(getApplicationContext(), "YOUR_PLACEMENT_ID");






        ///Ads
        bennerAdd();
        LoadInterstitialAds();


        //Identity
        dailyChekCard = findViewById(R.id.dailyChekCard);
        spinCard = findViewById(R.id.spinCard);
        taskCard = findViewById(R.id.taskCard);
        referCard = findViewById(R.id.referCard);
        withdrowCard = findViewById(R.id.withdrowCard);
        aboutCard = findViewById(R.id.aboutCard);
        profileImage = findViewById(R.id.profileImage);
        watchCard = findViewById(R.id.watchCard);
        coinTv = findViewById(R.id.coinTv);
        emailTv = findViewById(R.id.emailTv);
        nameTv = findViewById(R.id.nameTv);
        profilecard = findViewById(R.id.profilecard);

        ////connection cell
        internet =new Internet(MainActivity.this);
        chekInternetConnection();

        ///Dialog Box
        dialog = new ProgressDialog(this);
        dialog.setTitle(R.string.app_name);
        dialog.setMessage("Please Wait....");
        dialog.setCancelable(false);

        ///FirreBase
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        reference = FirebaseDatabase.getInstance().getReference().child("users");
        getDataFromDatabase();

        ////Go to Profie (ProfilePic+CardProfileBtn)
        profilecard.setOnClickListener(v -> {
            startActivity(new Intent(getApplicationContext(), ProfileActivity.class));
            //admobFacebookStartAds(1);
        });
        profileImage.setOnClickListener(v ->{
            startActivity(new Intent(getApplicationContext(), ProfileActivity.class));
            //admobFacebookStartAds(2);
        });
        referCard.setOnClickListener(v ->{
            startActivity(new Intent(getApplicationContext(), InviteActivity.class));
//            admobFacebookStartAds(3);
        });

        dailyChekCard.setOnClickListener(v -> {
            admobFacebookStartAds(4);
            dailyChek();
        });
        spinCard.setOnClickListener(v -> {

            startActivity(new Intent(getApplicationContext(), SpinnerActivity.class));
            //admobFacebookStartAds(5);
        });
        aboutCard.setOnClickListener(v -> {
            admobFacebookStartAds(5);
        });
        withdrowCard.setOnClickListener(v ->{
            admobFacebookStartAds(6);
        });
        watchCard.setOnClickListener(v ->{
            startActivity(new Intent(getApplicationContext(), WatchActivity.class));
//            admobFacebookStartAds(7);
        });






    }

    ///Method

    private void getDataFromDatabase() {

        dialog.show();

        reference.child(user.getUid()).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                ProfileModel model = snapshot.getValue(ProfileModel.class);

                nameTv.setText(model.getName());
                emailTv.setText(model.getEmail());
                coinTv.setText(String.valueOf(model.getCoins()));

                Glide.with(getApplicationContext())
                        .load(model.getImage())
                        .timeout(6000)
                        .placeholder(R.drawable.avatar)
                        .into(profileImage);

                dialog.dismiss();

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                dialog.dismiss();
                Toast.makeText(MainActivity.this, "Error: "+error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }


    ///

    private void dailyChek(){

        if (internet.isconnected()) {

            final SweetAlertDialog sweetAlertDialog = new SweetAlertDialog(this, SweetAlertDialog.PROGRESS_TYPE);
            sweetAlertDialog.setTitleText("Please wait...");
            sweetAlertDialog.setCancelable(false);
            sweetAlertDialog.show();

            final Date currentDate = Calendar.getInstance().getTime();

            final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH);


            DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference();

            databaseReference.child("Daily Chek").child(user.getUid())
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {

                            if (snapshot.exists()) {
                                String dbDateString = snapshot.child("date").getValue(String.class);

                                try {
                                    assert dbDateString != null;
                                    Date dbdate = dateFormat.parse(dbDateString);

                                    String xDate = dateFormat.format(currentDate);
                                    Date date = dateFormat.parse(xDate);


                                    if (date.after(dbdate) && date.compareTo(dbdate) != 0) {
                                        //reward available

                                        databaseReference.child("users").child(user.getUid())
                                                .addListenerForSingleValueEvent(new ValueEventListener() {
                                                    @Override
                                                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                                                        ProfileModel profileModel = snapshot.getValue(ProfileModel.class);

                                                        int currentCoin = profileModel.getCoins();
                                                        int update = currentCoin + 10;

                                                        int spinC = profileModel.getSpins();
                                                        int updateSpin = spinC + 2;

                                                        HashMap<String, Object> map = new HashMap<>();
                                                        map.put("coins", update);
                                                        map.put("spins", updateSpin);

                                                        databaseReference.child("users").child(user.getUid())
                                                                .updateChildren(map);

                                                        Date newDate = Calendar.getInstance().getTime();
                                                        String newDateString = dateFormat.format(newDate);

                                                        HashMap<String, String> dateMap = new HashMap<>();
                                                        dateMap.put("date", newDateString);

                                                        databaseReference.child("Daily Chek").child(user.getUid()).setValue(dateMap)
                                                                .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                                    @Override
                                                                    public void onComplete(@NonNull Task<Void> task) {

                                                                        sweetAlertDialog.changeAlertType(SweetAlertDialog.SUCCESS_TYPE);
                                                                        sweetAlertDialog.setTitleText("Successe!!");
                                                                        sweetAlertDialog.setContentText("Your Coin Added");
                                                                        sweetAlertDialog.setConfirmButton("Dismiss", new SweetAlertDialog.OnSweetClickListener() {
                                                                            @Override
                                                                            public void onClick(SweetAlertDialog sweetAlertDialog) {

                                                                                sweetAlertDialog.dismissWithAnimation();
                                                                            }
                                                                        }).show();


                                                                    }
                                                                });


                                                    }

                                                    @Override
                                                    public void onCancelled(@NonNull DatabaseError error) {

                                                        Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();

                                                    }
                                                });

                                    } else {
                                        sweetAlertDialog.changeAlertType(SweetAlertDialog.ERROR_TYPE);
                                        sweetAlertDialog.setTitleText("Failed");
                                        sweetAlertDialog.setContentText("You Have Already rewarded.Come againg twomorrow");
                                        sweetAlertDialog.setConfirmButton("OK", null);
                                        sweetAlertDialog.show();
                                    }

                                } catch (ParseException e) {
                                    e.printStackTrace();
                                    sweetAlertDialog.dismissWithAnimation();


                                }
                            } else {
                                sweetAlertDialog.changeAlertType(SweetAlertDialog.WARNING_TYPE);
                                sweetAlertDialog.setTitleText("System Busy!!");
                                sweetAlertDialog.setContentText("Please try Again Later!!");
                                sweetAlertDialog.setConfirmButton("Dismiss", new SweetAlertDialog.OnSweetClickListener() {
                                    @Override
                                    public void onClick(SweetAlertDialog sweetAlertDialog) {

                                        sweetAlertDialog.dismissWithAnimation();
                                    }
                                });
                                sweetAlertDialog.show();
                            }

                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                            sweetAlertDialog.dismissWithAnimation();
                        }
                    });

        }
        else {
            Toast.makeText(this, "Please Chek Your Internet Connection", Toast.LENGTH_SHORT).show();
        }

    }

    private void chekInternetConnection(){


        if (internet.isconnected()){
            new isInternetActive().execute();
        }else {
            Toast.makeText(this, "Please Chek Your Internet Connection", Toast.LENGTH_SHORT).show();
        }


    }





    class isInternetActive extends AsyncTask<Void,Void,String>{


        @Override
        protected String doInBackground(Void... voids) {

            InputStream inputStream = null;
            String json = "";
            try {

                ///url contain small icon to chek internet access
                //replase your own   icon url
                String strURL = "https://icons.iconarchive.com/icons/hopstarter/3d-cartoon-vol3/256/Windows-Close-Program-icon.png";
                URL url = new URL(strURL);
                URLConnection urlConnection = url.openConnection();
                urlConnection.setDoInput(true);
                inputStream =urlConnection.getInputStream();
                json = "success";

            }catch (Exception e){
                e.printStackTrace();
                json = "failed";
            }

            return json;
        }

        @Override
        protected void onPostExecute(String s) {
            //super.onPostExecute(s);

            if (s!=null){

                if (s.equals("success")){
                    Toast.makeText(MainActivity.this, "Internet Connected", Toast.LENGTH_SHORT).show();
                }else {
                    Toast.makeText(MainActivity.this, "No Internet access", Toast.LENGTH_SHORT).show();
                }


            }else {
                Toast.makeText(MainActivity.this, "No Internet", Toast.LENGTH_SHORT).show();
            }

        }

        @Override
        protected void onPreExecute() {

            Toast.makeText(MainActivity.this, "Validating internet", Toast.LENGTH_SHORT).show();

            super.onPreExecute();
        }
    }

/////////////////////////////////////Ads Setup//////////////////////////

    private void bennerAdd(){
        // Create a new ad view.
        adView = new AdView(this);
        adView.setAdUnitId(AD_UNIT_ID);
        adView.setAdSize(AdSize.BANNER);

        // Replace ad container with new ad view.
        adContainerView.removeAllViews();
        adContainerView.addView(adView);

        adView.setAdListener(new AdListener() {
            @Override
            public void onAdClicked() {
                super.onAdClicked();
                Toast.makeText(MainActivity.this, "Ads Clicked", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
                Toast.makeText(MainActivity.this, "Ads Loaded", Toast.LENGTH_SHORT).show();
            }
        });

        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);


    }


    public void LoadInterstitialAds(){


        //Admob
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(this,"ca-app-pub-3940256099942544/1033173712", adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        mInterstitialAd = interstitialAd;
                        Log.i(TAG, "onAdLoaded");
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error
                        Log.d(TAG, loadAdError.toString());
                        mInterstitialAd = null;
                    }
                });


        //fb initi




    }


    private void admobFacebookStartAds(int i) {

        LoadInterstitialAds();




        if  (mInterstitialAd != null) {

            mInterstitialAd.show(MainActivity.this);
            mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    super.onAdDismissedFullScreenContent();

                    ///if ads not loaded then start activity without ads

                    if (i == 1){
                        //startActivity(new Intent(getApplicationContext(),ProfileActivity.class));
                    }
                    if (i == 2){


                        //startActivity(new Intent(getApplicationContext(),ProfileActivity.class));
                    }
                    if (i==3) {
                        startActivity(new Intent(getApplicationContext(),InviteActivity.class));
                    }
                    if (i==4) {
                        Toast.makeText(MainActivity.this, "Coin Added", Toast.LENGTH_SHORT).show();
                    }
                    if (i==5) {
                        //startActivity(new Intent(getApplicationContext(), SpinnerActivity.class));
                    }
                    if (i==6){
                        //startActivity(new Intent(getApplicationContext(),RedeemActivity.class));
                    }
                    if (i==7){
                        //startActivity(new Intent(getApplicationContext(),WatchActivity.class));
                    }
                }
            });


        }
        else if (interstitialAd != null) {

            // Create listeners for the Interstitial Ad
            InterstitialAdListener interstitialAdListener = new InterstitialAdListener() {
                @Override
                public void onInterstitialDisplayed(Ad ad) {

                }

                @Override
                public void onInterstitialDismissed(Ad ad) {

                    if (i == 1){
                        //startActivity(new Intent(getApplicationContext(),ProfileActivity.class));
                    }
                    if (i == 2){


                        //startActivity(new Intent(getApplicationContext(),ProfileActivity.class));
                    }
                    if (i==3) {
                        //startActivity(new Intent(getApplicationContext(),InviteActivity.class));
                    }
                    if (i==4) {
                        Toast.makeText(MainActivity.this, "Coin Added", Toast.LENGTH_SHORT).show();
                    }
                    if (i==5) {
                        //startActivity(new Intent(getApplicationContext(), SpinnerActivity.class));
                    }
                    if (i==6){
                        //startActivity(new Intent(getApplicationContext(),RedeemActivity.class));
                    }
                    if (i==7){
                        //startActivity(new Intent(getApplicationContext(),WatchActivity.class));
                    }



                }

                @Override
                public void onError(Ad ad, AdError adError) {

                }

                @Override
                public void onAdLoaded(Ad ad) {

                    if(interstitialAd == null || !interstitialAd.isAdLoaded()) {
                        return;
                    }
                    // Check if ad is already expired or invalidated, and do not show ad if that is the case. You will not get paid to show an invalidated ad.
                    if(interstitialAd.isAdInvalidated()) {
                        return;
                    }
                    // Show the ad
                    interstitialAd.show();

                }



                @Override
                public void onAdClicked(Ad ad) {

                }

                @Override
                public void onLoggingImpression(Ad ad) {

                }
            };


            interstitialAd.loadAd(
                    interstitialAd.buildLoadAdConfig()
                            .withAdListener(interstitialAdListener)
                            .build());

        }
        ////Admob

        else {
            Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show();
        }


    }






}


