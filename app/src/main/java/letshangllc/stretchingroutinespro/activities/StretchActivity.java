package letshangllc.stretchingroutinespro.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.media.AudioAttributes;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import letshangllc.stretchingroutinespro.JavaObjects.Stretch;
import letshangllc.stretchingroutinespro.R;
import letshangllc.stretchingroutinespro.content.ContentImages;
import letshangllc.stretchingroutinespro.content.ContentRepository;
import letshangllc.stretchingroutinespro.content.RoutineContent;
import letshangllc.stretchingroutinespro.content.StretchContent;
import letshangllc.stretchingroutinespro.data.CustomRoutineStore;
import letshangllc.stretchingroutinespro.helpers.EdgeToEdgeHelper;
import letshangllc.stretchingroutinespro.review.PlayReviewPrompt;
import letshangllc.stretchingroutinespro.settings.AppSettings;

public class StretchActivity extends AppCompatActivity {
    private TextView tvStretchName;
    private TextView tvInstructions;
    private TextView tvTimer;
    private TextView tvProgress;
    private ImageView imgStretch;
    private MaterialButton btnPause;

    private final List<Stretch> stretches = new ArrayList<>();
    private int stretchIndex = 0;
    private boolean isRestTime = true;
    private boolean isPaused = false;
    private int secondsLeft = 0;
    private CountDownTimer countDownTimer;
    private Ringtone ringtone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stretch);
        EdgeToEdgeHelper.apply(this, findViewById(R.id.stretchRoot));
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        Intent intent = getIntent();
        int routineId = intent.getIntExtra(getString(R.string.routine_index_intent), 0);
        boolean custom = intent.getBooleanExtra(getString(R.string.routine_is_custom_extra), false);
        String routineName = intent.getStringExtra(getString(R.string.routine_name_extra));

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(routineName == null ? getString(R.string.app_name) : routineName);
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        tvStretchName = findViewById(R.id.tv_stretchName);
        tvInstructions = findViewById(R.id.tv_instructions);
        tvTimer = findViewById(R.id.tv_timer);
        tvProgress = findViewById(R.id.tvProgress);
        imgStretch = findViewById(R.id.img_stretchPhoto);
        btnPause = findViewById(R.id.btnPause);
        MaterialButton btnNext = findViewById(R.id.btnNext);

        loadStretches(routineId, custom);
        if (stretches.isEmpty()) {
            Toast.makeText(this, R.string.no_stretches, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        btnPause.setOnClickListener(v -> togglePause());
        btnNext.setOnClickListener(v -> {
            cancelTimer();
            stretchIndex++;
            startCurrentStretch();
        });

        startCurrentStretch();
    }

    private void loadStretches(int routineId, boolean custom) {
        stretches.clear();
        if (custom || routineId < 99990) {
            stretches.addAll(new CustomRoutineStore(this).loadStretchesForRoutine(routineId));
            return;
        }
        ContentRepository repo = new ContentRepository(this);
        repo.ensureSeeded();
        RoutineContent routine = repo.findRoutineById(routineId);
        if (routine == null) {
            return;
        }
        for (StretchContent content : repo.stretchesForRoutine(routine)) {
            Stretch stretch = new Stretch(
                    content.name,
                    content.instructions,
                    content.durationSeconds
            );
            stretch.setImageUrl(content.imageUrl);
            stretches.add(stretch);
        }
    }

    private void startCurrentStretch() {
        if (stretchIndex >= stretches.size()) {
            finishRoutine();
            return;
        }
        Stretch stretch = stretches.get(stretchIndex);
        isRestTime = true;
        isPaused = false;
        btnPause.setText(R.string.pause);
        secondsLeft = AppSettings.getRestSeconds(this);

        tvStretchName.setText(stretch.getName());
        tvInstructions.setText(getString(R.string.get_ready, stretch.getInstructions()));
        tvProgress.setText(getString(R.string.stretch_progress, stretchIndex + 1, stretches.size()));
        tvTimer.setText(String.format(Locale.getDefault(), "%d", secondsLeft));
        bindImage(stretch);
        runTimer();
    }

    private void bindImage(Stretch stretch) {
        if (stretch.getBitmap() != null) {
            imgStretch.setImageBitmap(stretch.getBitmap());
            return;
        }
        if (stretch.getDrawableIndex() != 0) {
            imgStretch.setImageResource(stretch.getDrawableIndex());
            return;
        }
        if (stretch.getImageUrl() != null && !stretch.getImageUrl().isEmpty()) {
            ContentImages.load(this, imgStretch, stretch.getImageUrl(), R.drawable.standing_yoga_stretch);
            return;
        }
        imgStretch.setImageResource(R.drawable.standing_yoga_stretch);
    }

    private void runTimer() {
        cancelTimer();
        countDownTimer = new CountDownTimer(secondsLeft * 1000L, 250L) {
            @Override
            public void onTick(long millisUntilFinished) {
                secondsLeft = Math.max(1, Math.round(millisUntilFinished / 1000f));
                tvTimer.setText(String.format(Locale.getDefault(), "%d", secondsLeft));
            }

            @Override
            public void onFinish() {
                secondsLeft = 0;
                tvTimer.setText("0");
                onSecondElapsed();
            }
        };
        countDownTimer.start();
    }

    private void onSecondElapsed() {
        if (isRestTime) {
            Stretch stretch = stretches.get(stretchIndex);
            isRestTime = false;
            secondsLeft = Math.max(1, stretch.getDuration());
            tvInstructions.setText(stretch.getInstructions());
            tvTimer.setText(String.format(Locale.getDefault(), "%d", secondsLeft));
            runTimer();
            return;
        }
        playAlarm();
        stretchIndex++;
        startCurrentStretch();
    }

    private void togglePause() {
        if (!isPaused) {
            cancelTimer();
            isPaused = true;
            btnPause.setText(R.string.play);
        } else {
            isPaused = false;
            btnPause.setText(R.string.pause);
            runTimer();
        }
    }

    private void finishRoutine() {
        cancelTimer();
        PlayReviewPrompt.recordSuccessfulActionAndMaybeRequest(this, this::finish);
    }

    private void cancelTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }

    private void playAlarm() {
        try {
            Uri notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            if (ringtone != null && ringtone.isPlaying()) {
                ringtone.stop();
            }
            ringtone = RingtoneManager.getRingtone(getApplicationContext(), notification);
            if (ringtone == null) {
                return;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ringtone.setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build());
            }
            ringtone.play();
        } catch (Exception ignored) {
        }
    }

    @Override
    protected void onDestroy() {
        cancelTimer();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (ringtone != null && ringtone.isPlaying()) {
            ringtone.stop();
        }
        super.onDestroy();
    }
}
