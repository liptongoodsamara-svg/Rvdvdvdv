package com.example.adcoinassistant;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;

public class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int views = 0;
    private double balance = 0.0;
    private int seconds = 15;
    private boolean running = false;
    private TextView balanceView, viewsView, timerView, statusView;
    private Runnable ticker;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(36, 36, 36, 36);
        root.setGravity(Gravity.TOP);
        root.setBackgroundColor(0xFFF4F5F8);

        TextView title = new TextView(this);
        title.setText("AdCoin Assistant");
        title.setTextSize(26);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(0xFF171923);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Учёт просмотров и таймер. Рекламой управляйте вручную.");
        subtitle.setTextSize(14);
        subtitle.setTextColor(0xFF555B6E);
        subtitle.setPadding(0, 8, 0, 24);
        root.addView(subtitle);

        balanceView = addStat(root, "Баланс", "0,00 ₽");
        viewsView = addStat(root, "Засчитанные просмотры", "0");
        timerView = addStat(root, "Таймер", "15 сек.");
        statusView = addStat(root, "Статус", "Остановлен");

        Button start = button("Запустить таймер 15 секунд");
        root.addView(start);
        start.setOnClickListener(v -> startTimer());

        Button counted = button("Засчитать просмотр вручную (+0,03 ₽)");
        root.addView(counted);
        counted.setOnClickListener(v -> {
            views++;
            balance += 0.03;
            updateStats();
            Toast.makeText(this, "Просмотр добавлен в учёт", Toast.LENGTH_SHORT).show();
        });

        Button stop = button("Остановить таймер");
        root.addView(stop);
        stop.setOnClickListener(v -> stopTimer());

        Button reset = button("Сбросить статистику");
        root.addView(reset);
        reset.setOnClickListener(v -> {
            stopTimer();
            views = 0;
            balance = 0.0;
            seconds = 15;
            updateStats();
        });

        TextView note = new TextView(this);
        note.setText("Важно: приложение не нажимает рекламные кнопки, не закрывает объявления и не подтверждает просмотры автоматически. Вносите только те просмотры, которые AdCoin действительно засчитал.");
        note.setTextSize(13);
        note.setTextColor(0xFF6B5260);
        note.setPadding(0, 24, 0, 0);
        root.addView(note);

        setContentView(root);
        updateStats();
    }

    private TextView addStat(LinearLayout root, String label, String value) {
        TextView tv = new TextView(this);
        tv.setText(label + ": " + value);
        tv.setTextSize(18);
        tv.setTextColor(0xFF202433);
        tv.setPadding(0, 10, 0, 10);
        root.addView(tv);
        return tv;
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 7, 0, 7);
        b.setLayoutParams(lp);
        return b;
    }

    private void startTimer() {
        stopTimer();
        seconds = 15;
        running = true;
        statusView.setText("Статус: Таймер запущен");
        ticker = new Runnable() {
            @Override public void run() {
                if (!running) return;
                timerView.setText("Таймер: " + seconds + " сек.");
                if (seconds <= 0) {
                    running = false;
                    statusView.setText("Статус: Время вышло — проверьте рекламу вручную");
                    Toast.makeText(MainActivity.this, "Проверьте рекламу вручную", Toast.LENGTH_LONG).show();
                    return;
                }
                seconds--;
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(ticker);
    }

    private void stopTimer() {
        running = false;
        if (ticker != null) handler.removeCallbacks(ticker);
        if (statusView != null) statusView.setText("Статус: Остановлен");
    }

    private void updateStats() {
        if (balanceView != null) balanceView.setText(String.format(Locale.getDefault(), "Баланс: %.2f ₽", balance));
        if (viewsView != null) viewsView.setText("Засчитанные просмотры: " + views);
        if (timerView != null) timerView.setText("Таймер: " + seconds + " сек.");
        if (statusView != null && !running) statusView.setText("Статус: Остановлен");
    }

    @Override protected void onDestroy() {
        stopTimer();
        super.onDestroy();
    }
}
