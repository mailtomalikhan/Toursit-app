package com.event.networking.admin;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;


import com.event.networking.R;
import com.event.networking.dbc.DB;
import com.event.networking.helpers.MiscHelper;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class AdminLogin extends AppCompatActivity {
    ImageView backArrow;
    EditText editTextKey;
    Button buttonAccess;
    DatabaseReference reference;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.a_activity_admin_login);
        initDB();
        initViews();
    }

    private void initDB() {
        reference = DB.getRootReference()
                .child("admin")
                .child("adminKey");
    }

    private void initViews() {
        backArrow = findViewById(R.id.backArrow);
        editTextKey = findViewById(R.id.editTextKey);
        buttonAccess = findViewById(R.id.buttonAccess);
        backArrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        buttonAccess.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkAccess();
            }
        });
    }

    private void checkAccess() {
        String key = editTextKey.getText().toString();
        if (key.equals("")) {
            editTextKey.setError("Key Required");
        } else {
            Dialog loadingDialog = MiscHelper.openNetLoaderDialog(this);
            reference.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        loadingDialog.dismiss();
                        String appAccessKey = snapshot.getValue(String.class);
                        if (appAccessKey.equals(key)) {
                            Toast.makeText(AdminLogin.this, getString(R.string.access_successful), Toast.LENGTH_SHORT).show();
                            openMainActivity();
                        } else {
                            Toast.makeText(AdminLogin.this, getString(R.string.access_failed), Toast.LENGTH_SHORT).show();
                        }

                    } else {
                        loadingDialog.dismiss();
                        reference.setValue("12345");
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    loadingDialog.dismiss();
                }
            });
        }
    }

    private void openMainActivity() {
        Intent intent = new Intent(AdminLogin.this, AdminMain.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
