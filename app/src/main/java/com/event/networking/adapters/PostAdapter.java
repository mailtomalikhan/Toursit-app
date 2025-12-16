package com.event.networking.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;


import com.event.networking.R;
import com.event.networking.models.PostModel;
import com.squareup.picasso.Picasso;

import java.util.List;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.CustomViewHolder> {
    List<PostModel> pml;
    Context context;
    String operationType;
    private  onItemClickListener mListener;
      public  interface onItemClickListener{
          void  delete(int position);
          void  update(int position);
          void  details(int position);
        }
     public  void setOnItemClickListener(onItemClickListener listener){//item click listener initialization
          mListener=listener;
     }
     public static class  CustomViewHolder extends RecyclerView.ViewHolder{
        TextView txtEventName,txtDateAndTIme
                ,txtStatus,txtTotalMembers
                ,txtDelete,txtDetails,txtUpdates;
        ImageView imageViewEventImage;
        public CustomViewHolder(View itemView, final onItemClickListener listener) {
             super(itemView);
            txtEventName=itemView.findViewById(R.id.txtEventName);
            txtDateAndTIme=itemView.findViewById(R.id.txtDateAndTIme);

            imageViewEventImage=itemView.findViewById(R.id.imageViewEventImage);
            txtUpdates=itemView.findViewById(R.id.txtUpdates);
            txtDelete=itemView.findViewById(R.id.txtDelete);
            txtDetails=itemView.findViewById(R.id.txtDetails);
            txtDelete.setOnClickListener(new View.OnClickListener() {
                  @Override
                  public void onClick(View view) {
                      if(listener!=null){
                          listener.delete(getAdapterPosition());
                      }
                  }
              });
            txtUpdates.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(listener!=null){
                        listener.update(getAdapterPosition());
                    }
                }
            });
            txtDetails.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(listener!=null){
                        listener.details(getAdapterPosition());
                    }
                }
            });
        }
    }
    public PostAdapter(List<PostModel> pml, Context context, String type) {
        this.pml=pml;
        this.context = context;
        this.operationType=type;
    }
    @Override
    public int getItemViewType(int position) {
            return R.layout.item_post;
    }
    @Override
    public int getItemCount() {
        return  pml.size();
    }
    @Override
    public CustomViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new CustomViewHolder(LayoutInflater.from(parent.getContext()).inflate(viewType, parent, false),mListener);
    }
    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(CustomViewHolder holder, int position) {
        PostModel em=pml.get(position);
        holder.txtEventName.setText(em.getName());
        holder.txtDateAndTIme.setText("Posted on : "+em.getDateAndTime());
        if(!em.getImageURL().isEmpty()){
            Picasso.get().load(em.getImageURL())
                    .placeholder(R.drawable.place_holder)
                    .into(holder.imageViewEventImage);
        }
        if(!operationType.equals("my")){
            holder.txtUpdates.setVisibility(View.GONE);
            holder.txtDelete.setVisibility(View.GONE);
            holder.txtDetails.setText("More details");
        }
      }
}
