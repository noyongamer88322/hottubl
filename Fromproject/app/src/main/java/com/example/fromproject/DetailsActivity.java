package com.example.fromproject;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class DetailsActivity extends AppCompatActivity {


    TextView tvName, tvGmail, tvNumber, tvHottub, tvPostcode,
            tvWhereDelivery, tvPrefer, tvHappen, tvQuote,tvTime,tvOption;
    ImageView backBtn;
    MaterialCardView contentCard,phoneCard;
    LinearLayout titleLayout;
    String number;
    FloatingActionButton btnCall;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        // Initialize all TextViews
        tvName = findViewById(R.id.tvName);
        tvGmail = findViewById(R.id.tvGmail);
        tvNumber = findViewById(R.id.tvNumber);
        tvHottub = findViewById(R.id.tvHottub);
       tvPostcode = findViewById(R.id.tvPostcode);
       tvWhereDelivery = findViewById(R.id.tvWhereDelivery);
        tvPrefer = findViewById(R.id.tvPrefer);
        phoneCard = findViewById(R.id.phoneCard);

        tvQuote = findViewById(R.id.tvQuote);
        backBtn = findViewById(R.id.backBtn);
        tvTime = findViewById(R.id.tvTime);
        tvOption = findViewById(R.id.tvOption);

        titleLayout = findViewById(R.id.titleLayout);
        contentCard = findViewById(R.id.contentCard);
        btnCall = findViewById(R.id.btnCall);
// In onCreate/onViewCreated
        contentCard.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(600)
                .setStartDelay(200)
                .start();

        titleLayout.animate()
                .alpha(1f)
                .setDuration(500)
                .start();

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getApplicationContext(),MainActivity.class));
            }
        });



        Intent intent = getIntent();
        String fname = intent.getStringExtra("fname");

        String email = intent.getStringExtra("gmail");
         number = intent.getStringExtra("number");

        String postcode = intent.getStringExtra("postcode");
        String whereDelivery = intent.getStringExtra("where_delivary");
        String prefer = intent.getStringExtra("prefer");
        String happen = intent.getStringExtra("happen");
        String quote = intent.getStringExtra("quote");
        String time = intent.getStringExtra("time");
        String option  = intent.getStringExtra("option");


        phoneCard.setOnClickListener(v -> {
            String phoneNumber = tvNumber.getText().toString().trim();
            Intent intent1 = new Intent(Intent.ACTION_DIAL);
            intent1.setData(Uri.parse("tel:" + phoneNumber));
            startActivity(intent1);
        });

        btnCall.setOnClickListener(v -> {
            String phoneNumber = tvNumber.getText().toString().trim();
            Intent intent2 = new Intent(Intent.ACTION_DIAL);
            intent2.setData(Uri.parse("tel:" + phoneNumber));
            startActivity(intent2);
        });


        // Set TextViews
        tvName.setText(fname);
        tvGmail.setText(email);
        tvNumber.setText(number);

        tvPostcode.setText(postcode);
        tvWhereDelivery.setText(whereDelivery);
        tvPrefer.setText(prefer);

        tvQuote.setText(quote);
        tvTime.setText(time);
        tvOption.setText(option);



    }
}