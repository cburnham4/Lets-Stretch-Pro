package letshangllc.stretchingroutinespro.activities;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.slider.Slider;

import letshangllc.stretchingroutinespro.R;
import letshangllc.stretchingroutinespro.helpers.EdgeToEdgeHelper;
import letshangllc.stretchingroutinespro.settings.AppSettings;

public class SettingsActivity extends AppCompatActivity {
    private TextView restValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        EdgeToEdgeHelper.apply(this, findViewById(R.id.settingsRoot));

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        restValue = findViewById(R.id.tvRestValue);
        Slider slider = findViewById(R.id.sliderRest);
        int current = AppSettings.getRestSeconds(this);
        slider.setValue(current);
        updateRestLabel(current);

        slider.addOnChangeListener((s, value, fromUser) -> updateRestLabel(Math.round(value)));
        slider.addOnSliderTouchListener(new Slider.OnSliderTouchListener() {
            @Override
            public void onStartTrackingTouch(Slider slider) {
            }

            @Override
            public void onStopTrackingTouch(Slider slider) {
                AppSettings.setRestSeconds(SettingsActivity.this, Math.round(slider.getValue()));
            }
        });

        TextView version = findViewById(R.id.tvVersion);
        version.setText(getString(R.string.version_label, versionName(), versionCode()));

        findViewById(R.id.btnPrivacy).setOnClickListener(v ->
                openUrl(getString(R.string.privacy_url)));
        findViewById(R.id.btnSupport).setOnClickListener(v ->
                openUrl(getString(R.string.support_url)));
        findViewById(R.id.btnAttributions).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(R.string.attributions)
                        .setMessage(R.string.attributions_body)
                        .setPositiveButton(android.R.string.ok, null)
                        .show());
    }

    private void updateRestLabel(int seconds) {
        if (seconds == 1) {
            restValue.setText(R.string.rest_value_one);
        } else {
            restValue.setText(getString(R.string.rest_value_many, seconds));
        }
    }

    private void openUrl(String url) {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    private String versionName() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            return info.versionName == null ? "" : info.versionName;
        } catch (Exception e) {
            return "";
        }
    }

    private int versionCode() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            return info.versionCode;
        } catch (Exception e) {
            return 0;
        }
    }
}
