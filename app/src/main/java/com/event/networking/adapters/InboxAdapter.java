package com.event.networking.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.event.networking.R;
import com.event.networking.dbc.DB;
import com.event.networking.models.Inbox;
import com.event.networking.models.UserModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public class InboxAdapter extends RecyclerView.Adapter<InboxAdapter.CustomViewHolder> {
    List<Inbox> inboxes;
    Context context;
    String operationType;
    DatabaseReference reference;
    private  onItemClickListener mListener;
      public  interface onItemClickListener{
          void  contact(int position);
        }
     public  void setOnItemClickListener(onItemClickListener listener){//item click listener initialization
          mListener=listener;
     }
     public static class  CustomViewHolder extends RecyclerView.ViewHolder{
       TextView txtViewName,textViewPhoneNumber;
       Button btnContact;
       ImageView imageViewUserImage;
          public CustomViewHolder(View itemView, final onItemClickListener listener) {
             super(itemView);
              txtViewName=itemView.findViewById(R.id.txtViewName);
              textViewPhoneNumber=itemView.findViewById(R.id.textViewPhoneNumber);
              btnContact=itemView.findViewById(R.id.btnContact);
              imageViewUserImage=itemView.findViewById(R.id.imageViewUserImage);
              btnContact.setOnClickListener(new View.OnClickListener() {
                  @Override
                  public void onClick(View v) {
                      if (listener!=null){
                          int position=getAdapterPosition();
                          if(position!= RecyclerView.NO_POSITION){
                              listener.contact(position);
                          }
                      }
                  }
              });
        }
    }
    public InboxAdapter(List<Inbox> inboxes, Context context, String type) {
        this.inboxes =inboxes;
        this.context = context;
        this.operationType=type;
    }
    @Override
    public int getItemViewType(int position) {
            return R.layout.user_item;
    }
    @Override
    public int getItemCount() {
        return  inboxes.size();
    }
    @NonNull
    @Override
    public CustomViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new CustomViewHolder(LayoutInflater.from(parent.getContext()).inflate(viewType, parent, false),mListener);
    }
    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(CustomViewHolder holder, int position) {
            reference= DB.getRootReference()
                    .child("users")
                    .child(inboxes.get(position).getId())
                            .child("profileData");
            reference.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull @NotNull DataSnapshot snapshot) {
                    UserModel userModel =snapshot.getValue(UserModel.class);

                    assert userModel != null;
                    holder.txtViewName.setText(userModel.getUserName());
                    holder.textViewPhoneNumber.setText(userModel.getUserEmail());

                }
                @Override
                public void onCancelled(@NonNull @NotNull DatabaseError error) {

                }
            });





      }
}
