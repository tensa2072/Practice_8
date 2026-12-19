package com.example.practice_8;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import com.example.practice_8.databinding.ActivityMainBinding;

import java.io.OutputStream;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private final ActivityResultLauncher<String> exportLauncher = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("text/plain"), uri -> {
                if (uri != null) writeCoursesToFile(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnShare.setOnClickListener(v -> {
            String course = binding.course1.getText() + " — " + binding.info1.getText() + " — " + binding.price1.getText();
            String text = getString(R.string.share_text, course);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, text);
            startActivity(Intent.createChooser(intent, getString(R.string.btn_share)));
        });

        binding.btnExport.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(R.string.dialog_export_title)
                        .setMessage(R.string.dialog_export_message)
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(android.R.string.ok, (dialog, which) ->
                                exportLauncher.launch(getString(R.string.file_name)))
                        .show());
    }

    private void writeCoursesToFile(Uri uri) {
        boolean isDark = (getResources().getConfiguration().uiMode &
                android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        String themeName = isDark ? getString(R.string.dark) : getString(R.string.theme_name);

        StringBuilder sb = new StringBuilder();
        sb.append(getString(R.string.theme_label, themeName)).append("\n");
        sb.append(getString(R.string.category_label, getString(R.string.category_development))).append("\n");
        sb.append(binding.course1.getText()).append(" — ")
                .append(binding.info1.getText()).append(" — ")
                .append(binding.price1.getText()).append("\n");
        sb.append(getString(R.string.category_label, getString(R.string.category_design))).append("\n");
        sb.append(binding.course2.getText()).append(" — ")
                .append(binding.info2.getText()).append(" — ")
                .append(binding.price2.getText()).append("\n");
        sb.append(getString(R.string.category_label, getString(R.string.category_analytics))).append("\n");
        sb.append(binding.course3.getText()).append(" — ")
                .append(binding.info3.getText()).append(" — ")
                .append(binding.price3.getText()).append("\n");

        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out != null) out.write(sb.toString().getBytes());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
