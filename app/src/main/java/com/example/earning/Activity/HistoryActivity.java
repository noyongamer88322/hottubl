package com.example.earning.Activity;



import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.Toast;

import com.example.earning.HistoryAdapter;
import com.example.earning.Model.HistoryModel;
import com.example.earning.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;


import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {
    private RecyclerView recyler_histrory;
    private Toolbar toolBar;
    DatabaseReference historyRef;
    HistoryAdapter adapter;
    ArrayList<HistoryModel>list;

    FirebaseAuth auth;
    private FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        init();
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        recyler_histrory.setHasFixedSize(false);
        recyler_histrory.setLayoutManager(new LinearLayoutManager(this));

        list = new ArrayList<>();
        adapter = new HistoryAdapter(list);
        recyler_histrory.setAdapter(adapter);


        historyRef = FirebaseDatabase.getInstance().getReference().child("History");



        historyRef.child(user.getUid())
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        HistoryModel model = snapshot.getValue(HistoryModel.class);
                        list.add(model);
                        adapter.notifyDataSetChanged();

                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                        Toast.makeText(HistoryActivity.this, "Errror", Toast.LENGTH_SHORT).show();
                    }
                });
//


    }

    private void init(){

        toolBar = findViewById(R.id.toolBar);
        setSupportActionBar(toolBar);
        if (getSupportActionBar() != null)
        {
            getSupportActionBar().setTitle("Histroty");
        }
        recyler_histrory = findViewById(R.id.recyler_histrory);


    }
//
//        historyRef.child(id)
//            .addValueEventListener(new ValueEventListener() {
//        @Override
//        public void onDataChange(@NonNull DataSnapshot snapshot) {
//
//            list.clear();
//            for (DataSnapshot datasnapshot : snapshot.getChildren()) {
//                HistoryModel user = datasnapshot.getValue(HistoryModel.class);
//                Log.d("Data456", "Raw data: " + user.toString());
//                if (user != null) {
//                    list.add(user);
//                }
//            }
//            adapter.notifyDataSetChanged();
//        }
//
//        @Override
//        public void onCancelled(@NonNull DatabaseError error) {
//
//            Toast.makeText(HistoryActivity.this, "Errror", Toast.LENGTH_SHORT).show();
//        }
//    });
////

}