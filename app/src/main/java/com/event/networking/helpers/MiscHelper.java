package com.event.networking.helpers;


import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.widget.TextView;

import com.event.networking.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Pattern;

public class MiscHelper {
    public static String currentDate(){
        return  new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
    }
    public static String currentTime(){
        return  new SimpleDateFormat("h:mm a", Locale.getDefault()).format(new Date());
    }
    public static boolean isEmailValid(String email_string)
    {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\."+
                "[a-zA-Z0-9_+&*-]+)*@" +
                "(?:[a-zA-Z0-9-]+\\.)+[a-z" +
                "A-Z]{2,7}$";

        Pattern pat = Pattern.compile(emailRegex);
        if (email_string == null)
            return false;
        return pat.matcher(email_string).matches();
    }
    public String getCurrentDate(){
        Calendar calendar = Calendar.getInstance();

        // Format the date
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd , HH:mm:ss", Locale.getDefault());
        return formatter.format(calendar.getTime());

    }
    public static Dialog openNetLoaderDialog(Context context) {
       Dialog dialogP=new Dialog(context);
        dialogP.setContentView(R.layout.dialog_loading);
        dialogP.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialogP.setCancelable(false);
        dialogP.show();
        return dialogP;
    }

    public static void messageDialog(Context context,String title,String message) {
        Dialog dialogP=new Dialog(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialogP.setContentView(R.layout.toast_dialog);
        dialogP.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialogP.show();
        TextView textViewTopMessage,textViewErrorMessage,buttonOkay;
        textViewTopMessage=dialogP.findViewById(R.id.textViewTopMessage);
        textViewErrorMessage=dialogP.findViewById(R.id.textViewErrorMessage);
        buttonOkay=dialogP.findViewById(R.id.buttonOkay);
        textViewTopMessage.setText(title);
        textViewErrorMessage.setText(message);
        buttonOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialogP.dismiss();
            }
        });
        dialogP.setCanceledOnTouchOutside(true);
    }

}
