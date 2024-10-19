package com.example.earning.Register;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.provider.Settings.Secure;
import android.widget.EditText;
import android.widget.Toast;

import com.example.earning.R;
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

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class RegistrationActivity extends AppCompatActivity {

    AppCompatButton alreadyCreateBtn,registrationBtn;

    EditText emailBox,passwordBox,nameBox,confrimPassBox;

    android.app.ProgressDialog progressDialog;

    private  String deviceID;

    @SuppressLint("HardwareIds")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        //Identity
        alreadyCreateBtn =findViewById(R.id.alreadyCreateBtn);
        registrationBtn =findViewById(R.id.registrationBtn);
        emailBox =findViewById(R.id.emailBox);
        passwordBox =findViewById(R.id.passwordBox);
        nameBox =findViewById(R.id.nameBox);
        confrimPassBox =findViewById(R.id.confrimPassBox);

        //PrograsDialog
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Please Wait...");
        progressDialog.setCancelable(false);


        ////Firebase
        deviceID = Settings.Secure.getString(getContentResolver(), Secure.ANDROID_ID);




        ///Listener
        clickListener();



    }
    ///Method

    public void clickListener(){

        alreadyCreateBtn.setOnClickListener(v -> {
            startActivity(new Intent(getApplicationContext(), LoginActivity.class));
            finish();
        });


        registrationBtn.setOnClickListener(v -> {

            String name = nameBox.getText().toString();
            String email = emailBox.getText().toString();
            String pass = passwordBox.getText().toString();
            String confirmpass = confrimPassBox.getText().toString();

            if (name.isEmpty()){
                nameBox.setError("Name Requried");
                return;
            }
            if (email.isEmpty()){
                emailBox.setError("Email Requried");
                return;
            }
            if (pass.isEmpty()){
                passwordBox.setError("Name Requried");
                return;
            }
            if (confirmpass.isEmpty() || !pass.equals(confirmpass)){
                confrimPassBox.setError("Password Doesn't Match");
                return;
            }


            queryAccountExistance(email,pass);



        });

    }

    public void createAccount(String email,String password){

        FirebaseAuth auth = FirebaseAuth.getInstance();
        progressDialog.show();

        auth.createUserWithEmailAndPassword(email,password).addOnCompleteListener(task -> {


            if (task.isSuccessful()){
                FirebaseUser user = auth.getCurrentUser();
                assert user != null;
//                updateUi(user,email);
//                progressDialog.dismiss();
                /////Send email verification Link

                auth.getCurrentUser().sendEmailVerification()
                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                if (task.isSuccessful()){

                                    updateUi(user,email);

                                }else {
                                    Toast.makeText(RegistrationActivity.this, "Error: "+task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            }
                        });

            }
            else {
                progressDialog.dismiss();
                Toast.makeText(this, "Error"+task.getException().toString(), Toast.LENGTH_SHORT).show();
            }


        });

    }

    private void queryAccountExistance(final String email,final String pass) {

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child("users");


        Query query = ref.orderByChild("deviceId").equalTo(deviceID);

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()){
                    ///This Device Already Registered
                    Toast.makeText(RegistrationActivity.this, "This device Allready Registered on Another Email", Toast.LENGTH_SHORT).show();
                }else {
                    //device not found
                    createAccount(email,pass);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });


    }

    public void updateUi(FirebaseUser user, String email){

        String refer = email.substring(0,email.lastIndexOf("@"));
        String referCode = refer.replace(".","");

        ////Chek user allready Sing up
        @SuppressLint("HardwareIds") String deviceID = Settings.Secure.getString(getContentResolver(), Secure.ANDROID_ID);

        HashMap<String,Object> map = new HashMap<>();
        map.put("name",nameBox.getText().toString());
        map.put("email",email);
        map.put("uid",user.getUid());
        map.put("image"," ");
        map.put("coins",0);
        map.put("referCode",referCode);
        map.put("spins",2);
        map.put("deviceId",deviceID);

        final Date date = Calendar.getInstance().getTime();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH);

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH,-1); //to get yesterday
        Date previousTime = calendar.getTime();

        String dateString = dateFormat.format(previousTime);

        FirebaseDatabase.getInstance().getReference().child("Daily Chek")
                .child(user.getUid())
                .child("date")
                .setValue(dateString);


        DatabaseReference reference = FirebaseDatabase.getInstance().getReference().child("users");

        reference.child(user.getUid())
                .setValue(map)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {

                        if (task.isSuccessful()){
                            Toast.makeText(RegistrationActivity.this, "Registered,Verified Your email", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(getApplicationContext(),LoginActivity.class));
                            finish();
                        }
                        else {
                            Toast.makeText(RegistrationActivity.this, "Error"+
                                    task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                        progressDialog.dismiss();

                    }
                });


    }



}