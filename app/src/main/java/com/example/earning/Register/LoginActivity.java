package com.example.earning.Register;


import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import com.example.earning.MainActivity;
import com.example.earning.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    AppCompatButton loginBtn,createNewBtn;
    EditText emailBox,passwordBox;

    FirebaseAuth auth;
    ProgressDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        ///Idenntity
        loginBtn = findViewById(R.id.loginBtn);
        createNewBtn = findViewById(R.id.createNewBtn);
        emailBox = findViewById(R.id.emailBox);
        passwordBox = findViewById(R.id.passwordBox);

        auth = FirebaseAuth.getInstance();

        //Make ProgreassDialog
        dialog = new ProgressDialog(this);
        dialog.setMessage("Log In....");

        clickListener();



    }

    ///Method
    private void clickListener(){

        createNewBtn.setOnClickListener(v -> {
            startActivity(new Intent(getApplicationContext(), RegistrationActivity.class));
            finish();
        });

        loginBtn.setOnClickListener(v -> {
            dialog.show();

            String email = emailBox.getText().toString();
            String pass = passwordBox.getText().toString();

            if (TextUtils.isEmpty(email)){
                emailBox.setError("Put Email");
                return;
            }
            if (TextUtils.isEmpty(pass)){
                passwordBox.setError("Put Password");
                return;
            }
            singIn(email,pass);

        });

    }

    private void singIn(String email,String pass){
        dialog.show();
        auth.signInWithEmailAndPassword(email,pass).addOnCompleteListener(task -> {
            if (task.isSuccessful()){
                //login success

                FirebaseUser user =auth.getCurrentUser();


                if (user.isEmailVerified()) {
                    dialog.dismiss();
                    Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                    startActivity(intent);
                    finish();
                }else {
                    dialog.dismiss();
                    Toast.makeText(this, "Please verify You Email", Toast.LENGTH_SHORT).show();
                }

                Toast.makeText(this, "Log in Success", Toast.LENGTH_SHORT).show();
            }else {
                dialog.dismiss();
                Toast.makeText(this, task.getException().getLocalizedMessage(), Toast.LENGTH_SHORT).show();

            }
        });


    }





}





