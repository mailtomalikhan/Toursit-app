package com.event.networking.dbc;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class DB {
    public static DatabaseReference getRootReference(){
        return FirebaseDatabase
                .getInstance()
                .getReference()
                .child("Event Networking");
    }
}
