package com.codealpha.appsuite;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    private final Fragment flashcardFragment = new FlashcardFragment();
    private final Fragment quoteFragment = new QuoteFragment();
    private Fragment activeFragment = flashcardFragment;
    private FragmentManager fragmentManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fragmentManager = getSupportFragmentManager();

        // Initial setup of fragments
        fragmentManager.beginTransaction()
                .add(R.id.fragment_container, quoteFragment, "quotes")
                .hide(quoteFragment)
                .commit();

        fragmentManager.beginTransaction()
                .add(R.id.fragment_container, flashcardFragment, "flashcards")
                .commit();

        BottomNavigationView navView = findViewById(R.id.bottom_navigation);
        navView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_flashcards) {
                    fragmentManager.beginTransaction().hide(activeFragment).show(flashcardFragment).commit();
                    activeFragment = flashcardFragment;
                    return true;
                } else if (itemId == R.id.nav_quotes) {
                    fragmentManager.beginTransaction().hide(activeFragment).show(quoteFragment).commit();
                    activeFragment = quoteFragment;
                    return true;
                }
                return false;
            }
        });
    }
}
