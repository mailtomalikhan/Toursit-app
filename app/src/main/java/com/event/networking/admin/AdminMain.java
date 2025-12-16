package com.event.networking.admin;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.event.networking.PostDetailsActivity;
import com.event.networking.R;
import com.event.networking.adapters.AnnounceAdapter;
import com.event.networking.adapters.PostAdapter;
import com.event.networking.dbc.DB;
import com.event.networking.helpers.MiscHelper;
import com.event.networking.models.Announcement;
import com.event.networking.models.PostModel;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class AdminMain extends AppCompatActivity {
    ImageView backArrow, imageViewLogout;
    TextView textViewKey;
    RecyclerView recyclerView;
    LinearLayout layoutEmpty;
    DatabaseReference reference;
    FirebaseUser user;
    AnnounceAdapter announceAdapter;
    List<String> ids;
    List<Announcement> eml;
    Button buttonBuySell;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_main);
        initDB();
        initViews();
        initRecyclerView();
        loadUserProducts();
    }

    private void loadUserProducts() {
        Dialog dialog = MiscHelper.openNetLoaderDialog(this);
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                dialog.dismiss();
                ids.clear();
                eml.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    eml.add(data.getValue(Announcement.class));
                    ids.add(data.getKey());
                }
                Collections.reverse(eml);
                Collections.reverse(ids);
                if (eml.isEmpty()) {
                    layoutEmpty.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    layoutEmpty.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                }
                announceAdapter.notifyDataSetChanged();

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                dialog.dismiss();
                Toast.makeText(getApplicationContext(), "" + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });


    }

    private void initRecyclerView() {
        eml = new ArrayList<>();
        ids = new ArrayList<>();
        announceAdapter = new AnnounceAdapter(eml, this, "admin");
        recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        recyclerView.setAdapter(announceAdapter);
        announceAdapter.setOnItemClickListener(new AnnounceAdapter.onItemClickListener() {
            @Override
            public void delete(int position) {
                    openDeleteAlert(position);
            }

            @Override
            public void update(int position) {
                opendDialog(position);
            }
        });
    }


    private void initDB() {
        reference = DB.getRootReference()
                .child("announcement");
        user = FirebaseAuth.getInstance().getCurrentUser();
    }

    private void initViews() {
        backArrow = findViewById(R.id.backArrow);
        backArrow.setOnClickListener(view -> finish());
        imageViewLogout = findViewById(R.id.imageViewLogout);
        textViewKey = findViewById(R.id.textViewKey);
        textViewKey.setOnClickListener(view ->
                startActivity(new Intent(AdminMain.this, ChangeKeyActivity.class))
        );
        recyclerView = findViewById(R.id.recyclerView);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        buttonBuySell=findViewById(R.id.buttonBuySell);
        buttonBuySell.setOnClickListener(view -> opendDialog(-1));
    }

    private void opendDialog(int position) {
        Dialog dialog=new Dialog(this);
        dialog.setContentView(R.layout.dialog_announce);
        dialog.show();
        EditText edDescription=dialog.findViewById(R.id.edDescription);
        Button buttonAdd=dialog.findViewById(R.id.buttonAdd);
        if(position!=-1){
            buttonAdd.setText("Update");
            edDescription.setText(eml.get(position).getTitle());
        }
        buttonAdd.setOnClickListener(view -> {
            String text=edDescription.getText().toString();
            if(text.isEmpty()){
                edDescription.setError("Cant post empty");
            }else {
                dialog.dismiss();
                upload(text,position);
            }
        });



    }

    private void upload(String text,int pos) {
        Announcement an=new Announcement();
        an.setTitle(text);
        an.setDate(MiscHelper.currentDate()+"  : "+MiscHelper.currentTime());
       Dialog dialog=MiscHelper.openNetLoaderDialog(this);
       if(pos==-1){
           reference.push().setValue(an).addOnSuccessListener(new OnSuccessListener<Void>() {
               @Override
               public void onSuccess(Void unused) {
                   dialog.dismiss();
                   Toast.makeText(AdminMain.this, "uploaded successfully", Toast.LENGTH_SHORT).show();
               }
           }).addOnFailureListener(new OnFailureListener() {
               @Override
               public void onFailure(@NonNull Exception e) {
                   dialog.dismiss();
                   Toast.makeText(AdminMain.this, ""+e.getMessage(), Toast.LENGTH_SHORT).show();
               }
           });
       }else {
           reference.child(ids.get(pos)).setValue(an).addOnSuccessListener(new OnSuccessListener<Void>() {
               @Override
               public void onSuccess(Void unused) {
                   dialog.dismiss();
                   Toast.makeText(AdminMain.this, "uploaded successfully", Toast.LENGTH_SHORT).show();
               }
           }).addOnFailureListener(new OnFailureListener() {
               @Override
               public void onFailure(@NonNull Exception e) {
                   dialog.dismiss();
                   Toast.makeText(AdminMain.this, ""+e.getMessage(), Toast.LENGTH_SHORT).show();
               }
           });
       }




    }
    private void openDeleteAlert(int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete alert")
                .setMessage("Are you sure to delete announcement")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.dismiss();
                        deleteItFinally(position);
                    }
                }).setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.dismiss();
                    }
                }).show();
    }
    private void deleteItFinally(int position) {
        Dialog dialog=MiscHelper.openNetLoaderDialog(this);
        reference.child(ids.get(position))
                .removeValue().addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        dialog.dismiss();
                        Toast.makeText(getApplicationContext(), "Successfully deleted", Toast.LENGTH_SHORT).show();
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        dialog.dismiss();
                        Toast.makeText(getApplicationContext(), ""+e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })      ;


    }
}