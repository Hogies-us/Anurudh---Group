package com.example.groupassignment_mobiletechnologies;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton barcodeButton = findViewById(R.id.buttonBarcodeReader);
        ImageButton contentButton = findViewById(R.id.buttonContentReader);
        ImageButton textButton = findViewById(R.id.buttonTextReader);
        Button listImageButton = findViewById(R.id.buttonListOfAnalysedImages);

        // Re-usable click listener to stay efficient and avoid duplication
        View.OnClickListener readerClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // All three lead to the same Activity class to stay under the 5-activity limit
                Intent intent = new Intent(MainActivity.this, Activity2.class);

                int id = v.getId();
                if (id == R.id.buttonBarcodeReader) {
                    intent.putExtra("SELECTION", "Barcode");
                } else if (id == R.id.buttonContentReader) {
                    intent.putExtra("SELECTION", "Content");
                } else if (id == R.id.buttonTextReader) {
                    intent.putExtra("SELECTION", "Text");
                }

                startActivity(intent);
            }
        };

        // Assign listeners to the reader buttons
        barcodeButton.setOnClickListener(readerClickListener);
        contentButton.setOnClickListener(readerClickListener);
        textButton.setOnClickListener(readerClickListener);

        // Setup the List button (uncommented and updated for Activity 6)
//        listImageButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(MainActivity.this, Activity6ListView.class);
//                startActivity(intent);
//            }
        };
    }
