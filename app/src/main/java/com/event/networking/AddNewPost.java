package com.event.networking;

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
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.event.networking.dbc.DB;
import com.event.networking.helpers.MiscHelper;
import com.event.networking.models.PostModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;

import java.io.IOException;
import java.util.UUID;

public class AddNewPost extends AppCompatActivity {
    ImageView backArrow, imageViewEventImage;
    TextView txtTop;
    EditText edEventName, edDescription;
    Button buttonAdd;
    Uri imageUri = null;
    static final int STORAGE_PERMISSION_CODE = 101;
    DatabaseReference reference;
    FirebaseUser user;
    String id = "";
    PostModel pm;
    Dialog dialog;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_post);
        initDB();
        initViews();
        if (getIntent().hasExtra("id")) {
            id = getIntent().getStringExtra("id");
            getData();
        }
    }

    private void getData() {
        Dialog dialog1 = MiscHelper.openNetLoaderDialog(this);
        reference.child(id).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                dialog1.dismiss();
                pm = snapshot.getValue(PostModel.class);
                if (pm != null) {

                    edDescription.setText(pm.getDescription());
                    edEventName.setText(pm.getName());

                    if (!pm.getImageURL().isEmpty()) {
                        Picasso.get().load(pm.getImageURL())
                                .placeholder(R.drawable.place_holder)
                                .into(imageViewEventImage);
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                dialog1.dismiss();
                Toast.makeText(getApplicationContext(), "Failed to load product: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initDB() {
        reference = DB.getRootReference().child("posts");
        user = FirebaseAuth.getInstance().getCurrentUser();
    }

    private void initViews() {
        backArrow = findViewById(R.id.backArrow);
        backArrow.setOnClickListener(view -> finish());
        buttonAdd = findViewById(R.id.buttonAdd);
        imageViewEventImage = findViewById(R.id.imageViewEventImage);
        txtTop = findViewById(R.id.txtTop);
        edEventName = findViewById(R.id.edEventName);
        edDescription = findViewById(R.id.edDescription);
        imageViewEventImage.setOnClickListener(view -> openImageProcess());
        buttonAdd.setOnClickListener(view -> validateDataAndUploadIT());
    }



    private void validateDataAndUploadIT() {
        String eventName = edEventName.getText().toString().trim();
        String description = edDescription.getText().toString().trim();
        // Validate required fields
        if (eventName.isEmpty()) {
            edEventName.setError("Event name is required");
            edEventName.requestFocus();
            return;
        }
        if (description.isEmpty()) {
            edDescription.setError("Description is required");
            edDescription.requestFocus();
            return;
        }
        // Create PostModel object
        PostModel PostModel = new PostModel();
        PostModel.setName(eventName);
        PostModel.setDateAndTime(MiscHelper.currentDate()+" "+MiscHelper.currentTime());
        PostModel.setDescription(description);
        PostModel.setUserUID(user.getUid());
        // Proceed to upload image and data
        uploadImage(PostModel);
    }
    private void uploadImage(PostModel PostModel) {
        dialog = MiscHelper.openNetLoaderDialog(this);
        if (imageUri != null) {
            String imageID = "productImages/" + UUID.randomUUID().toString();
            StorageReference reference1 = FirebaseStorage.getInstance().getReference().child(imageID);
            reference1.putFile(imageUri).addOnSuccessListener(taskSnapshot -> {
                taskSnapshot.getStorage().getDownloadUrl().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String imageURL = task.getResult().toString();
                        PostModel.setImageURL(imageURL);
                        uploadFinalData(PostModel);
                    } else {
                        dialog.dismiss();
                        Toast.makeText(getApplicationContext(), "Failed to get image URL", Toast.LENGTH_SHORT).show();
                    }
                });
            }).addOnFailureListener(e -> {
                dialog.dismiss();
                Toast.makeText(getApplicationContext(), "Can't upload image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
        } else {
            if (!id.isEmpty() && pm != null) {
                PostModel.setImageURL(pm.getImageURL());
            } else {
                PostModel.setImageURL("");
            }
            uploadFinalData(PostModel);
        }
    }

    private void uploadFinalData(PostModel PostModel) {
        if (id.isEmpty()) {
            reference.push().setValue(PostModel)
                    .addOnSuccessListener(unused -> {
                        dialog.dismiss();
                        Toast.makeText(getApplicationContext(), "Successfully added", Toast.LENGTH_SHORT).show();
                        finish();
                    }).addOnFailureListener(e -> {
                        dialog.dismiss();
                        Toast.makeText(getApplicationContext(), "Failed to add: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            reference.child(id).setValue(PostModel)
                    .addOnSuccessListener(unused -> {
                        dialog.dismiss();
                        Toast.makeText(getApplicationContext(), "Successfully updated", Toast.LENGTH_SHORT).show();
                        finish();
                    }).addOnFailureListener(e -> {
                        dialog.dismiss();
                        Toast.makeText(getApplicationContext(), "Failed to update: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void openImageProcess() {
        int androidVersion = Build.VERSION.SDK_INT;
        if (androidVersion > Build.VERSION_CODES.S_V2) {
            openStorageIntent();
        } else {
            checkStoragePermission();
        }
    }

    private void openStorageIntent() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select File"), 1);
    }

    private void checkStoragePermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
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
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openStorageIntent();
            } else {
                Toast.makeText(this, "Storage permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK && requestCode == 1 && data != null) {
            imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                imageViewEventImage.setImageBitmap(bitmap);
            } catch (IOException e) {
                Toast.makeText(this, "Can't load image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }
}