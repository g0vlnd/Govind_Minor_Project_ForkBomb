package com.example.saferesourcedemo;

import androidx.appcompat.app.AppCompatActivity;

import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class MainActivity extends AppCompatActivity {

    private TextView tvStatus;
    private Button btnStartLoad, btnStopLoad;

    // For background CPU work
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private Future<?> loadFuture;
    private volatile boolean loadRunning = false;

    // Audio
    private AudioManager audioManager;
    private ToneGenerator toneGenerator;

    // Beep config (linked to demo)
    private static final int TOTAL_BEEPS = 5;
    private static final long BEEP_INTERVAL_MS = 1000L; // 1 beep per second

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStatus = findViewById(R.id.tvStatus);
        btnStartLoad = findViewById(R.id.btnStartLoad);
        btnStopLoad = findViewById(R.id.btnStopLoad);

        audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        // Volume: 80% (0–100)
        toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 80);

        // Start high-intensity CPU load + automatic beeps
        btnStartLoad.setOnClickListener(v -> startHighIntensityDemo());

        // Stop everything early
        btnStopLoad.setOnClickListener(v -> stopCpuLoadDemo());
    }

    // ---------------- High-intensity CPU + beep demo (SAFE & LIMITED) ----------------

    private void startHighIntensityDemo() {
        if (loadRunning) {
            tvStatus.setText("Load is already running.");
            return;
        }

        final long durationMs = 5000L; // 5 seconds ONLY (safety limit)
        tvStatus.setText("Starting high-intensity CPU load with beeps...");

        loadRunning = true;

        // 1) Start CPU load in background
        loadFuture = executorService.submit(() -> {
            long endTime = System.currentTimeMillis() + durationMs;
            long dummy = 0L;
            long startTime = System.currentTimeMillis();

            while (System.currentTimeMillis() < endTime && loadRunning) {
                // HIGH INTENSITY: more iterations inside loop
                for (int i = 1; i <= 500_000; i++) {
                    dummy += (long) i * i;
                }
                // Give other threads a chance so system doesn't completely freeze
                Thread.yield();
            }

            final long elapsed = System.currentTimeMillis() - startTime;
            final long dummyFinal = dummy;

            runOnUiThread(() -> {
                if (loadRunning) {
                    tvStatus.setText("High-intensity load finished (~" + elapsed + " ms). Dummy=" + dummyFinal);
                } else {
                    tvStatus.setText("Load stopped early. Dummy=" + dummyFinal);
                }
            });

            loadRunning = false;
        });

        // 2) Start beep sequence in parallel (on main thread, bounded)
        startBeepSequence(durationMs);
    }

    private void startBeepSequence(long totalDurationMs) {
        Handler handler = new Handler(Looper.getMainLooper());

        long endTime = System.currentTimeMillis() + totalDurationMs;

        for (int i = 0; i < TOTAL_BEEPS; i++) {
            final int beepIndex = i + 1;
            long delay = i * BEEP_INTERVAL_MS;

            // Don't schedule beeps beyond our total duration
            if (System.currentTimeMillis() + delay > endTime) break;

            handler.postDelayed(() -> {
                if (!loadRunning) return; // if load stopped, don't beep more
                playSingleBeep();
                tvStatus.setText("High-intensity load running... Beep " + beepIndex + " / " + TOTAL_BEEPS);
            }, delay);
        }
    }

    private void playSingleBeep() {
        int result = audioManager.requestAudioFocus(
                null,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
        );

        if (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            // Short beep = 150 ms
            toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 150);
            audioManager.abandonAudioFocus(null);
        }
    }

    private void stopCpuLoadDemo() {
        if (loadRunning && loadFuture != null && !loadFuture.isDone()) {
            loadRunning = false;
            loadFuture.cancel(true);
            tvStatus.setText("Load cancelled by user.");
        } else {
            tvStatus.setText("No load is running.");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Clean up CPU stuff
        if (loadFuture != null && !loadFuture.isDone()) {
            loadFuture.cancel(true);
        }
        executorService.shutdownNow();

        // Clean up audio
        if (toneGenerator != null) {
            toneGenerator.release();
        }
    }
}
