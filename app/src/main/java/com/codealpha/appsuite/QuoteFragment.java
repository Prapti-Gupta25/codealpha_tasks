package com.codealpha.appsuite;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import java.util.Random;

public class QuoteFragment extends Fragment {

    private TextView tvQuoteText;
    private TextView tvQuoteAuthor;
    private CardView cardQuote;

    private static class Quote {
        String text;
        String author;

        Quote(String text, String author) {
            this.text = text;
            this.author = author;
        }
    }

    private final Quote[] quotes = new Quote[]{
            new Quote("Any fool can write code that a computer can understand. Good programmers write code that humans can understand.", "Martin Fowler"),
            new Quote("First, solve the problem. Then, write the code.", "John Johnson"),
            new Quote("Experience is the name everyone gives to their mistakes.", "Oscar Wilde"),
            new Quote("In order to be irreplaceable one must always be different.", "Coco Chanel"),
            new Quote("Java is to JavaScript what car is to Carpet.", "Chris Heilmann"),
            new Quote("Code is like humor. When you have to explain it, it’s bad.", "Cory House"),
            new Quote("Fix the cause, not the symptom.", "Steve Maguire"),
            new Quote("Optimism is a occupational hazard of programming: feedback is the treatment.", "Kent Beck"),
            new Quote("Make it work, make it right, make it fast.", "Kent Beck"),
            new Quote("Simplicity is the soul of efficiency.", "Austin Freeman"),
            new Quote("Before software can be reusable it first has to be usable.", "Ralph Johnson"),
            new Quote("There are only two hard things in Computer Science: cache invalidation and naming things.", "Phil Karlton"),
            new Quote("One of my most productive days was throwing away 1000 lines of code.", "Ken Thompson"),
            new Quote("Programming is not about what you know; it's about what you can figure out.", "Chris Pine"),
            new Quote("The only way to learn a new programming language is by writing programs in it.", "Dennis Ritchie"),
            new Quote("Computers are good at following instructions, but not at reading your mind.", "Donald Knuth"),
            new Quote("The best error message is the one that never shows up.", "Thomas Fuchs"),
            new Quote("Talk is cheap. Show me the code.", "Linus Torvalds"),
            new Quote("Computers are useless. They can only give you answers.", "Pablo Picasso"),
            new Quote("Software is a great combination between artistry and engineering.", "Bill Gates"),
            new Quote("Quality is a product of a conflict between programmers and testers.", "Anonymous"),
            new Quote("We build our computer systems the way we build our cities: over time, without a plan, on top of ruins.", "Ellen Ullman"),
            new Quote("Design is not just what it looks like and feels like. Design is how it works.", "Steve Jobs"),
            new Quote("The function of good software is to make the complex appear simple.", "Grady Booch"),
            new Quote("It's not a bug. It's an undocumented feature.", "Anonymous"),
            new Quote("You might not think that programmers are artists, but programming is an extremely creative profession. It's logic-based creativity.", "John Romero"),
            new Quote("Perfection is achieved, not when there is nothing more to add, but when there is nothing left to take away.", "Antoine de Saint-Exupéry"),
            new Quote("If you think math is hard, try web design.", "Trish Parr"),
            new Quote("Testing leads to failure, and failure leads to understanding.", "Brittany Fiston"),
            new Quote("The most disastrous thing that you can ever learn is your first programming language.", "Alan Kay")
    };

    private final Random random = new Random();
    private int currentQuoteIndex = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_quote, container, false);

        tvQuoteText = view.findViewById(R.id.tv_quote_text);
        tvQuoteAuthor = view.findViewById(R.id.tv_quote_author);
        cardQuote = view.findViewById(R.id.card_quote);

        view.findViewById(R.id.btn_new_quote).setOnClickListener(v -> displayRandomQuote());
        view.findViewById(R.id.btn_copy).setOnClickListener(v -> copyToClipboard());
        view.findViewById(R.id.btn_share).setOnClickListener(v -> shareQuote());

        displayRandomQuote();

        return view;
    }

    private void displayRandomQuote() {
        int nextIndex;
        // Avoid repeating the same quote immediately
        do {
            nextIndex = random.nextInt(quotes.length);
        } while (nextIndex == currentQuoteIndex && quotes.length > 1);

        currentQuoteIndex = nextIndex;
        Quote selected = quotes[currentQuoteIndex];

        // Custom fade animation
        AlphaAnimation fadeOut = new AlphaAnimation(1.0f, 0.0f);
        fadeOut.setDuration(150);
        fadeOut.setFillAfter(true);

        AlphaAnimation fadeIn = new AlphaAnimation(0.0f, 1.0f);
        fadeIn.setDuration(250);
        fadeIn.setFillAfter(true);

        tvQuoteText.startAnimation(fadeOut);
        tvQuoteAuthor.startAnimation(fadeOut);

        tvQuoteText.postDelayed(() -> {
            tvQuoteText.setText(selected.text);
            tvQuoteAuthor.setText(String.format("— %s", selected.author));
            tvQuoteText.startAnimation(fadeIn);
            tvQuoteAuthor.startAnimation(fadeIn);
        }, 150);
    }

    private void copyToClipboard() {
        Quote current = quotes[currentQuoteIndex];
        String fullText = "\"" + current.text + "\" — " + current.author;

        ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Copied Quote", fullText);
        if (clipboard != null) {
            clipboard.setPrimaryClip(clip);
            Toast.makeText(getContext(), "Quote copied to clipboard!", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareQuote() {
        Quote current = quotes[currentQuoteIndex];
        String fullText = "\"" + current.text + "\" — " + current.author;

        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, fullText);
        sendIntent.setType("text/plain");

        Intent shareIntent = Intent.createChooser(sendIntent, "Share this Quote");
        startActivity(shareIntent);
    }
}
