package com.event.networking.account;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.event.networking.MainActivity;
import com.event.networking.R;
import com.event.networking.dbc.DB;
import com.event.networking.helpers.MiscHelper;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.IOException;
import java.util.UUID;

public class AfterRegActivity extends AppCompatActivity {
     ImageView imageViewProfile;
     CheckBox[] checkBoxes=new CheckBox[6];
     Button loginBtn;
    FirebaseAuth auth;
    FirebaseUser user;
    DatabaseReference reference;
    Uri imageUri=null;
    private static final int STORAGE_PERMISSION_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.after_reg);
        initDB();
        initViews();

    }
    private void initDB() {
        auth=FirebaseAuth.getInstance();
        user=auth.getCurrentUser();
        reference= DB.getRootReference()
                .child("users")
                .child(user.getUid())
                .child("profileData");
    }
    private void initViews() {
        imageViewProfile=findViewById(R.id.imageViewProfile);
        checkBoxes[0]=findViewById(R.id.checkBox2);
        checkBoxes[1]=findViewById(R.id.checkBox3);
        checkBoxes[2]=findViewById(R.id.checkBox4);
        checkBoxes[3]=findViewById(R.id.checkBox5);
        checkBoxes[4]=findViewById(R.id.checkBox6);
        checkBoxes[5]=findViewById(R.id.checkBox7);
        loginBtn=findViewById(R.id.loginBtn);
        imageViewProfile.setOnClickListener(view -> {
           openImageProcess();
        });
        loginBtn.setOnClickListener(view -> {
            uploadImage();
        });



    }
    Dialog dialog;
    private void uploadImage() {
        dialog= MiscHelper.openNetLoaderDialog(this);
        if(imageUri!=null){

            String  imageID="profileImages/" + UUID.randomUUID().toString();
            StorageReference reference1= FirebaseStorage.getInstance().getReference().child(imageID);
            reference1.putFile(imageUri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                    Toast.makeText(getApplicationContext(), "Image uploaded successfully", Toast.LENGTH_SHORT).show();
                    Task<Uri> uri2=taskSnapshot.getStorage().getDownloadUrl();
                    while (!uri2.isComplete());
                    Uri uri3=uri2.getResult();
                    String imageURL=uri3.toString();
                    reference.child("profileImage").setValue(imageURL).addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                           uploadInterst();

                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            dialog.dismiss();
                        }
                    });
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    Toast.makeText(getApplicationContext(), "can't upload image", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }
            });
        }else {
            // skip image and check interset
            uploadInterst();
        }
    }

    private void uploadInterst() {
        String interst="";

        for(CheckBox checkBox:checkBoxes){
            if(checkBox.isChecked()){
                interst+=checkBox.getText().toString()+",";
            }
        }

        //removeLastComma
        String formatedMessage=interst.replace(","," ").trim().replace(" ",",");
        reference.child("interests").setValue(formatedMessage)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        dialog.dismiss();
                        Toast.makeText(AfterRegActivity.this, "Successfull", Toast.LENGTH_SHORT).show();
                        openMainActivity();
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                          dialog.dismiss();
                        Toast.makeText(AfterRegActivity.this, ""+e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });


    }


    private void openImageProcess() {
        int androidVersion = Build.VERSION.SDK_INT;
        if (androidVersion > Build.VERSION_CODES.S_V2) {
            openStorageIntent();
        }else {
            checkStoragePermission();
        }
    }
    /********  image permission functions   *****/
    private void openStorageIntent() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction( Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select File"),1);
    }
    // photo selection
    private void checkStoragePermission() {
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    STORAGE_PERMISSION_CODE);
        } else {
            openStorageIntent();
        }
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if(requestCode==123){
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                openStorageIntent();
            }else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == 1) {
                imageUri = data.getData();
                try {
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                    imageViewProfile.setImageBitmap(bitmap);
                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Can't get image ", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }
    private void openMainActivity() {
        Intent intent = new Intent(AfterRegActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}