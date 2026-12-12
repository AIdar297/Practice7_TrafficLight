package com.example.practice7_trafficlight;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private ConstraintLayout myConstraintLayout;
    private TextView myTextView;
    private TextView timerTextView;

    private Button redButton;
    private Button yellowButton;
    private Button greenButton;
    private Button autoButton;

    private CountDownTimer countDownTimer;
    private boolean isAutoRunning = false;
    private int currentLightStep = 0; // 0 - Красный, 1 - Жёлтый, 2 - Зелёный

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        myConstraintLayout = findViewById(R.id.root_layout);
        myTextView = findViewById(R.id.textView);
        timerTextView = findViewById(R.id.textViewTimer);

        redButton = findViewById(R.id.button_red);
        yellowButton = findViewById(R.id.button_yellow);
        greenButton = findViewById(R.id.button_green);
        autoButton = findViewById(R.id.button_auto);

        redButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                myTextView.setText(R.string.red);
                myConstraintLayout.setBackgroundColor(ContextCompat
                        .getColor(MainActivity.this, R.color.redColor));
            }
        });

        yellowButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                myTextView.setText(R.string.yellow);
                myConstraintLayout.setBackgroundColor(ContextCompat
                        .getColor(MainActivity.this, R.color.yellowColor));
            }
        });

        greenButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                myTextView.setText(R.string.green);
                myConstraintLayout.setBackgroundColor(ContextCompat
                        .getColor(MainActivity.this, R.color.greenColor));
            }
        });

        autoButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!isAutoRunning) {
                    startAutoMode();
                } else {
                    stopAutoMode();
                }
            }
        });
    }

    private void startAutoMode() {
        isAutoRunning = true;
        setManualButtonsEnabled(false);

        myConstraintLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.grayColor));

        currentLightStep = 0;
        updateAutoLight();
        startTimer();
    }

    private void stopAutoMode() {
        isAutoRunning = false;
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        setManualButtonsEnabled(true);
        resetButtonsColor();
        timerTextView.setText(R.string.timer_default);

        // Возвращаем исходный красный фон и текст
        myTextView.setText(R.string.red);
        myConstraintLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.redColor));
    }

    private void startTimer() {
        long duration = getResources().getInteger(R.integer.timer_duration);
        long interval = getResources().getInteger(R.integer.timer_interval);

        countDownTimer = new CountDownTimer(duration, interval) {
            @Override
            public void onTick(long millisUntilFinished) {
                long secondsLeft = millisUntilFinished / interval;
                timerTextView.setText(String.valueOf(secondsLeft));
            }

            @Override
            public void onFinish() {
                // Переключаем на следующий сигнал: 0 -> 1 -> 2 -> 0
                currentLightStep = (currentLightStep + 1) % 3;
                updateAutoLight();
                startTimer();
            }
        }.start();
    }

    private void updateAutoLight() {
        resetButtonsColor();

        if (currentLightStep == 0) {
            redButton.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.redColor)));
            myTextView.setText(R.string.red);
        } else if (currentLightStep == 1) {
            yellowButton.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.yellowColor)));
            myTextView.setText(R.string.yellow);
        } else if (currentLightStep == 2) {
            greenButton.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.greenColor)));
            myTextView.setText(R.string.green);
        }
    }

    private void resetButtonsColor() {
        ColorStateList defaultTint = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.defaultButtonColor));
        redButton.setBackgroundTintList(defaultTint);
        yellowButton.setBackgroundTintList(defaultTint);
        greenButton.setBackgroundTintList(defaultTint);
    }

    private void setManualButtonsEnabled(boolean enabled) {
        redButton.setEnabled(enabled);
        yellowButton.setEnabled(enabled);
        greenButton.setEnabled(enabled);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
