package com.example.earning.Activity;


import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import com.example.earning.MainActivity;
import com.example.earning.R;
import com.example.earning.Register.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {

                if (user!=null){

                    if(user.isEmailVerified()){
                        startActivity(new Intent(getApplicationContext(), MainActivity.class));
                    }else {
                        startActivity(new Intent(getApplicationContext(), LoginActivity.class));
                    }

                }else{
                    startActivity(new Intent(getApplicationContext(), LoginActivity.class));
                }
                finish();

            }
        },1500);


    }
}