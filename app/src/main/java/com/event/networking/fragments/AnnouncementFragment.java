package com.event.networking.fragments;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.event.networking.R;
import com.event.networking.adapters.AnnounceAdapter;
import com.event.networking.admin.AdminMain;
import com.event.networking.admin.ChangeKeyActivity;
import com.event.networking.dbc.DB;
import com.event.networking.helpers.MiscHelper;
import com.event.networking.models.Announcement;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class AnnouncementFragment extends Fragment {
    View view;
    RecyclerView recyclerView;
    LinearLayout layoutEmpty;
    DatabaseReference reference;
    FirebaseUser user;
    AnnounceAdapter announceAdapter;
    List<String> ids;
    List<Announcement> eml;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        view= inflater.inflate(R.layout.fragment_news, container, false);
        initDB();
        initViews();
        initRecyclerView();
        loadUserProducts();
        return view;
    }
    private void loadUserProducts() {
        Dialog dialog = MiscHelper.openNetLoaderDialog(getContext());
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
                Toast.makeText(getContext(), "" + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });


    }

    private void initRecyclerView() {
        eml = new ArrayList<>();
        ids = new ArrayList<>();
        announceAdapter = new AnnounceAdapter(eml, getContext(), "user");
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        recyclerView.setAdapter(announceAdapter);

    }


    private void initDB() {
        reference = DB.getRootReference()
                .child("announcement");
        user = FirebaseAuth.getInstance().getCurrentUser();
    }

    private void initViews() {

        recyclerView = view.findViewById(R.id.recyclerView);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);
       }
}