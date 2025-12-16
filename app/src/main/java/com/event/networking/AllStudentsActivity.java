package com.event.networking;


import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.event.networking.adapters.UserAdapter;
import com.event.networking.dbc.DB;
import com.event.networking.helpers.MiscHelper;
import com.event.networking.models.UserModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;


public class AllStudentsActivity extends AppCompatActivity {
    LinearLayout layoutEmpty;
    EditText editTextSearch;
    RecyclerView recyclerView;
    List<UserModel> umsSorted;
    List<UserModel> umsUnsorted;
    List<String> idsSorted;
    List<String> idsUnsorted;
    UserAdapter userAdapter;
    DatabaseReference referenceUser;
    ImageView backArrow;
    String type="";
    private static final int STORAGE_PERMISSION_CODE = 101;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_users);
        type=getIntent().getStringExtra("type");
        initDb();
        initViews();
        initRecyclerView();
        getAllUsers();
    }
    private void getAllUsers() {
        Dialog dialog= MiscHelper.openNetLoaderDialog(this);
        referenceUser.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                idsSorted.clear();
                umsSorted.clear();
                umsUnsorted.clear();
                idsUnsorted.clear();
                dialog.dismiss();
                for(DataSnapshot  data:snapshot.getChildren()){
                    UserModel um=data.child("profileData").getValue(UserModel.class);


                        idsUnsorted.add(data.getKey());
                        umsUnsorted.add(um);

                }
                umsSorted.addAll(umsUnsorted);
                idsSorted.addAll(idsUnsorted);

                if(!umsUnsorted.isEmpty()){
                    layoutEmpty.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                }else {
                    layoutEmpty.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                }
                userAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                dialog.dismiss();
                Toast.makeText(getApplicationContext(), ""+error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void initRecyclerView() {
        umsSorted=new ArrayList<>();
        umsUnsorted=new ArrayList<>();
        idsSorted=new ArrayList<>();
        idsUnsorted=new ArrayList<>();
        userAdapter=new UserAdapter(umsSorted,idsSorted,this,"admin");
        recyclerView.setLayoutManager(new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false));
        recyclerView.setAdapter(userAdapter);
      userAdapter.setOnItemClickListener(new UserAdapter.onItemClickListener() {
          @Override
          public void contact(int position) {
              Intent intent=new Intent(AllStudentsActivity.this, ChatActivity.class);
              intent.putExtra("chatID",idsSorted.get(position));
              intent.putExtra("name",umsSorted.get(position).getUserName());
              startActivity(intent);
          }
      });

    }



    private void initDb() {

        referenceUser= DB.getRootReference()
                .child("users");
    }
    private void initViews() {
        layoutEmpty=findViewById(R.id.layoutEmpty);
        editTextSearch=findViewById(R.id.editTextSearch);
        recyclerView=findViewById(R.id.recyclerView);
        backArrow=findViewById(R.id.backArrow);
        backArrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
              finish();
            }
        });

        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }
            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                String searchTag=editTextSearch.getText().toString().toLowerCase();
                String searchTag2=editTextSearch.getText().toString().trim();
                umsSorted.clear();
                idsSorted.clear();
                if(searchTag.isEmpty()){
                    umsSorted.addAll(umsUnsorted);
                    idsSorted.addAll(idsUnsorted);
                }else {
                    for(int i=0;i<umsUnsorted.size();i++){
                        if(umsUnsorted.get(i).getUserName().toLowerCase().contains(searchTag) ||umsUnsorted.get(i).getUserEmail().toLowerCase().contains(searchTag)||idsUnsorted.get(i).equals(searchTag2)){
                            umsSorted.add(umsUnsorted.get(i));
                            idsSorted.add(idsUnsorted.get(i));
                        }
                        userAdapter.notifyDataSetChanged();
                    }
                }

            }
        });

    }




}