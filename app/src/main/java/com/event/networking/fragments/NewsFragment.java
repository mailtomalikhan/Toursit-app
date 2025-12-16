package com.event.networking.fragments;


import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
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

import com.event.networking.PostDetailsActivity;
import com.event.networking.R;
import com.event.networking.adapters.PostAdapter;
import com.event.networking.dbc.DB;
import com.event.networking.helpers.MiscHelper;
import com.event.networking.models.PostModel;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NewsFragment extends Fragment {
    View view;
    RecyclerView recyclerView;
    LinearLayout layoutEmpty;
    DatabaseReference reference;
    FirebaseUser user;
    PostAdapter postAdapter;
    List<String> ids;
    List<PostModel> eml;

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
        Dialog dialog= MiscHelper.openNetLoaderDialog(getContext());
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                dialog.dismiss();
                ids.clear();
                eml.clear();
                for(DataSnapshot data:snapshot.getChildren()){
                    eml.add(data.getValue(PostModel.class));
                    ids.add(data.getKey());
                }
                Collections.reverse(eml);
                Collections.reverse(ids);
                if(eml.isEmpty()){
                    layoutEmpty.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                }else {
                    layoutEmpty.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                }
                postAdapter.notifyDataSetChanged();

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                dialog.dismiss();
                Toast.makeText(getContext(), ""+error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });


    }

    private void initRecyclerView() {
        eml=new ArrayList<>();
        ids=new ArrayList<>();
        postAdapter=new PostAdapter(eml,getContext(),"events");
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext(),LinearLayoutManager.VERTICAL,false));
        recyclerView.setAdapter(postAdapter);
        postAdapter.setOnItemClickListener(new PostAdapter.onItemClickListener() {
            @Override
            public void delete(int position) {




            }
            @Override
            public void update(int position) {

            }
            @Override
            public void details(int position) {
                Intent intent=new Intent(getActivity(),PostDetailsActivity.class);
                intent.putExtra("des",eml.get(position).getDescription());
                intent.putExtra("title",eml.get(position).getName());
                intent.putExtra("date",eml.get(position).getDateAndTime());
                intent.putExtra("imageURL",eml.get(position).getImageURL());
                    startActivity(intent);
            }

        });
    }



    private void initDB() {
        reference= DB.getRootReference()
                .child("posts");
        user= FirebaseAuth.getInstance().getCurrentUser();
    }
    private void initViews() {
        recyclerView=view.findViewById(R.id.recyclerView);
        layoutEmpty=view.findViewById(R.id.layoutEmpty);
    }
}