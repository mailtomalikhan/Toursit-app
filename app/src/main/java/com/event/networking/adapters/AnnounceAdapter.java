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
import com.event.networking.models.Announcement;
import com.event.networking.models.PostModel;
import com.squareup.picasso.Picasso;

import java.util.List;

public class AnnounceAdapter extends RecyclerView.Adapter<AnnounceAdapter.CustomViewHolder> {
    List<Announcement> pml;
    Context context;
    String operationType;
    private  onItemClickListener mListener;
      public  interface onItemClickListener{
          void  delete(int position);
          void  update(int position);
        }
     public  void setOnItemClickListener(onItemClickListener listener){//item click listener initialization
          mListener=listener;
     }
     public static class  CustomViewHolder extends RecyclerView.ViewHolder{
        TextView txtEventName,txtDateAndTIme
                ,txtDelete,txtUpdates;
        public CustomViewHolder(View itemView, final onItemClickListener listener) {
             super(itemView);
            txtEventName=itemView.findViewById(R.id.txtEventName);
            txtDateAndTIme=itemView.findViewById(R.id.txtDateAndTIme);
            txtUpdates=itemView.findViewById(R.id.txtUpdates);
            txtDelete=itemView.findViewById(R.id.txtDelete);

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

        }
    }
    public AnnounceAdapter(List<Announcement> pml, Context context, String type) {
        this.pml=pml;
        this.context = context;
        this.operationType=type;
    }
    @Override
    public int getItemViewType(int position) {
            return R.layout.item_announcement;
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
        Announcement em=pml.get(position);
        holder.txtEventName.setText(em.getTitle());
        holder.txtDateAndTIme.setText("Posted on : "+em.getDate());

        if(!operationType.equals("admin")){
            holder.txtUpdates.setVisibility(View.GONE);
            holder.txtDelete.setVisibility(View.GONE);

        }
      }
}
