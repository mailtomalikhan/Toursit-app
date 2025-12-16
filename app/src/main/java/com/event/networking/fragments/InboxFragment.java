package com.event.networking.fragments;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.event.networking.AllStudentsActivity;
import com.event.networking.ChatActivity;
import com.event.networking.R;
import com.event.networking.adapters.InboxAdapter;
import com.event.networking.dbc.DB;
import com.event.networking.helpers.MiscHelper;
import com.event.networking.models.Inbox;
import com.event.networking.models.UserModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class InboxFragment extends Fragment {
    LinearLayout layoutEmpty;
    RecyclerView recyclerView;
    FirebaseAuth auth;
    FirebaseUser user;
    DatabaseReference reference,referenceUser;
    List<Inbox> inboxes;
    InboxAdapter inboxAdapter;
    View view;
    UserModel userModel=null;
    Button buttonCOntactStudent;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view= inflater.inflate(R.layout.fragment_inbox, container, false);
        initDB();
        initUi();
        initRecyclerView();
        getUserData();
        return view;
    }

    private void getUserData() {
        if(userModel==null){

            Dialog dialog= MiscHelper.openNetLoaderDialog(getContext());
            referenceUser.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull @NotNull DataSnapshot snapshot) {
                    dialog.dismiss();
                    userModel=snapshot.getValue(UserModel.class);
                    getAllContactList();

                }

                @Override
                public void onCancelled(@NonNull @NotNull DatabaseError error) {

                }
            });

        }else {
            getAllContactList();
        }
    }

    private void getAllContactList() {
        recyclerView.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);
        Dialog dialog =MiscHelper.openNetLoaderDialog(getContext());
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull @NotNull DataSnapshot snapshot) {
                inboxes.clear();
                dialog.dismiss();

                for(DataSnapshot data:snapshot.getChildren()){
                    Inbox inbox=new Inbox();
                    inbox.setId(data.getKey());
                    inboxes.add(inbox);
                }
                Collections.reverse(inboxes);

                if(!inboxes.isEmpty()){
                    recyclerView.setVisibility(View.VISIBLE);
                    layoutEmpty.setVisibility(View.GONE);
                }else {
                    recyclerView.setVisibility(View.GONE);
                    layoutEmpty.setVisibility(View.VISIBLE);
                }

                inboxAdapter.notifyDataSetChanged();

            }

            @Override
            public void onCancelled(@NonNull @NotNull DatabaseError error) {

            }
        });
    }

    private void initRecyclerView() {
        inboxes=new ArrayList<>();
        inboxAdapter = new InboxAdapter(inboxes, getContext(),"user");
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext(),LinearLayoutManager.VERTICAL, false));
        recyclerView.setAdapter(inboxAdapter);
        inboxAdapter.setOnItemClickListener(new InboxAdapter.onItemClickListener() {
            @Override
            public void contact(int position) {
                Intent intent=new Intent(getActivity(), ChatActivity.class);
                intent.putExtra("chatID",inboxes.get(position).getId());
                intent.putExtra("name",userModel.getUserName());
                startActivity(intent);
            }
        });


    }

    private void initUi() {
        layoutEmpty=view.findViewById(R.id.layoutEmpty);
        recyclerView=view.findViewById(R.id.recyclerView);
        buttonCOntactStudent=view.findViewById(R.id.buttonCOntactStudent);
        buttonCOntactStudent.setOnClickListener(view -> {
          startActivity(new Intent(getActivity(), AllStudentsActivity.class));
        });
    }
    private void initDB() {
        auth=FirebaseAuth.getInstance();
        user=auth.getCurrentUser();
        reference= DB.getRootReference()
                .child("chatBox")
                .child(user.getUid());
        referenceUser= DB.getRootReference()
                .child("users")
                .child(user.getUid());
    }

}