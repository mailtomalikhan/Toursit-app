 package com.event.networking;

 import android.app.Dialog;
 import android.content.Intent;
 import android.media.AudioManager;
 import android.media.ToneGenerator;
 import android.net.Uri;
 import android.os.Bundle;
 import android.view.View;
 import android.widget.EditText;
 import android.widget.ImageView;
 import android.widget.TextView;
 import android.widget.Toast;

 import androidx.annotation.NonNull;
 import androidx.annotation.Nullable;
 import androidx.appcompat.app.AppCompatActivity;
 import androidx.recyclerview.widget.LinearLayoutManager;
 import androidx.recyclerview.widget.RecyclerView;


 import com.event.networking.adapters.ChatAdapter;
 import com.event.networking.dbc.DB;
 import com.event.networking.helpers.MiscHelper;
 import com.event.networking.models.Message;
 import com.event.networking.models.UserModel;
 import com.google.android.gms.tasks.OnFailureListener;
 import com.google.android.gms.tasks.OnSuccessListener;
 import com.google.firebase.auth.FirebaseAuth;
 import com.google.firebase.auth.FirebaseUser;
 import com.google.firebase.database.ChildEventListener;
 import com.google.firebase.database.DataSnapshot;
 import com.google.firebase.database.DatabaseError;
 import com.google.firebase.database.DatabaseReference;
 import com.google.firebase.database.FirebaseDatabase;
 import com.google.firebase.database.ValueEventListener;
 import org.jetbrains.annotations.NotNull;

 import java.util.ArrayList;
 import java.util.List;

 public class ChatActivity extends AppCompatActivity {
     String id = "";
     String name = "";
     String userNotificationID="";

     FirebaseAuth auth;
     FirebaseUser user;
     DatabaseReference referenceSideOne,referenceSideTwo,reference;
     ImageView backArrow, imageViewSendBtn;
     RecyclerView recyclerView;
     EditText editTextUserInput;
     TextView txtName;
     UserModel userModel=null;

     List<Message> messages;
     List<Message> garMessages;
     ChatAdapter chatAdapter;
     private ToneGenerator toneGen1;
     ImageView imageViewSendImage;
     Uri imageUri=null;



     @Override
     protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState);
         setContentView(R.layout.activity_chat);
         getIntentData();
         initBD();
         getUserData();
         initUI();
         initRecyclerView();
         getAllMessages();
     }



     private void initRecyclerView() {
         messages=new ArrayList<>();
         garMessages=new ArrayList<>();
         chatAdapter = new ChatAdapter(messages, this,"original");
         recyclerView.setLayoutManager(new LinearLayoutManager(this,LinearLayoutManager.VERTICAL, false));
         recyclerView.setAdapter(chatAdapter);
     }

     private void getAllMessages() {

         referenceSideOne.addChildEventListener(new ChildEventListener() {
             @Override
             public void onChildAdded(@NonNull @NotNull DataSnapshot snapshot, @Nullable @org.jetbrains.annotations.Nullable String previousChildName) {
                 Message message=snapshot.getValue(Message.class);
                 messages.add(message);
                 if(message.getMessageType().equals("other")){
                     toneGen1.startTone(ToneGenerator.TONE_CDMA_PIP, 150);
                 }

                 chatAdapter.notifyDataSetChanged();
                 if (!checkItemVisibility())
                     recyclerView.smoothScrollToPosition(chatAdapter.getItemCount() - 1);
             }

             @Override
             public void onChildChanged(@NonNull @NotNull DataSnapshot snapshot, @Nullable @org.jetbrains.annotations.Nullable String previousChildName) {
                 Message message=snapshot.getValue(Message.class);
                 messages.add(message);
                 Toast.makeText(getApplicationContext(), "New Message recived", Toast.LENGTH_SHORT).show();
                 if(message.getMessageType().equals("other")){
                     toneGen1.startTone(ToneGenerator.TONE_CDMA_PIP, 150);
                 }
                 chatAdapter.notifyDataSetChanged();
                 if (!checkItemVisibility())
                     recyclerView.smoothScrollToPosition(chatAdapter.getItemCount() - 1);
             }

             @Override
             public void onChildRemoved(@NonNull @NotNull DataSnapshot snapshot) {

             }

             @Override
             public void onChildMoved(@NonNull @NotNull DataSnapshot snapshot, @Nullable @org.jetbrains.annotations.Nullable String previousChildName) {

             }

             @Override
             public void onCancelled(@NonNull @NotNull DatabaseError error) {

             }
         });


     }

     private void getUserData() {
         if(userModel==null){


             Dialog dialog= MiscHelper.openNetLoaderDialog(this);
             reference.addListenerForSingleValueEvent(new ValueEventListener() {
                 @Override
                 public void onDataChange(@NonNull @NotNull DataSnapshot snapshot) {
                     dialog.dismiss();
                     if(snapshot.exists()){
                         userModel=snapshot.getValue(UserModel.class);
                     }else {
                         userModel=new UserModel();
                         userModel.setUserName(name);
                     }
                 }

                 @Override
                 public void onCancelled(@NonNull @NotNull DatabaseError error) {
                     dialog.dismiss();
                 }
             });
         }
     }

     private void initUI() {
         toneGen1 = new ToneGenerator(AudioManager.STREAM_MUSIC, 100);
         backArrow = findViewById(R.id.backArrow);
         backArrow.setOnClickListener(new View.OnClickListener() {
             @Override
             public void onClick(View v) {
                 finish();
             }
         });

         imageViewSendBtn = findViewById(R.id.imageViewSendBtn);
         recyclerView = findViewById(R.id.recyclerView);
         editTextUserInput = findViewById(R.id.editTextUserInput);
         txtName = findViewById(R.id.txtName);
         txtName.setText(name);









         imageViewSendBtn.setOnClickListener(new View.OnClickListener() {
             @Override
             public void onClick(View v) {
                 Message message=new Message();
                 message.setMessage(editTextUserInput.getText().toString());
                 message.setMessageType("my");
                 message.setUserName(userModel.getUserName());
                 message.setMediaType("text");
                 message.setDate(MiscHelper.currentDate());
                 if(message.getMessage().equals("")){
                     Toast.makeText(ChatActivity.this, "Please enter message", Toast.LENGTH_SHORT).show();
                 }else {
                     editTextUserInput.setText("");

                     referenceSideOne.push().setValue(message).addOnSuccessListener(new OnSuccessListener<Void>() {
                         @Override
                         public void onSuccess(Void unused) {
                             message.setMessageType("other");
                             referenceSideTwo.push().setValue(message).addOnSuccessListener(new OnSuccessListener<Void>() {
                                 @Override
                                 public void onSuccess(Void unused) {
                                     if(userNotificationID.equals("")){
                                         DatabaseReference referenceNotification
                                                 = FirebaseDatabase.getInstance()
                                                 .getReference()
                                                 .child("notificationIDs");
                                         referenceNotification.child(id).addListenerForSingleValueEvent(new ValueEventListener() {
                                             @Override
                                             public void onDataChange(@NonNull DataSnapshot snapshot) {
                                                 if(snapshot.exists()){

                                                 }else {
                                                    // Toast.makeText(getApplicationContext(), "User Not using updated app, so we are unable to send notification", Toast.LENGTH_LONG).show();
                                                 }
                                             }

                                             @Override
                                             public void onCancelled(@NonNull DatabaseError error) {

                                             }
                                         });

                                     }else {
                                     }
                                 }
                             }).addOnFailureListener(new OnFailureListener() {
                                 @Override
                                 public void onFailure(@NonNull @NotNull Exception e) {

                                 }
                             });
                         }
                     }).addOnFailureListener(new OnFailureListener() {
                         @Override
                         public void onFailure(@NonNull @NotNull Exception e) {
                         }
                     });
                 }
             }
         });



     }



     private void initBD() {
         auth = FirebaseAuth.getInstance();
         user = auth.getCurrentUser();
         reference = DB.getRootReference()
                 .child("users")
                 .child(user.getUid());
         referenceSideOne = DB.getRootReference()
                 .child("chatBox")
                 .child(user.getUid())
                 .child(id);

         referenceSideTwo =DB.getRootReference()
                 .child("chatBox")
                 .child(id)
                 .child(user.getUid());


     }

     private void getIntentData() {
         Intent intent = getIntent();
         id = intent.getStringExtra("chatID");
         name = intent.getStringExtra("name");
         // Toast.makeText(getApplicationContext(), id, Toast.LENGTH_LONG).show();



     }
     boolean checkItemVisibility() {
         LinearLayoutManager layoutManager = ((LinearLayoutManager) recyclerView.getLayoutManager());
         int pos = layoutManager.findLastCompletelyVisibleItemPosition();
         int numItems = recyclerView.getAdapter().getItemCount();
         return (pos >= numItems);
     }
 }