package com.event.networking.admin;

import android.app.Dialog;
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
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ChangeKeyActivity extends AppCompatActivity {

    ImageView backArrow;
    EditText editTextCurrentKey, editTextNewKey;
    Button buttonUpdate;

    DatabaseReference reference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_key);

        initDB();
        initViews();
    }

    private void initViews() {
        backArrow = findViewById(R.id.backArrow);
        backArrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        editTextCurrentKey = findViewById(R.id.editTextCurrentKey);
        editTextNewKey = findViewById(R.id.editTextNewKey);
        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String currentKey = editTextCurrentKey.getText().toString();
                String newKey = editTextNewKey.getText().toString();
                if (currentKey.equals("")) {
                    editTextCurrentKey.setError(getString(R.string.current_key_required));
                } else if (newKey.equals("")) {
                    editTextNewKey.setError(getString(R.string.new_key_required));
                } else {
                    doChanges(currentKey, newKey);
                }
            }
        });
    }

    private void doChanges(String currentKey, String newKey) {
        Dialog dialog = MiscHelper.openNetLoaderDialog(this);
        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String appAccessKey = snapshot.getValue(String.class);
                    if (currentKey.equals(appAccessKey)) {
                        reference.setValue(newKey).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                editTextCurrentKey.setText("");
                                editTextNewKey.setText("");
                                dialog.dismiss();
                                Toast.makeText(ChangeKeyActivity.this, getString(R.string.key_updated_successfully), Toast.LENGTH_SHORT).show();
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                dialog.dismiss();
                                Toast.makeText(ChangeKeyActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        dialog.dismiss();
                        editTextCurrentKey.setError(getString(R.string.incorrect_current_key));
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                dialog.dismiss();
                Toast.makeText(ChangeKeyActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initDB() {
        reference = DB.getRootReference()
                .child("admin")
                .child("adminKey");
    }
}
