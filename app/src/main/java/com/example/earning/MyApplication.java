package com.example.earning;



import android.app.Application;

import com.facebook.ads.AdSettings;
import com.facebook.ads.AudienceNetworkAds;

public class MyApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Initialize the Audience Network SDK
        AudienceNetworkAds.initialize(this);

        //log cat a addt likhe dibo
        AdSettings.addTestDevice("1bdf0a62-0f38-4e45-a66c-52d28892927c");

    }
}




