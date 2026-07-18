package com.codealpha.appsuite;

import android.animation.Animator;
import android.animation.AnimatorInflater;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import java.util.List;

public class FlashcardFragment extends Fragment {

    private FlashcardDbHelper dbHelper;
    private List<Flashcard> flashcardList;
    private int currentIndex = 0;

    private CardView cardFront;
    private CardView cardBack;
    private TextView tvQuestion;
    private TextView tvAnswer;
    private TextView tvProgress;

    private boolean isShowingBack = false;
    private AnimatorSet mSetRightOut;
    private AnimatorSet mSetLeftIn;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_flashcard, container, false);

        dbHelper = new FlashcardDbHelper(getContext());
        loadFlashcards();

        cardFront = view.findViewById(R.id.card_front);
        cardBack = view.findViewById(R.id.card_back);
        tvQuestion = view.findViewById(R.id.tv_question_text);
        tvAnswer = view.findViewById(R.id.tv_answer_text);
        tvProgress = view.findViewById(R.id.tv_card_progress);

        // Load 3D animations
        mSetRightOut = (AnimatorSet) AnimatorInflater.loadAnimator(getContext(), R.animator.card_flip_right_out);
        mSetLeftIn = (AnimatorSet) AnimatorInflater.loadAnimator(getContext(), R.animator.card_flip_left_in);

        // Flip triggers
        view.findViewById(R.id.btn_show_answer).setOnClickListener(v -> flipCard());
        view.findViewById(R.id.btn_show_question).setOnClickListener(v -> flipCard());

        // Navigations
        view.findViewById(R.id.btn_next).setOnClickListener(v -> navigateNext());
        view.findViewById(R.id.btn_prev).setOnClickListener(v -> navigatePrev());

        // CRUD buttons
        view.findViewById(R.id.btn_add_card).setOnClickListener(v -> showAddDialog());
        view.findViewById(R.id.btn_edit_card).setOnClickListener(v -> showEditDialog());
        view.findViewById(R.id.btn_delete_card).setOnClickListener(v -> deleteCurrentCard());

        // Adjust camera distance for realistic 3D perspective
        float scale = getResources().getDisplayMetrics().density;
        int distance = 8000;
        cardFront.setCameraDistance(distance * scale);
        cardBack.setCameraDistance(distance * scale);

        updateUI();

        return view;
    }

    private void loadFlashcards() {
        flashcardList = dbHelper.getAllFlashcards();
        if (currentIndex >= flashcardList.size()) {
            currentIndex = Math.max(0, flashcardList.size() - 1);
        }
    }

    private void updateUI() {
        // Reset state to show question (front)
        if (isShowingBack) {
            cardFront.setVisibility(View.VISIBLE);
            cardBack.setVisibility(View.INVISIBLE);
            cardFront.setRotationY(0);
            cardBack.setRotationY(0);
            isShowingBack = false;
        }

        if (flashcardList.isEmpty()) {
            tvQuestion.setText("No Flashcards! Please add one below.");
            tvAnswer.setText("");
            tvProgress.setText("Deck empty");
            cardFront.findViewById(R.id.btn_show_answer).setEnabled(false);
        } else {
            Flashcard current = flashcardList.get(currentIndex);
            tvQuestion.setText(current.getQuestion());
            tvAnswer.setText(current.getAnswer());
            tvProgress.setText(String.format("Card %d of %d", (currentIndex + 1), flashcardList.size()));
            cardFront.findViewById(R.id.btn_show_answer).setEnabled(true);
        }
    }

    private void flipCard() {
        if (flashcardList.isEmpty()) return;

        if (!isShowingBack) {
            mSetRightOut.setTarget(cardFront);
            mSetLeftIn.setTarget(cardBack);
            cardBack.setVisibility(View.VISIBLE);
            mSetRightOut.start();
            mSetLeftIn.start();
            mSetLeftIn.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    cardFront.setVisibility(View.INVISIBLE);
                }
            });
            isShowingBack = true;
        } else {
            mSetRightOut.setTarget(cardBack);
            mSetLeftIn.setTarget(cardFront);
            cardFront.setVisibility(View.VISIBLE);
            mSetRightOut.start();
            mSetLeftIn.start();
            mSetLeftIn.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    cardBack.setVisibility(View.INVISIBLE);
                }
            });
            isShowingBack = false;
        }
    }

    private void navigateNext() {
        if (flashcardList.isEmpty()) return;
        currentIndex = (currentIndex + 1) % flashcardList.size();
        updateUI();
    }

    private void navigatePrev() {
        if (flashcardList.isEmpty()) return;
        currentIndex = (currentIndex - 1 + flashcardList.size()) % flashcardList.size();
        updateUI();
    }

    private void showAddDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_flashcard, null);
        EditText etQuestion = dialogView.findViewById(R.id.et_question);
        EditText etAnswer = dialogView.findViewById(R.id.et_answer);
        TextView title = dialogView.findViewById(R.id.dialog_title);
        title.setText("Add New Flashcard");

        new AlertDialog.Builder(getContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String q = etQuestion.getText().toString().trim();
                    String a = etAnswer.getText().toString().trim();
                    if (!q.isEmpty() && !a.isEmpty()) {
                        dbHelper.addFlashcard(q, a);
                        loadFlashcards();
                        currentIndex = flashcardList.size() - 1; // Go to last added
                        updateUI();
                        Toast.makeText(getContext(), "Flashcard saved!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getContext(), "Fields cannot be empty!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditDialog() {
        if (flashcardList.isEmpty()) {
            Toast.makeText(getContext(), "No card to edit!", Toast.LENGTH_SHORT).show();
            return;
        }

        Flashcard current = flashcardList.get(currentIndex);

        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_flashcard, null);
        EditText etQuestion = dialogView.findViewById(R.id.et_question);
        EditText etAnswer = dialogView.findViewById(R.id.et_answer);
        TextView title = dialogView.findViewById(R.id.dialog_title);
        title.setText("Edit Flashcard");

        etQuestion.setText(current.getQuestion());
        etAnswer.setText(current.getAnswer());

        new AlertDialog.Builder(getContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setView(dialogView)
                .setPositiveButton("Update", (dialog, which) -> {
                    String q = etQuestion.getText().toString().trim();
                    String a = etAnswer.getText().toString().trim();
                    if (!q.isEmpty() && !a.isEmpty()) {
                        dbHelper.updateFlashcard(current.getId(), q, a);
                        loadFlashcards();
                        updateUI();
                        Toast.makeText(getContext(), "Flashcard updated!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getContext(), "Fields cannot be empty!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteCurrentCard() {
        if (flashcardList.isEmpty()) {
            Toast.makeText(getContext(), "No card to delete!", Toast.LENGTH_SHORT).show();
            return;
        }

        Flashcard current = flashcardList.get(currentIndex);
        new AlertDialog.Builder(getContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Delete Flashcard")
                .setMessage("Are you sure you want to delete this flashcard?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteFlashcard(current.getId());
                    loadFlashcards();
                    updateUI();
                    Toast.makeText(getContext(), "Card deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
