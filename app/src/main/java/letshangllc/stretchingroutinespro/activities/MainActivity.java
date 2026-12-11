package letshangllc.stretchingroutinespro.activities;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import letshangllc.stretchingroutinespro.JavaObjects.RoutineItem;
import letshangllc.stretchingroutinespro.R;
import letshangllc.stretchingroutinespro.adapaters.HomeRoutineAdapter;
import letshangllc.stretchingroutinespro.content.ContentRepository;
import letshangllc.stretchingroutinespro.content.RoutineContent;
import letshangllc.stretchingroutinespro.data.CustomRoutineStore;
import letshangllc.stretchingroutinespro.helpers.EdgeToEdgeHelper;
import letshangllc.stretchingroutinespro.review.PlayReviewPrompt;

public class MainActivity extends AppCompatActivity implements HomeRoutineAdapter.Listener {
    private ContentRepository contentRepository;
    private CustomRoutineStore customRoutineStore;
    private HomeRoutineAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        EdgeToEdgeHelper.apply(this, findViewById(R.id.mainRoot));

        PlayReviewPrompt.recordOpen(this);

        contentRepository = new ContentRepository(this);
        customRoutineStore = new CustomRoutineStore(this);
        contentRepository.ensureSeeded();

        RecyclerView recyclerView = findViewById(R.id.rvRoutines);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HomeRoutineAdapter(this);
        recyclerView.setAdapter(adapter);

        ExtendedFloatingActionButton create = findViewById(R.id.btnCreateRoutine);
        create.setOnClickListener(v ->
                startActivity(new Intent(this, CreateRoutineActivity.class)));

        findViewById(R.id.btnSettings).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        contentRepository.refreshIfNeeded(fromNetwork -> runOnUiThread(this::reloadList));
    }

    @Override
    protected void onResume() {
        super.onResume();
        contentRepository.ensureSeeded();
        reloadList();
    }

    private void reloadList() {
        List<RoutineItem> builtIn = new ArrayList<>();
        for (RoutineContent routine : contentRepository.getRoutines()) {
            Integer icon = contentRepository.iconResForRoutine(routine.name);
            builtIn.add(new RoutineItem(
                    routine.id,
                    routine.name,
                    routine.imageUrl,
                    icon != null ? icon : R.drawable.standing_yoga_stretch,
                    false
            ));
        }
        List<RoutineItem> custom = customRoutineStore.loadCustomRoutines();
        adapter.submit(builtIn, custom);
    }

    @Override
    public void onRoutineClick(RoutineItem item) {
        Intent intent = new Intent(this, StretchActivity.class);
        intent.putExtra(getString(R.string.routine_index_intent), item.id);
        intent.putExtra(getString(R.string.routine_name_extra), item.name);
        intent.putExtra(getString(R.string.routine_is_custom_extra), item.custom);
        startActivity(intent);
    }

    @Override
    public void onRoutineLongClick(RoutineItem item, View anchor) {
        CharSequence[] options = new CharSequence[]{
                getString(R.string.edit),
                getString(R.string.delete)
        };
        new AlertDialog.Builder(this)
                .setTitle(item.name)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        Intent intent = new Intent(this, EditRoutineActivity.class);
                        intent.putExtra(getString(R.string.routine_index_intent), item.id);
                        intent.putExtra(getString(R.string.routine_name_extra), item.name);
                        startActivity(intent);
                    } else {
                        confirmDelete(item);
                    }
                })
                .show();
    }

    private void confirmDelete(RoutineItem item) {
        new AlertDialog.Builder(this)
                .setMessage(R.string.delete_confirm)
                .setPositiveButton(R.string.delete, (DialogInterface d, int w) -> {
                    customRoutineStore.deleteRoutine(item.id);
                    Toast.makeText(this, R.string.delete, Toast.LENGTH_SHORT).show();
                    reloadList();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
