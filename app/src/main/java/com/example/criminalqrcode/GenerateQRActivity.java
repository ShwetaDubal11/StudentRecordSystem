package com.example.criminalqrcode;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
public class GenerateQRActivity extends AppCompatActivity {
    EditText editTextData;
    Button btnGenerate, btnDownload;
    ImageView imageViewQR;
    Bitmap qrBitmap; // store generated QR

    private static final int STORAGE_PERMISSION_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_generate_qr);

        editTextData = findViewById(R.id.editTextData);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnDownload = findViewById(R.id.btnDownload);
        imageViewQR = findViewById(R.id.imageViewQR);

        // Generate QR Code
        btnGenerate.setOnClickListener(v -> {
            String data = editTextData.getText().toString().trim();
            if (data.isEmpty()) {
                Toast.makeText(this, "Enter some data!", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                MultiFormatWriter writer = new MultiFormatWriter();
                BitMatrix matrix = writer.encode(data, BarcodeFormat.QR_CODE, 500, 500);

                BarcodeEncoder encoder = new BarcodeEncoder();
                qrBitmap = encoder.createBitmap(matrix);

                imageViewQR.setImageBitmap(qrBitmap);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });


        // Download QR Code
        btnDownload.setOnClickListener(v -> {
            if (qrBitmap == null) {
                Toast.makeText(this, "Generate QR code first!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) {
                // For Android 9 and below, request permission if not granted
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                            STORAGE_PERMISSION_CODE);
                } else {
                    saveImage(qrBitmap);
                }
            } else {
                // For Android 10+ no permission needed for MediaStore saving
                saveImage(qrBitmap);
            }
        });
    }

    // Handle permission request result
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (qrBitmap != null) {
                    saveImage(qrBitmap);
                }
            } else {
                Toast.makeText(this, "Storage permission denied!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Save QR as image
    private void saveImage(Bitmap bitmap) {
        try {
            String filename = "QR_" + System.currentTimeMillis() + ".png";
            Log.d("QR_SAVE", "Saving file: " + filename);

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, filename);
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/QRGenerator");
                values.put(MediaStore.Images.Media.IS_PENDING, 1);

                Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                Log.d("QR_SAVE", "URI = " + uri);

                if (uri != null) {
                    OutputStream fos = getContentResolver().openOutputStream(uri);
                    if (fos != null) {
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
                        fos.flush();
                        fos.close();

                        values.clear();
                        values.put(MediaStore.Images.Media.IS_PENDING, 0);
                        getContentResolver().update(uri, values, null, null);

                        Toast.makeText(this, "✅ QR saved (Android 10+)", Toast.LENGTH_LONG).show();
                        Log.d("QR_SAVE", "Saved successfully with MediaStore");
                    } else {
                        Log.e("QR_SAVE", "OutputStream is null");
                        Toast.makeText(this, "Failed to open output stream", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.e("QR_SAVE", "Insert failed → uri null");
                    Toast.makeText(this, "Failed to create MediaStore entry", Toast.LENGTH_SHORT).show();
                }

            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_PICTURES), "QRGenerator");
                if (!dir.exists()) dir.mkdirs();

                File file = new File(dir, filename);
                Log.d("QR_SAVE", "Saving at path: " + file.getAbsolutePath());

                FileOutputStream fos = new FileOutputStream(file);
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
                fos.flush();
                fos.close();

                MediaScannerConnection.scanFile(this,
                        new String[]{file.getAbsolutePath()},
                        null,
                        (path, uri) -> Log.d("QR_SAVE", "MediaScanner added: " + uri));

                Toast.makeText(this, "✅ QR saved (Android 9-)", Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {
            e.printStackTrace();
            Log.e("QR_SAVE", "Error: " + e.getMessage());
            Toast.makeText(this, "❌ Error saving QR!", Toast.LENGTH_SHORT).show();
        }
    }
}