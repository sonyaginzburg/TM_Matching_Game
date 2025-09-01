package com.example.tmmatchinggame.activities;

import static androidx.preference.PreferenceManager.getDefaultSharedPreferences;

import static com.example.tmmatchinggame.classes.Utils.showInfoDialog;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import com.example.tmmatchinggame.R;
import com.example.tmmatchinggame.classes.Card;
import com.example.tmmatchinggame.classes.MatchingGame;
import com.google.android.material.snackbar.Snackbar;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Handler;
import android.os.Looper;
import android.view.View;

import com.example.tmmatchinggame.databinding.ActivityMainBinding;

import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private boolean mUseAutoSave;

    private String mKEY_AUTO_SAVE;

    private ImageView[] cardViews = new ImageView[8];

    private MatchingGame gameLogic;

    private List<Card> uniqueCards;

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        setupFAB();
        setupCardViews();
        setupGame();
    }

    private void setupCardViews() {
        cardViews[0] = findViewById(R.id.card1);
        cardViews[1] = findViewById(R.id.card2);
        cardViews[2] = findViewById(R.id.card3);
        cardViews[3] = findViewById(R.id.card4);
        cardViews[4] = findViewById(R.id.card5);
        cardViews[5] = findViewById(R.id.card6);
        cardViews[6] = findViewById(R.id.card7);
        cardViews[7] = findViewById(R.id.card8);
    }

    private void setupFAB() {
        binding.fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                resetGame();
                Snackbar.make(view, "New Game Started", Snackbar.LENGTH_LONG)
                        .setAnchorView(R.id.fab)
                        .show();
            }
        });
    }

    private void resetGame() {
        gameLogic.shuffleCards();
        updateUI();
    }

    private void setupGame() {
        uniqueCards = new ArrayList<>();
        uniqueCards.add(new Card(0, R.drawable.butterfly_tp));
        uniqueCards.add(new Card(1, R.drawable.flower_tp));
        uniqueCards.add(new Card(2, R.drawable.sun_tp));
        uniqueCards.add(new Card(3, R.drawable.tree_tp));

        gameLogic = new MatchingGame(uniqueCards);
    }

    public void onCardClicked(View view) {
        for (int i = 0; i < cardViews.length; i++) {
            if (view.getId() == cardViews[i].getId()) {
                if (gameLogic.selectCard(i)) {
                    updateUI();

                    if (gameLogic.isReadyToCheckMatch()) {
                        boolean isMatch = gameLogic.checkForMatch();

                        if (!isMatch) {
                            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                updateUI();
                            }, 1000);
                        } else {
                            updateUI();
                        }
                        if (gameLogic.isGameOver()) {
                            Toast.makeText(this, "You found all 4 matches!",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                }
                break;
            }
        }
    }

    private void updateUI() {
        List<Card> cards = gameLogic.getCards();
        for (int i = 0; i < cards.size(); i++) {
            if (cards.get(i).isFlipped() || cards.get(i).isMatched()) {
                cardViews[i].setImageResource(cards.get(i).getImage());
            } else {
                cardViews[i].setImageResource(R.drawable.card_back);
            }
        }
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();


        if (id == R.id.action_settings) {
            showSettings();
            return true;
        } else if (id == R.id.action_about) {
            showAbout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void restoreOrSetFromPreferences_AllAppAndGameSettings() {
        SharedPreferences sp = getDefaultSharedPreferences(this);
        mUseAutoSave = sp.getBoolean(mKEY_AUTO_SAVE, true);
    }

    private void showAbout() {
        showInfoDialog(MainActivity.this, "About Matching Game",
                "Insert little bio here\n" +
                        "\nCreated by C. Mandel and S. Ginzburg\nSummer '25 - MCOO 255");
    }

    private void showSettings() {
        //dismissSnackBarIfShown();
        Intent intent = new Intent(getApplicationContext(), SettingsActivity.class);
        settingsLauncher.launch(intent);
    }

    ActivityResultLauncher<Intent> settingsLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> restoreOrSetFromPreferences_AllAppAndGameSettings());


}