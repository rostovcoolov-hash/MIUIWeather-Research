package com.miui.weather2;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Scanner;

public final class DiagnosticsActivity extends Activity implements View.OnClickListener {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(40, 48, 40, 32);
        root.setBackgroundColor(Color.rgb(9, 25, 43));

        TextView title = new TextView(this);
        title.setText("Диагностика MIUI Weather");
        title.setTextColor(Color.WHITE);
        title.setTextSize(23);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView info = new TextView(this);
        info.setText("После воспроизведения проблемы нажмите кнопку ниже. Будет собран короткий журнал ошибок приложения и базы данных. Личные данные и содержимое запросов не добавляются.");
        info.setTextColor(Color.LTGRAY);
        info.setTextSize(16);
        info.setPadding(0, 28, 0, 28);
        root.addView(info, new LinearLayout.LayoutParams(-1, -2));

        Button export = new Button(this);
        export.setText("Экспортировать журнал");
        export.setOnClickListener(this);
        root.addView(export, new LinearLayout.LayoutParams(-1, -2));

        setContentView(root);
    }

    @Override public void onClick(View view) {
        String log;
        try {
            Process process = Runtime.getRuntime().exec(
                "logcat -d -v time -t 600 WeatherDiag:I SQLiteLog:E AndroidRuntime:E '*:S'");
            Scanner scanner = new Scanner(process.getInputStream()).useDelimiter("\\A");
            log = scanner.hasNext() ? scanner.next() : "За выбранный период ошибок не найдено.";
            scanner.close();
            process.destroy();
        } catch (Exception e) {
            log = "Не удалось прочитать системный журнал: " + e.toString();
        }
        if (log.length() > 45000) log = log.substring(log.length() - 45000);
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, "MIUI Weather — диагностический журнал");
        send.putExtra(Intent.EXTRA_TEXT, "MIUI Weather diagnostics\nPackage: " +
            getPackageName() + "\n\n" + log);
        startActivity(Intent.createChooser(send, "Отправить журнал диагностики"));
    }
}