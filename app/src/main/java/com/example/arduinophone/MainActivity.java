
package com.example.arduinophone;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    EditText editor;
    TextView status;
    Spinner board;
    boolean russian = true;
    static final int OPEN = 1, SAVE = 2;
    String currentName = "sketch.ino";

    int dp(float v) {
        return (int)(v * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        buildUi();
    }

    TextView text(String s, int size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        return t;
    }

    Button btn(String s) {
        Button b = new Button(this);
        b.setText(s);
        return b;
    }

    void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(dp(10), dp(8), dp(10), dp(8));
        root.setBackgroundColor(0xfff4f5f7);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = text("Arduino Phone IDE", 20);
        title.setTypeface(null, Typeface.BOLD);
        top.addView(title, new LinearLayout.LayoutParams(0, -2, 1));

        Button lang = btn(russian ? "EN" : "RU");
        lang.setOnClickListener(v -> {
            russian = !russian;
            buildUi();
        });
        top.addView(lang);
        root.addView(top);

        TextView hint = text(russian ? "Редактор Arduino-кода" : "Arduino code editor", 13);
        hint.setPadding(0, dp(5), 0, dp(5));
        root.addView(hint);

        editor = new EditText(this);
        editor.setGravity(Gravity.TOP | Gravity.START);
        editor.setTextSize(14);
        editor.setTypeface(Typeface.MONOSPACE);
        editor.setHorizontallyScrolling(true);
        editor.setMinLines(15);
        editor.setText("void setup() {\n  pinMode(LED_BUILTIN, OUTPUT);\n}\n\nvoid loop() {\n  digitalWrite(LED_BUILTIN, HIGH);\n  delay(500);\n  digitalWrite(LED_BUILTIN, LOW);\n  delay(500);\n}\n");

        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-1, 0, 1);
        ep.setMargins(0, dp(6), 0, dp(6));
        root.addView(editor, ep);

        LinearLayout row = new LinearLayout(this);
        Button open = btn(russian ? "Открыть" : "Open");
        Button save = btn(russian ? "Сохранить" : "Save");
        row.addView(open, new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(save, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(row);

        open.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("*/*");
            i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(i, OPEN);
        });

        save.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_TITLE, currentName);
            startActivityForResult(i, SAVE);
        });

        TextView boardLabel = text(russian ? "Плата для будущей прошивки" : "Board for flashing support", 14);
        boardLabel.setPadding(0, dp(8), 0, 0);
        root.addView(boardLabel);

        board = new Spinner(this);
        String[] boards = {"ESP32 DevKit V1", "Arduino Uno", "Arduino Nano", "ESP8266"};
        ArrayAdapter<String> a = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, boards);
        board.setAdapter(a);
        root.addView(board);

        Button flash = btn(russian ? "Прошивка через USB OTG — пока не подключена" : "USB OTG flashing — not implemented yet");
        flash.setOnClickListener(v -> new AlertDialogBuilder().show());
        root.addView(flash);

        status = text(russian ? "Готово. Редактор работает; прошивка ещё не реализована." : "Ready. Editor works; flashing is not implemented yet.", 12);
        status.setPadding(0, dp(6), 0, 0);
        root.addView(status);

        setContentView(root);
    }

    class AlertDialogBuilder {
        void show() {
            new android.app.AlertDialog.Builder(MainActivity.this)
                .setTitle(russian ? "Прошивка ещё не готова" : "Flashing is not ready yet")
                .setMessage(russian ? "Эта версия умеет редактировать и сохранять код. Для настоящей прошивки нужно добавить USB-драйверы и инструменты для выбранной платы." : "This version can edit and save code. Real flashing requires USB drivers and board-specific tools.")
                .setPositiveButton("OK", null)
                .show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null) return;

        Uri uri = data.getData();

        try {
            if (requestCode == OPEN) {
                InputStream in = getContentResolver().openInputStream(uri);
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                in.close();
                editor.setText(new String(out.toByteArray(), StandardCharsets.UTF_8));
                currentName = uri.getLastPathSegment();
                status.setText(russian ? "Файл открыт" : "File opened");
            } else if (requestCode == SAVE) {
                OutputStream out = getContentResolver().openOutputStream(uri);
                out.write(editor.getText().toString().getBytes(StandardCharsets.UTF_8));
                out.close();
                status.setText(russian ? "Файл сохранён" : "File saved");
            }
        } catch (Exception e) {
            status.setText((russian ? "Ошибка: " : "Error: ") + e.getMessage());
        }
    }
}
