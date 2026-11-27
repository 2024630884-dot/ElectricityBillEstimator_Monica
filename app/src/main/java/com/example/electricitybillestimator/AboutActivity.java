package com.example.electricitybillestimator;


import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        TextView textInfo = findViewById(R.id.textInfo);
        TextView textUrl = findViewById(R.id.textUrl);

        String info = "Student Name: MONICA NAGI ANAK SAIN\n" +
                "Student ID: 2024630884\n" +
                "Class: CDCS2515A\n" +
                "Course: ICT602 - MOBILE TECHNOLOGY AND DEVELOPMENT\n\n" +
                "© 2026 Current. All Right Reserved\n" +
                "ElectricityBillEstimator";
        textInfo.setText(info);

        SpannableString spannableString = new SpannableString("GitHub Repository");
        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/username/yourrepo")));
            }
        };
        spannableString.setSpan(clickableSpan, 0, spannableString.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        textUrl.setText(spannableString);
        textUrl.setMovementMethod(LinkMovementMethod.getInstance());
    }
}
