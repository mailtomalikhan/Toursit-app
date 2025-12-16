package com.event.networking.fragments;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.event.networking.R;
import com.event.networking.account.LoginActivity;
import com.event.networking.account.SelectionActivity;
import com.event.networking.dbc.DB;
import com.event.networking.models.UserModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import com.squareup.picasso.Picasso;


public class ProfileFragment extends Fragment {
    View view;
    ImageView imageViewProfileImage, imageViewLogout;
    TextView textViewNameTop,txtInterests,textViewPhoneNumber, textViewName, textViewEmail;
    DatabaseReference reference;
    FirebaseAuth auth;
    FirebaseUser user;
    UserModel userModel;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_profile, container, false);
        initDB();
        initViews();
        getUserData();
        return view;
    }

    private void getUserData() {
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    userModel = snapshot.getValue(UserModel.class);
                    textViewNameTop.setText(userModel.getUserName());
                    textViewName.setText("Name : "+userModel.getName());
                    textViewEmail.setText("Email : "+userModel.getUserEmail());
                   textViewPhoneNumber.setText("Phone : "+userModel.getPhoneNumber());
                    textViewNameTop.setText(userModel.getUserName());
                   txtInterests.setText("Interests : \n"+userModel.getInterests());
                    if (!userModel.getProfileImage().equals("")) {
                        downalodImage(userModel.getProfileImage());
                    }

                } else {
                    textViewName.setText(getString(R.string.null_text));
                    textViewEmail.setText(getString(R.string.null_text));
                    textViewNameTop.setText(getString(R.string.null_text));
                  }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    private void downalodImage(String imageURL) {
        Picasso.get().load(imageURL).placeholder(R.drawable.profile_place_holder)
                .into(imageViewProfileImage);
    }

    private void initDB() {
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        reference = DB.getRootReference().child("users").child(user.getUid()).child("profileData");
    }

    private void initViews() {

        txtInterests=view.findViewById(R.id.txtInterests);
        textViewPhoneNumber= view.findViewById(R.id.textViewPhoneNumber);
        imageViewProfileImage = view.findViewById(R.id.imageViewProfileImage);
        imageViewLogout = view.findViewById(R.id.imageViewLogout);
        textViewNameTop = view.findViewById(R.id.textViewNameTop);
        textViewName = view.findViewById(R.id.textViewName);
        textViewEmail = view.findViewById(R.id.textViewEmail);
       imageViewLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openLogout();
            }
        });


        imageViewProfileImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (userModel == null) {
                    Toast.makeText(getContext(), getString(R.string.profile_not_setup), Toast.LENGTH_SHORT).show();
                    return;
                }

                // startActivity(new Intent(getActivity(), ChnageImage.class));
            }
        });
    }




    private void openLogout() {
        new AlertDialog.Builder(getContext())
                .setMessage(getString(R.string.logout_message))
                .setNegativeButton(getString(R.string.no_button), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .setPositiveButton(getString(R.string.yes_button), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (user != null) {
                            auth.signOut();
                            startActivity(new Intent(getActivity(), SelectionActivity.class));
                        }
                    }
                })
                .show();
    }
}
