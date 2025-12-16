package com.event.networking;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.squareup.picasso.Picasso;

public class PostDetailsActivity extends AppCompatActivity {
   ImageView imageViewEventImage,backArrow;
   TextView txtDes,txtPostedOn,txtTitle;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_more_details);
         initViews();
         loadData();
    }

    private void loadData() {
        txtDes.setText(getIntent().getStringExtra("des"));
        txtPostedOn.setText("Posted on "+getIntent().getStringExtra("date"));
        txtTitle.setText(getIntent().getStringExtra("title"));
        String imgURL=getIntent().getStringExtra("imageURL");

        if(!imgURL.isEmpty()){
            Picasso.get().load(imgURL)
                    .placeholder(R.drawable.place_holder)
                    .into(imageViewEventImage);
        }


    }

    private void initViews() {
        backArrow=findViewById(R.id.backArrow);
        backArrow.setOnClickListener(view -> finish());
        imageViewEventImage=findViewById(R.id.imageViewEventImage);
        txtDes=findViewById(R.id.txtDes);
        txtPostedOn=findViewById(R.id.txtPostedOn);
        txtTitle=findViewById(R.id.txtTitle);
    }
}
