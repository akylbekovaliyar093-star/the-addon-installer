package com.akylbek.addoninstaller;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    private static final int PICK_ADDON = 1001;
    private TextView status;
    private Uri selectedAddonUri;
    private String selectedAddonName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showHome();
    }

    private LinearLayout createRoot() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 28, 24, 16);
        root.setBackgroundColor(0xFF101B16);
        return root;
    }

    private TextView makeText(String value, int size, boolean bold) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(0xFFFFFFFF);
        text.setTextSize(size);
        if (bold) text.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return text;
    }

    private void showHome() {
        LinearLayout root = createRoot();
        TextView title = makeText("Addon Installer", 28, true);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView subtitle = makeText("Установка аддонов для Minecraft Bedrock", 15, false);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = 12;
        root.addView(subtitle, subtitleParams);

        Button install = new Button(this);
        install.setText("ВЫБРАТЬ АДДОН");
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonParams.topMargin = 28;
        root.addView(install, buttonParams);
        install.setOnClickListener(v -> openFilePicker());

        status = makeText("Поддерживаются .mpack, .mcadon, .mcpack и .mcaddon", 14, false);
        status.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusParams.topMargin = 18;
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
            status.setText("Неизвестное расширение: " + name);
            Toast.makeText(this, "Неизвестный формат: " + name, Toast.LENGTH_LONG).show();
            return;
        }

        selectedAddonUri = uri;
        selectedAddonName = name;
        showInstalledApps();
    }

    private void showInstalledApps() {
        LinearLayout root = createRoot();
        TextView title = makeText("Выбери приложение", 23, true);
        root.addView(title);

        TextView subtitle = makeText("Файл: " + selectedAddonName
                + "\nПоказаны установленные приложения, включая системные.", 13, false);
        subtitle.setTextColor(0xFFB8C9BE);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = 8;
        root.addView(subtitle, subtitleParams);

        Button back = new Button(this);
        back.setText("НАЗАД");
        root.addView(back);
        back.setOnClickListener(v -> showHome());

        ListView listView = new ListView(this);
        listView.setDividerHeight(1);
        List<ApplicationInfo> apps = new ArrayList<>();
        PackageManager pm = getPackageManager();
        try {
            apps.addAll(pm.getInstalledApplications(PackageManager.GET_META_DATA));
        } catch (Exception e) {
            Toast.makeText(this, "Не удалось получить список приложений", Toast.LENGTH_LONG).show();
        }
        Collections.sort(apps, new Comparator<ApplicationInfo>() {
            @Override
            public int compare(ApplicationInfo a, ApplicationInfo b) {
                return pm.getApplicationLabel(a).toString()
                        .compareToIgnoreCase(pm.getApplicationLabel(b).toString());
            }
        });
        listView.setAdapter(new AppAdapter(apps));
        listView.setOnItemClickListener((parent, view, position, id) ->
                openWithApp(apps.get(position)));
        root.addView(listView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView count = makeText("Найдено приложений: " + apps.size(), 12, false);
        count.setTextColor(0xFFB8C9BE);
        root.addView(count);
        setContentView(root);
    }

    private void openWithApp(ApplicationInfo app) {
        PackageManager pm = getPackageManager();
        String packageName = app.packageName;

        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("*/*");
        send.putExtra(Intent.EXTRA_STREAM, selectedAddonUri);
        send.setPackage(packageName);
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        send.setClipData(android.content.ClipData.newUri(
                getContentResolver(), selectedAddonName, selectedAddonUri));

        try {
            if (send.resolveActivity(pm) != null) {
                startActivity(send);
                Toast.makeText(this, "Файл передан приложению", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (Exception ignored) {
            // Если приложение не принимает файлы, попробуем просто его открыть.
        }

        try {
            Intent launch = pm.getLaunchIntentForPackage(packageName);
            if (launch != null) {
                startActivity(launch);
                Toast.makeText(this,
                        "Это приложение не принимает файл напрямую. Оно просто открыто.",
                        Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this,
                        "У приложения нет доступного экрана запуска и оно не принимает файлы.",
                        Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Android не разрешил открыть это приложение.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private class AppAdapter extends BaseAdapter {
        private final List<ApplicationInfo> apps;
        private final PackageManager pm;

        AppAdapter(List<ApplicationInfo> apps) {
            this.apps = apps;
            this.pm = getPackageManager();
        }

        @Override public int getCount() { return apps.size(); }
        @Override public Object getItem(int position) { return apps.get(position); }
        @Override public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            LinearLayout row;
            ImageView icon;
            TextView label;
            TextView packageText;
            if (convertView instanceof LinearLayout) {
                row = (LinearLayout) convertView;
                icon = (ImageView) row.getChildAt(0);
                LinearLayout texts = (LinearLayout) row.getChildAt(1);
                label = (TextView) texts.getChildAt(0);
                packageText = (TextView) texts.getChildAt(1);
            } else {
                row = new LinearLayout(MainActivity.this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(8, 10, 8, 10);
                icon = new ImageView(MainActivity.this);
                row.addView(icon, new LinearLayout.LayoutParams(48, 48));
                LinearLayout texts = new LinearLayout(MainActivity.this);
                texts.setOrientation(LinearLayout.VERTICAL);
                texts.setPadding(12, 0, 0, 0);
                label = makeText("", 16, true);
                packageText = makeText("", 11, false);
                packageText.setTextColor(0xFFB8C9BE);
                texts.addView(label);
                texts.addView(packageText);
                row.addView(texts, new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            }

            ApplicationInfo app = apps.get(position);
            try {
                Drawable drawable = pm.getApplicationIcon(app);
                icon.setImageDrawable(drawable);
            } catch (Exception e) {
                icon.setImageResource(android.R.drawable.sym_def_app_icon);
            }
            label.setText(pm.getApplicationLabel(app));
            packageText.setText(app.packageName);
            return row;
        }
    }

    private String getFileName(Uri uri) {
        try (Cursor cursor = getContentResolver().query(
                uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (column >= 0) {
                    String displayName = cursor.getString(column);
                    if (displayName != null && !displayName.trim().isEmpty()) return displayName.trim();
                }
            }
        } catch (Exception ignored) { }
        String path = uri.getLastPathSegment();
        if (path == null) return "addon";
        int slash = path.lastIndexOf('/');
        return slash >= 0 ? path.substring(slash + 1) : path;
    }
}
