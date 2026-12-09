package tn.dhawidarek.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import tn.dhawidarek.app.R;

/**
 * Activité de base des écrans internes.
 * <p>
 * Centralise la barre supérieure : retour, titre, sous-titre et accès aux
 * réglages (langue + thème).
 */
public abstract class AppBarActivity extends AppCompatActivity {

    private TextView textTitle;
    private TextView textSubtitle;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getLayoutId());

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        textTitle = findViewById(R.id.textToolbarTitle);
        textSubtitle = findViewById(R.id.textToolbarSubtitle);

        ImageView buttonBack = findViewById(R.id.buttonBack);
        buttonBack.setOnClickListener(v -> finish());

        ImageView buttonSettings = findViewById(R.id.buttonSettings);
        buttonSettings.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
    }

    /** Identifiant de la mise en page (doit contenir la barre d'outils commune). */
    protected abstract int getLayoutId();

    /** Renseigne le titre et le sous-titre de l'écran. */
    protected void setHeader(int titleRes, int subtitleRes) {
        if (textTitle != null) {
            textTitle.setText(titleRes);
        }
        if (textSubtitle != null) {
            textSubtitle.setText(subtitleRes);
            textSubtitle.setVisibility(subtitleRes == 0 ? TextView.GONE : TextView.VISIBLE);
        }
    }
}
