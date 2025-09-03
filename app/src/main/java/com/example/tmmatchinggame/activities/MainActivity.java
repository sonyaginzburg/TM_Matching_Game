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
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Handler;
import android.os.Looper;
import android.view.View;

import com.example.tmmatchinggame.databinding.ActivityMainBinding;
import com.google.gson.Gson;

import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    //keys for saving the game state during rotation
    private static final String KEY_CARD_IDS = "cardIds";
    private static final String KEY_CARD_IMAGES = "cardImages";
    private static final String KEY_CARD_FLIPPED_STATES = "cardFlippedStates";
    private static final String KEY_CARD_MATCHED_STATES = "cardMatchedStates";
    private static final String KEY_MATCHES_FOUND = "matchesFound";
    private static final String KEY_FIRST_SELECTED_POS = "firstSelectedPos";
    private static final String KEY_SECOND_SELECTED_POS = "secondSelectedPos";


    private boolean mUseAutoSave;
    private MatchingGame mGame;

    private String mKEY_AUTO_SAVE;

    private ImageView[] cardViews = new ImageView[8];

    private MatchingGame gameLogic;

    private List<Card> uniqueCards;

    private ActivityMainBinding binding;
    private Gson gson;

    @Override
    protected void onStop() {
        super.onStop();
        saveGameIfAutoSaveIsOn();
    }

    private void saveGameIfAutoSaveIsOn() {
        SharedPreferences sp = getDefaultSharedPreferences(this);
        // Use the key you defined in strings.xml.
        // We use 'false' as the default here in case the preference file doesn't exist yet.
        boolean isAutoSaveEnabled = sp.getBoolean(getString(R.string.auto_save_key), false);

        if (isAutoSaveEnabled && gameLogic != null && !gameLogic.isGameOver()) {
            // Convert the gameLogic object to a JSON string
            String gameJson = gson.toJson(gameLogic);

            // Save the JSON string to SharedPreferences with a specific key
            sp.edit().putString("saved_game_json", gameJson).apply();
        } else {
            // If auto-save is off, or the game is over, ensure no old game is saved
            sp.edit().remove("saved_game_json").apply();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);

        //check game exists before trying to save it.
        if (gameLogic != null) {
            List<Card> cards = gameLogic.getCards();
            int cardCount = cards.size();

            // Create simple arrays to hold the state of all cards.
            int[] cardIds = new int[cardCount];
            int[] cardImages = new int[cardCount];
            boolean[] cardFlippedStates = new boolean[cardCount];
            boolean[] cardMatchedStates = new boolean[cardCount];

            // Loop through your game's cards and extract their data.
            for (int i = 0; i < cardCount; i++) {
                Card card = cards.get(i);
                cardIds[i] = card.getId();
                cardImages[i] = card.getImage();
                cardFlippedStates[i] = card.isFlipped();
                cardMatchedStates[i] = card.isMatched();
            }

            // Put the simple arrays into the 'outState' Bundle.
            outState.putIntArray(KEY_CARD_IDS, cardIds);
            outState.putIntArray(KEY_CARD_IMAGES, cardImages);
            outState.putBooleanArray(KEY_CARD_FLIPPED_STATES, cardFlippedStates);
            outState.putBooleanArray(KEY_CARD_MATCHED_STATES, cardMatchedStates);

            // Save the number of matches found and the positions of the selected cards
            outState.putInt(KEY_MATCHES_FOUND, gameLogic.getMatchesFound());
            outState.putInt(KEY_FIRST_SELECTED_POS, gameLogic.getFirstCardPos());
            outState.putInt(KEY_SECOND_SELECTED_POS, gameLogic.getSecondCardPos());
        }
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);

        // Get the simple arrays and values back from the Bundle.
        int[] cardIds = savedInstanceState.getIntArray(KEY_CARD_IDS);
        int[] cardImages = savedInstanceState.getIntArray(KEY_CARD_IMAGES);
        boolean[] cardFlippedStates = savedInstanceState.getBooleanArray(KEY_CARD_FLIPPED_STATES);
        boolean[] cardMatchedStates = savedInstanceState.getBooleanArray(KEY_CARD_MATCHED_STATES);
        int matchesFound = savedInstanceState.getInt(KEY_MATCHES_FOUND);
        int firstPos = savedInstanceState.getInt(KEY_FIRST_SELECTED_POS);
        int secondPos = savedInstanceState.getInt(KEY_SECOND_SELECTED_POS);

        // Safety check: only proceed if the data exists.
        if (cardIds != null && cardImages != null && cardFlippedStates != null && cardMatchedStates != null) {
            List<Card> reconstructedCards = new ArrayList<>();

            // Loop through the saved data and rebuild the list of Card objects.
            for (int i = 0; i < cardIds.length; i++) {
                // Use the constructor we added to Card.java
                reconstructedCards.add(new Card(cardIds[i], cardImages[i], cardFlippedStates[i], cardMatchedStates[i]));
            }

            // Use the new constructor we added to MatchingGame.java to rebuild the game.
            gameLogic = new MatchingGame(reconstructedCards, matchesFound, firstPos, secondPos);

            // IMPORTANT: Update the UI to show the restored game.
            updateUI();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize Gson
        gson = new Gson();

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        setupFAB();
        setupCardViews();

        //using auto-save
        boolean loadedFromAutoSave = false; //flag
        SharedPreferences sp = getDefaultSharedPreferences(this);
        String gameJson = sp.getString("saved_game_json", null);

        if (gameJson != null) {
            // A saved game exists, so load it from the JSON string.
            gameLogic = gson.fromJson(gameJson, MatchingGame.class);
            loadedFromAutoSave = true;

            // IMPORTANT: Clear the saved game so it doesn't load again on the next fresh start.
            sp.edit().remove("saved_game_json").apply();
        }

        // If not loaded from auto-save AND it's a completely fresh start (not a rotation)
        if (!loadedFromAutoSave && savedInstanceState == null) {
            setupGame();
        }

        if (loadedFromAutoSave || savedInstanceState == null) { // This condition is key
            updateUI();
        }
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
            }
        });
    }

    private void resetGame() {
        //gameLogic.shuffleCards(); instead calling brand new game instance?
        setupGame();
        updateUI();
        Snackbar.make(binding.getRoot(), "New Game Started", Snackbar.LENGTH_LONG)
                .setAnchorView(R.id.fab)
                .show();
    }

    private void setupGame() {
        uniqueCards = new ArrayList<>();
        uniqueCards.add(new Card(0, R.drawable.butterfly_tpf));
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
                "A simple children's matching game\n" +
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