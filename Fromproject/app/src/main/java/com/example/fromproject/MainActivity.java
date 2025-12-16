package com.example.fromproject;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.StringReader;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    userListAdapter userListAdapter;

    ArrayList<UserModel>list=new ArrayList<>();

    RecyclerView RecylerUsers;

    ProgressDialog progressDialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

         progressDialog = new ProgressDialog(MainActivity.this);
        progressDialog.setTitle("HOT TUB MOVER UK");
        progressDialog.setMessage("Please wait...");
        progressDialog.setCancelable(false); // back button will not dismiss




        RecylerUsers=findViewById(R.id.RecylerUsers);
        RecylerUsers.setLayoutManager(new LinearLayoutManager(MainActivity.this));
        userListAdapter = new userListAdapter(MainActivity.this,list);
        RecylerUsers.setAdapter(userListAdapter);



        getData();


    }

    public void getData() {

        progressDialog.show();
        String url = "https://hottubmoversuk.co.uk/from_data/data_get.php";

        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                url,
                response -> {

                    Log.d("response", response);

                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        // check status
                        if (jsonObject.getString("status").equals("success")) {

                            JSONArray jsonArray = jsonObject.getJSONArray("data");

                            list.clear(); // IMPORTANT (duplicate fix)

                            for (int i = 0; i < jsonArray.length(); i++) {

                                JSONObject obj = jsonArray.getJSONObject(i);

                                String username = obj.getString("username");
                                String email = obj.getString("email");
                                String user_num = obj.getString("user_num");
                                String rmh = obj.getString("rmh");
                                String postcode = obj.getString("postcode");
                                String delivering = obj.getString("delivering");
                                String prefer = obj.getString("prefer");
                                String option_select = obj.getString("option _select");
                                String tima_stamp = obj.getString("tima_stamp");

                                list.add(new UserModel(
                                        username,
                                        email,
                                        user_num,
                                        rmh,
                                        postcode,
                                        delivering,
                                        prefer,
                                        tima_stamp,
                                        option_select
                                ));
                            }

                            userListAdapter.notifyDataSetChanged();
                            progressDialog.dismiss();
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                },

                error -> Log.e("Volley Error", error.toString())
        );

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }



}