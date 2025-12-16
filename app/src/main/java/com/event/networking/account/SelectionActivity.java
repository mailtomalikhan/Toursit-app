package com.event.networking.account;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import com.event.networking.R;
import com.event.networking.admin.AdminLogin;

public class SelectionActivity extends AppCompatActivity {
    Button registerPageBtn,loginPageBtn;
    TextView txtAdmin;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_selection);
        initViews();
    }

    private void initViews() {
        registerPageBtn=findViewById(R.id.registerPageBtn);
        loginPageBtn=findViewById(R.id.loginPageBtn);
        registerPageBtn.setOnClickListener(view ->startActivity(new Intent(SelectionActivity.this,CreateAccount.class)));
         loginPageBtn.setOnClickListener(view ->startActivity(new Intent(SelectionActivity.this,LoginActivity.class)));
        txtAdmin=findViewById(R.id.txtAdmin);
        txtAdmin.setOnClickListener(view ->
                startActivity(new Intent(SelectionActivity.this, AdminLogin.class))
                );
    }
}