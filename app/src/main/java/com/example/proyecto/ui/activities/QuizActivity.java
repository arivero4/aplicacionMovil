package com.example.proyecto.ui.activities;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto.data.local.AppDatabase;
import com.example.proyecto.data.local.dao.QuizDao;
import com.example.proyecto.data.local.entities.OptionEntity;
import com.example.proyecto.data.local.entities.QuestionEntity;
import com.example.proyecto.data.local.entities.QuizEntity;
import com.example.proyecto.data.local.entities.QuizResultEntity;
import com.example.proyecto.databinding.ActivityQuizBinding;
import com.example.proyecto.utils.SharedPrefManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class QuizActivity extends AppCompatActivity {

    private ActivityQuizBinding binding;
    private QuizDao quizDao;
    private QuizEntity quiz;
    private List<QuestionEntity> questions = new ArrayList<>();
    private List<List<OptionEntity>> allOptions = new ArrayList<>();
    private int currentIndex = 0;
    private int correctAnswers = 0;
    private long[] selectedOptionIds;
    private long currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuizBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        quizDao = AppDatabase.getInstance(this).quizDao();
        currentUserId = SharedPrefManager.getInstance(this).getUserIdLong();

        long moduleId = getIntent().getLongExtra("module_id", -1);
        if (moduleId == -1) { finish(); return; }

        binding.btnNextQuestion.setOnClickListener(v -> handleNext());
        loadQuiz(moduleId);
    }

    private void loadQuiz(long moduleId) {
        Executors.newSingleThreadExecutor().execute(() -> {
            QuizEntity q = quizDao.getQuizByModule(moduleId);
            if (q == null) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "No hay evaluación para este módulo", Toast.LENGTH_SHORT).show();
                    finish();
                });
                return;
            }
            quiz = q;
            questions = quizDao.getQuestionsByQuiz(q.id);
            for (QuestionEntity qe : questions) {
                allOptions.add(quizDao.getOptionsByQuestion(qe.id));
            }
            selectedOptionIds = new long[questions.size()];
            new Handler(Looper.getMainLooper()).post(this::displayQuestion);
        });
    }

    private void displayQuestion() {
        if (questions.isEmpty()) return;
        QuestionEntity q = questions.get(currentIndex);
        List<OptionEntity> opts = allOptions.get(currentIndex);

        // Texto de la pregunta
        binding.tvQuestionText.setText(q.text);
        binding.tvQuestionCounter.setText("Pregunta " + (currentIndex + 1) + " de " + questions.size());
        binding.tvCorrectCount.setText(correctAnswers + " / " + currentIndex);
        binding.quizProgress.setProgress((int) (((float)(currentIndex + 1) / questions.size()) * 100));

        // Tipo de pregunta
        boolean isPractice = "PRACTICE".equals(q.type);
        if (isPractice) {
            binding.tvQuestionType.setText("💻 PRÁCTICA");
            binding.tvQuestionType.setBackgroundResource(com.example.proyecto.R.drawable.bg_course_architecture);
        } else {
            binding.tvQuestionType.setText("📖 TEORÍA");
            binding.tvQuestionType.setBackgroundResource(com.example.proyecto.R.drawable.bg_difficulty_chip);
        }

        // Mostrar bloque de código si existe
        if (q.codeSnippet != null && !q.codeSnippet.isEmpty()) {
            binding.codeContainer.setVisibility(View.VISIBLE);
            binding.tvCodeSnippet.setText(q.codeSnippet);
        } else {
            binding.codeContainer.setVisibility(View.GONE);
        }

        // Opciones de respuesta con mejor estilo
        binding.rgOptions.removeAllViews();
        String[] labels = {"A", "B", "C", "D"};
        for (int i = 0; i < opts.size(); i++) {
            OptionEntity opt = opts.get(i);
            RadioButton rb = new RadioButton(this);
            String prefix = i < labels.length ? labels[i] + ".  " : "";
            rb.setText(prefix + opt.text);
            rb.setId((int) opt.id);
            rb.setPadding(24, 28, 24, 28);
            rb.setTextSize(15f);
            rb.setTextColor(Color.parseColor("#212121"));
            rb.setButtonTintList(android.content.res.ColorStateList.valueOf(
                    getColor(com.example.proyecto.R.color.primary_color)));
            binding.rgOptions.addView(rb);
        }

        binding.btnNextQuestion.setText(currentIndex == questions.size() - 1 ? "FINALIZAR" : "SIGUIENTE →");
    }

    private void handleNext() {
        int selectedId = binding.rgOptions.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Selecciona una respuesta para continuar", Toast.LENGTH_SHORT).show();
            return;
        }
        selectedOptionIds[currentIndex] = selectedId;

        // Verificar si fue correcta (feedback inmediato)
        List<OptionEntity> opts = allOptions.get(currentIndex);
        boolean wasCorrect = false;
        for (OptionEntity opt : opts) {
            if (opt.id == selectedId && opt.isCorrect) {
                wasCorrect = true;
                break;
            }
        }
        if (wasCorrect) correctAnswers++;
        binding.tvCorrectCount.setText(correctAnswers + " / " + (currentIndex + 1));

        if (currentIndex < questions.size() - 1) {
            currentIndex++;
            binding.rgOptions.clearCheck();
            displayQuestion();
        } else {
            submitQuiz();
        }
    }

    private void submitQuiz() {
        binding.btnNextQuestion.setEnabled(false);
        double score = Math.round((correctAnswers * 100.0 / questions.size()) * 10.0) / 10.0;

        Executors.newSingleThreadExecutor().execute(() -> {
            QuizResultEntity result = new QuizResultEntity();
            result.userId = currentUserId;
            result.quizId = quiz.id;
            result.quizTitle = quiz.title;
            result.score = score;
            result.dateTaken = System.currentTimeMillis();
            quizDao.insertQuizResult(result);

            new Handler(Looper.getMainLooper()).post(() -> showResultDialog(score));
        });
    }

    private void showResultDialog(double score) {
        String emoji = score >= 90 ? "🏆" : score >= 70 ? "✅" : score >= 50 ? "📚" : "💪";
        String message = score >= 90 ? "¡Excelente dominio del tema!" :
                         score >= 70 ? "¡Muy bien! Sigue practicando." :
                         score >= 50 ? "Puedes mejorar. Repasa el contenido." :
                                       "Necesitas repasar el módulo.";

        new AlertDialog.Builder(this)
            .setTitle(emoji + " Evaluación completada")
            .setMessage(
                "Respuestas correctas: " + correctAnswers + " de " + questions.size() +
                "\nPuntuación: " + score + "%" +
                "\n\n" + message
            )
            .setPositiveButton("Ver mi progreso", (d, w) -> finish())
            .setNegativeButton("Cerrar", (d, w) -> finish())
            .setCancelable(false)
            .show();
    }
}
