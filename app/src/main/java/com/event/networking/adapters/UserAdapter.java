package com.event.networking.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DecodeFormat;
import com.bumptech.glide.request.RequestOptions;
import com.event.networking.R;
import com.event.networking.models.UserModel;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.CustomViewHolder> {
    List<UserModel> ums;
    List<String> ids;
    Context context;
    String operationType;

    private  onItemClickListener mListener;
      public  interface onItemClickListener{
          void  contact(int position);

        }
     public  void setOnItemClickListener(onItemClickListener listener){//item click listener initialization
          mListener=listener;
     }
     public static class  CustomViewHolder extends RecyclerView.ViewHolder{
        ImageView imageViewUserImage;
        TextView textViewName,textViewEmail;
        ImageView imageViewChat;
          public CustomViewHolder(View itemView, final onItemClickListener listener) {
             super(itemView);

              imageViewUserImage=itemView.findViewById(R.id.imageViewUserImage);
              textViewName=itemView.findViewById(R.id.textViewName);
              textViewEmail=itemView.findViewById(R.id.textViewEmail);
              imageViewChat=itemView.findViewById(R.id.imageViewChat);

              imageViewChat.setOnClickListener(new View.OnClickListener() {
                  @Override
                  public void onClick(View view) {
                      int position=getAdapterPosition();
                      if(listener!=null){
                          listener.contact(position);
                      }
                  }
              });

        }
    }
    public UserAdapter(List<UserModel> ums, List<String> ids, Context context, String type) {
        this.ums =ums;
        this.ids=ids;
        this.context = context;
        this.operationType=type;
    }
    @Override
    public int getItemViewType(int position) {
            return R.layout.user_recycler_item;
    }
    @Override
    public int getItemCount() {
        return  ums.size();
    }
    
    @Override
    public CustomViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new CustomViewHolder(LayoutInflater.from(parent.getContext()).inflate(viewType, parent, false),mListener);
    }
    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(CustomViewHolder holder, int position) {

        holder.textViewName.setText(ums.get(position).getUserName());
        holder.textViewEmail.setText(ums.get(position).getUserEmail());

        if(!ums.get(position).getProfileImage().equals("")){
            setImage(ums.get(position).getProfileImage(),holder.imageViewUserImage);
        }

      }
    private void setImage(String plantImage,ImageView imageView) {
        int desiredWidth = 100;
        int desiredHeight = 100;
        RequestOptions options = new RequestOptions()
                .override(desiredWidth, desiredHeight) // Resize the image
                .format(DecodeFormat.PREFER_RGB_565)
                .centerCrop()
                .placeholder(R.drawable.profile_place_holder)
                .error(R.drawable.profile_place_holder);
        Glide.with(context)
                .load(plantImage)
                .apply(options)
                .into(imageView);
    }
}
