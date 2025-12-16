package com.event.networking.account;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;

import androidx.appcompat.app.AppCompatActivity;

import com.event.networking.R;
import com.event.networking.dbc.DB;
import com.event.networking.helpers.MiscHelper;
import com.event.networking.models.UserModel;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;


public class CreateAccount extends AppCompatActivity {
    EditText editTextName,editTextUserName, editTextEmail, editTextPassword, editTextConfirmPassword;
    Button buttonRegister;
    DatabaseReference reference;
    FirebaseAuth firebaseAuth;
    FirebaseUser firebaseUser;
    EditText edPhone;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reg);
        initDB();
        initViews();
    }
    private void initDB() {
        reference = DB.getRootReference()
                .child("users"); // users
        firebaseAuth = FirebaseAuth.getInstance();
        firebaseUser = firebaseAuth.getCurrentUser();
    }


    private void initViews() {
        editTextConfirmPassword = findViewById(R.id.editTextConfirmPassword);
        editTextName = findViewById(R.id.editTextName);
        editTextUserName=findViewById(R.id.editTextUserName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);

        buttonRegister = findViewById(R.id.buttonRegister);

        edPhone=findViewById(R.id.edPhone);

        buttonRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                registerUser();
            }
        });

    }
    Dialog dialogLoading;
    private void registerUser() {
        UserModel um = new UserModel();
        um.setName(editTextName.getText().toString());
        um.setUserEmail(editTextEmail.getText().toString());
        um.setPhoneNumber(edPhone.getText().toString());
        um.setUserName(editTextUserName.getText().toString());
        um.setPhoneNumber(edPhone.getText().toString());
        um.setProfileImage("");
        um.setInterests("");
        if (um.getUserName().equals("")) {
            editTextName.setError(getString(R.string.error_username_required)); // User Name required
        } else if (um.getUserEmail().equals("")) {
            editTextEmail.setError(getString(R.string.error_email_required)); // Email Required
        } else if (!MiscHelper.isEmailValid(um.getUserEmail())) {
            editTextEmail.setError(getString(R.string.error_invalid_email)); // Invalid Email
        } else if (editTextPassword.getText().toString().equals("")) {
            editTextPassword.setError(getString(R.string.error_password_required)); // Password required
        } else if (!editTextPassword.getText().toString().equals(editTextConfirmPassword.getText().toString())) {
            editTextConfirmPassword.setError(getString(R.string.error_confirm_password_invalid)); // Confirm password invalid
        }else  {
            dialogLoading = MiscHelper.openNetLoaderDialog(this);
            createAuth(um);
        }
    }
    private void createAuth(UserModel um) {
        firebaseAuth.createUserWithEmailAndPassword(um.getUserEmail(), editTextPassword.getText().toString())
                .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                    @Override
                    public void onSuccess(AuthResult authResult) {
                        Toast.makeText(CreateAccount.this, getString(R.string.toast_account_created), Toast.LENGTH_SHORT).show(); // Account created successfully
                        firebaseUser = firebaseAuth.getCurrentUser();
                        uploadFinalData(um);
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        dialogLoading.dismiss();
                        Toast.makeText(CreateAccount.this, "" + e.getMessage(), Toast.LENGTH_SHORT).show();
                        MiscHelper.messageDialog(CreateAccount.this,getString(R.string.dialog_error), e.getMessage());
                    }
                });
    }

    private void uploadFinalData(UserModel um) {
        reference.child(firebaseUser.getUid())
                .child("profileData") // profileData
                .setValue(um).addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        dialogLoading.dismiss();
                        Toast.makeText(getApplicationContext(), getString(R.string.toast_data_uploaded), Toast.LENGTH_SHORT).show(); // Data uploaded successfully
                        openMainActivity();
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        dialogLoading.dismiss();
                        MiscHelper.messageDialog(CreateAccount.this,getString(R.string.dialog_error_data_upload), e.getMessage());
                    }
                });
    }
    private void openMainActivity() {
        Intent intent = new Intent(CreateAccount.this, AfterRegActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}