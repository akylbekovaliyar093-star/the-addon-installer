package com.akylbek.addoninstaller;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.database.Cursor;
import android.provider.OpenableColumns;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int PICK_ADDON = 1001;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(32, 40, 32, 40);
        root.setBackgroundColor(0xFF101B16);

        TextView title = new TextView(this);
        title.setText("Addon Installer");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView subtitle = new TextView(this);
        subtitle.setText("Установка аддонов для Minecraft Bedrock");
        subtitle.setTextColor(0xFFB8C9BE);
        subtitle.setTextSize(16);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = 14;
        root.addView(subtitle, subtitleParams);

        Button install = new Button(this);
        install.setText("УСТАНОВИТЬ АДДОН");
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonParams.topMargin = 36;
        root.addView(install, buttonParams);
        install.setOnClickListener(v -> openFilePicker());

        status = new TextView(this);
        status.setText("Поддерживаются файлы .mpack, .mcadon, .mcpack и .mcaddon");
        status.setTextColor(0xFFE0E8E2);
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusParams.topMargin = 24;
        root.addView(status, statusParams);

        setContentView(root);
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(intent, PICK_ADDON);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Не удалось открыть файловый менеджер", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_ADDON || resultCode != RESULT_OK || data == null) return;

        Uri uri = data.getData();
        if (uri == null) return;

        String name = getFileName(uri);
        String lower = name.trim().toLowerCase(java.util.Locale.ROOT);
        if (!lower.endsWith(".mpack") && !lower.endsWith(".mcadon")
                && !lower.endsWith(".mcpack") && !lower.endsWith(".mcaddon")) {
            status.setText("Неизвестное расширение: " + name + ". Нужен .mpack, .mcadon, .mcpack или .mcaddon");
            Toast.makeText(this, "Не удалось распознать файл: " + name, Toast.LENGTH_LONG).show();
            return;
        }

        Intent importIntent = new Intent(Intent.ACTION_VIEW);
        importIntent.setDataAndType(uri, "application/octet-stream");
        importIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            importIntent.setPackage("com.mojang.minecraftpe");
            startActivity(importIntent);
            status.setText("Файл передан Minecraft: " + name);
        } catch (ActivityNotFoundException e) {
            importIntent.setPackage(null);
            try {
                startActivity(Intent.createChooser(importIntent, "Открыть аддон с помощью"));
                status.setText("Выбери Minecraft в списке приложений.");
            } catch (ActivityNotFoundException ignored) {
                status.setText("Minecraft не найден. Установи Minecraft Bedrock.");
                Toast.makeText(this, "Minecraft не найден", Toast.LENGTH_LONG).show();
            }
        }
    }

    private String getFileName(Uri uri) {
        // SAF URI часто не содержит имя файла в getLastPathSegment(),
        // поэтому сначала запрашиваем реальное имя у файлового провайдера.
        try (Cursor cursor = getContentResolver().query(
                uri, new String[]{OpenableColumns.DISPLAY_NAME},
                null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (column >= 0) {
                    String displayName = cursor.getString(column);
                    if (displayName != null && !displayName.trim().isEmpty()) {
                        return displayName.trim();
                    }
                }
            }
        } catch (Exception ignored) {
            // Используем URI как запасной вариант.
        }

        String path = uri.getLastPathSegment();
        if (path == null) return "addon";
        int slash = path.lastIndexOf('/');
        return slash >= 0 ? path.substring(slash + 1) : path;
    }ge com.akylbek.addoninstaller;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.database.Cursor;
import android.provider.OpenableColumns;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int PICK_ADDON = 1001;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(32, 40, 32, 40);
        root.setBackgroundColor(0xFF101B16);

        TextView title = new TextView(this);
        title.setText("Addon Installer");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView subtitle = new TextView(this);
        subtitle.setText("Установка аддонов для Minecraft Bedrock");
        subtitle.setTextColor(0xFFB8C9BE);
        subtitle.setTextSize(16);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = 14;
        root.addView(subtitle, subtitleParams);

        Button install = new Button(this);
        install.setText("УСТАНОВИТЬ АДДОН");
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonParams.topMargin = 36;
        root.addView(install, buttonParams);
        install.setOnClickListener(v -> openFilePicker());

        status = new TextView(this);
        status.setText("Поддерживаются файлы .mpack, .mcadon, .mcpack и .mcaddon");
        status.setTextColor(0xFFE0E8E2);
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusParams.topMargin = 24;
        root.addView(status, statusParams);

        setContentView(root);
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(intent, PICK_ADDON);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Не удалось открыть файловый менеджер", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_ADDON || resultCode != RESULT_OK || data == null) return;

        Uri uri = data.getData();
        if (uri == null) return;

        String name = getFileName(uri);
        String lower = name.trim().toLowerCase(java.util.Locale.ROOT);
        if (!lower.endsWith(".mpack") && !lower.endsWith(".mcadon")
                && !lower.endsWith(".mcpack") && !lower.endsWith(".mcaddon")) {
            status.setText("Неизвестное расширение: " + name + ". Нужен .mpack, .mcadon, .mcpack или .mcaddon");
            Toast.makeText(this, "Не удалось распознать файл: " + name, Toast.LENGTH_LONG).show();
            return;
        }

        Intent importIntent = new Intent(Intent.ACTION_VIEW);
        importIntent.setDataAndType(uri, "application/octet-stream");
        importIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            importIntent.setPackage("com.mojang.minecraftpe");
            startActivity(importIntent);
            status.setText("Файл передан Minecraft: " + name);
        } catch (ActivityNotFoundException e) {
            importIntent.setPackage(null);
            try {
                startActivity(Intent.createChooser(importIntent, "Открыть аддон с помощью"));
                status.setText("Выбери Minecraft в списке приложений.");
            } catch (ActivityNotFoundException ignored) {
                status.setText("Minecraft не найден. Установи Minecraft Bedrock.");
                Toast.makeText(this, "Minecraft не найден", Toast.LENGTH_LONG).show();
            }
        }
    }

    private String getFileName(Uri uri) {
        String path = uri.getLastPathSegment();
        if (path == null) return "addon";
        int slash = path.lastIndexOf('/');
        return slash >= 0 ? path.substring(slash + 1) : path;
    }
}
