package com.example.electricitybillcalculatorainina;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);


        Button githubLink = findViewById(R.id.githubLink);



        // GitHub Button
        githubLink.setOnClickListener(v -> {

            String githubUrl =
                    "https://github.com/nienanizam29/ElectricityBillCalculatorAinina";

            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse(githubUrl));

            startActivity(intent);
        });
    }
}
