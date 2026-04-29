package com.example.groupassignment_mobiletechnologies;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.IOException;

public class Activity2 extends AppCompatActivity {

    private TextView tvHeader, tvResults;
    private ImageView ivPreview;
    private Button btnCamera, btnGallery, btnEdit;
    private String mode;
    private static final int REQUEST_PERMISSION = 3000;

    // Fixed Launcher: Handles both Camera and Gallery results
    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    // Check if result is a thumbnail (Camera) or a URI (Gallery)
                    Bundle extras = result.getData().getExtras();
                    Uri imageUri = result.getData().getData();

                    if (extras != null && extras.containsKey("data")) {
                        Bitmap imageBitmap = (Bitmap) extras.get("data");
                        ivPreview.setImageBitmap(imageBitmap);
                        runAnalysis(imageBitmap);
                    } else if (imageUri != null) {
                        try {
                            Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                            ivPreview.setImageBitmap(bitmap);
                            runAnalysis(bitmap);
                        } catch (IOException e) { e.printStackTrace(); }
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_2);

        // UI Initialization
        tvHeader = findViewById(R.id.tv_header_main);
        tvResults = findViewById(R.id.tv_user_guidance);
        ivPreview = findViewById(R.id.iv_display_frame);
        btnCamera = findViewById(R.id.btn_trigger_camera);
        btnGallery = findViewById(R.id.btn_trigger_gallery);
        btnEdit = findViewById(R.id.btn_nav_to_edit);

        mode = getIntent().getStringExtra("SELECTION");

        // Set placeholder based on mode
        if (mode != null) {
            if (mode.equals("Barcode")) ivPreview.setImageResource(R.drawable.barcode);
            else if (mode.equals("Content")) ivPreview.setImageResource(R.drawable.content);
            else if (mode.equals("Text")) ivPreview.setImageResource(R.drawable.text);
        }

        tvHeader.setText("Get Image from Camera or Gallery");

        // Button Listeners
        btnCamera.setOnClickListener(v -> {
            if (checkPermission()) {
                Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                cameraLauncher.launch(intent);
            }
        });

        btnGallery.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            cameraLauncher.launch(intent);
        });

        btnEdit.setOnClickListener(v -> {
            // Placeholder for Activity 5
            // startActivity(new Intent(this, Activity5.class));
        });
    }

    private boolean checkPermission() {
        String permission = android.Manifest.permission.CAMERA;
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{permission}, REQUEST_PERMISSION);
            return false;
        }
        return true;
    }

    private void runAnalysis(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        tvHeader.setText(mode + " Reader");

        if ("Barcode".equals(mode)) {
            BarcodeScanning.getClient().process(image).addOnSuccessListener(this::formatBarcodeResults);
        } else if ("Content".equals(mode)) {
            ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS).process(image).addOnSuccessListener(this::formatContentResults);
        } else if ("Text".equals(mode)) {
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).process(image).addOnSuccessListener(this::formatTextResults);
        }
    }

    private void formatBarcodeResults(java.util.List<Barcode> barcodes) {
        StringBuilder sb = new StringBuilder("Detected barcode:\n");
        int i = 1;
        for (Barcode b : barcodes) sb.append(i++).append(". ").append(b.getRawValue()).append("\n");
        finalizeUI(sb.toString());
    }

    private void formatContentResults(java.util.List<ImageLabel> labels) {
        StringBuilder sb = new StringBuilder("Recognised image content:\n");
        int i = 1;
        for (ImageLabel l : labels) sb.append(i++).append(". ").append(l.getText()).append("\n");
        finalizeUI(sb.toString());
    }

    private void formatTextResults(Text visionText) {
        StringBuilder sb = new StringBuilder("Extracted text:\n");
        int i = 1;
        for (Text.TextBlock b : visionText.getTextBlocks()) sb.append(i++).append(". ").append(b.getText()).append("\n");
        finalizeUI(sb.toString());
    }

    private void finalizeUI(String result) {
        tvResults.setText(result);
        btnEdit.setVisibility(View.VISIBLE);
    }
}