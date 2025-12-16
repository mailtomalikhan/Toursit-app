package com.event.networking.sliderActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.event.networking.R;
import com.event.networking.account.SelectionActivity;

public class nextActivityFive extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_next_five);
        Button btnSkip=findViewById(R.id.btnSkip);
        Button btnNext=findViewById(R.id.btnNext);
        btnSkip.setOnClickListener(view -> startActivity(new Intent(nextActivityFive.this, SelectionActivity.class)));
        btnNext.setOnClickListener(view ->
        {           startActivity(new Intent(nextActivityFive.this, SelectionActivity.class));
            finish();
        });
    }

}