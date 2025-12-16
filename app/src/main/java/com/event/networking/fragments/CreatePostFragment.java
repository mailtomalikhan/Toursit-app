package com.event.networking.fragments;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.event.networking.AddNewPost;
import com.event.networking.PostDetailsActivity;
import com.event.networking.R;
import com.event.networking.adapters.PostAdapter;
import com.event.networking.dbc.DB;
import com.event.networking.helpers.MiscHelper;
import com.event.networking.models.PostModel;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CreatePostFragment extends Fragment {
    View view;
    Button buttonBuySell;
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
        view= inflater.inflate(R.layout.fragment_create_post, container, false);
        initDB();
        initViews();
        initRecyclerView();
        loadUserProducts();
        return view;
    }

    private void loadUserProducts() {
        Query query=reference.orderByChild("userUID").equalTo(user.getUid());
        Dialog dialog= MiscHelper.openNetLoaderDialog(getContext());
        query.addValueEventListener(new ValueEventListener() {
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
        postAdapter=new PostAdapter(eml,getContext(),"my");
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext(),LinearLayoutManager.VERTICAL,false));
        recyclerView.setAdapter(postAdapter);
        postAdapter.setOnItemClickListener(new PostAdapter.onItemClickListener() {
            @Override
            public void delete(int position) {
                openDeleteAlert(position);
            }

            @Override
            public void update(int position) {
                startActivity(new Intent(getActivity()
                , AddNewPost.class).putExtra("id",ids.get(position)));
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
    private void openDeleteAlert(int position) {
        new AlertDialog.Builder(getContext())
                .setTitle("Delete alert")
               .setMessage("Are you sure to delete event: "+eml.get(position).getName())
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
     Dialog dialog=MiscHelper.openNetLoaderDialog(getContext());
        reference.child(ids.get(position))
             .removeValue().addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        dialog.dismiss();
                        Toast.makeText(getContext(), "Successfully deleted", Toast.LENGTH_SHORT).show();
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        dialog.dismiss();
                        Toast.makeText(getContext(), ""+e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })      ;


    }
    private void initDB() {
        reference= DB.getRootReference()
                .child("posts");
        user= FirebaseAuth.getInstance().getCurrentUser();
    }

    private void initViews() {
        buttonBuySell=view.findViewById(R.id.buttonBuySell);
        recyclerView=view.findViewById(R.id.recyclerView);
        layoutEmpty=view.findViewById(R.id.layoutEmpty);
        buttonBuySell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getActivity(), AddNewPost.class));
            }
        });


    }
}