package com.event.networking.account;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.event.networking.MainActivity;
import com.event.networking.R;
import com.event.networking.sliderActivity.nextActivityTwo;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
@SuppressLint("CustomSplashScreen")
public class SplashScreen extends AppCompatActivity {
    FirebaseUser user;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);
        user=FirebaseAuth.getInstance().getCurrentUser();
        runThreadDelay();
    }
    private void runThreadDelay() {
        Thread myThread = new Thread() {
            @Override
            public void run() {
                try {
                    sleep(2500);
                        if(!isLogin()){
                         startActivity(new Intent(SplashScreen.this, nextActivityTwo.class));
                        }else {
                            startActivity(new Intent(SplashScreen.this, MainActivity.class));
                        }
                    finish();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        };
        myThread.start();
    }
    private boolean isLogin() {
        return user != null;
    }
}