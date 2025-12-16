package com.event.networking.sliderActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.event.networking.R;
import com.event.networking.account.SelectionActivity;

public class nextActivityThree extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_next_three);
        Button btnSkip=findViewById(R.id.btnSkip);
        Button btnNext=findViewById(R.id.btnNext);
        btnSkip.setOnClickListener(view -> startActivity(new Intent(nextActivityThree.this, SelectionActivity.class)));
        btnNext.setOnClickListener(view ->
        {           startActivity(new Intent(nextActivityThree.this, nextActivityFour.class));
            finish();
        });
    }

}