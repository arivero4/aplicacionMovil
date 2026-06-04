package com.example.proyecto.ui.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto.R;
import com.example.proyecto.data.local.AppDatabase;
import com.example.proyecto.data.local.entities.CourseEntity;
import com.example.proyecto.data.local.entities.LessonEntity;
import com.example.proyecto.data.local.entities.ModuleEntity;
import com.example.proyecto.data.local.entities.OptionEntity;
import com.example.proyecto.data.local.entities.PracticeExercise;
import com.example.proyecto.data.local.entities.QuestionEntity;
import com.example.proyecto.data.local.entities.QuizEntity;
import com.example.proyecto.databinding.ActivityAddContentBinding;
import com.example.proyecto.utils.SharedPrefManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddContentActivity extends AppCompatActivity {

    private ActivityAddContentBinding binding;
    private AppDatabase db;
    private long instructorId;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private List<CourseEntity> myCourses = new ArrayList<>();
    private List<ModuleEntity> allModules = new ArrayList<>();
    private List<LessonEntity> allLessons = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddContentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        db = AppDatabase.getInstance(this);
        instructorId = SharedPrefManager.getInstance(this).getUserIdLong();

        setupDifficultySpinner();
        setupContentTypeListener();
        loadData();

        binding.btnSave.setOnClickListener(v -> saveContent());
    }

    private void setupDifficultySpinner() {
        String[] difficulties = {"Fácil", "Medio", "Difícil"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, difficulties);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerDifficulty.setAdapter(adapter);
    }

    private void setupContentTypeListener() {
        binding.rgContentType.setOnCheckedChangeListener((group, checkedId) -> {
            binding.formModule.setVisibility(checkedId == R.id.rbModule ? View.VISIBLE : View.GONE);
            binding.formLesson.setVisibility(checkedId == R.id.rbLesson ? View.VISIBLE : View.GONE);
            binding.formQuiz.setVisibility(checkedId == R.id.rbQuiz ? View.VISIBLE : View.GONE);
            binding.formExercise.setVisibility(checkedId == R.id.rbExercise ? View.VISIBLE : View.GONE);
        });
    }

    private void loadData() {
        executor.execute(() -> {
            myCourses = db.courseDao().getCoursesByInstructor(instructorId);

            // Load all modules from instructor's courses
            allModules.clear();
            for (CourseEntity c : myCourses) {
                allModules.addAll(db.moduleDao().getModulesByCourse(c.id));
            }

            // Load all lessons from those modules
            allLessons.clear();
            for (ModuleEntity m : allModules) {
                allLessons.addAll(db.lessonDao().getLessonsByModule(m.id));
            }

            mainHandler.post(this::populateSpinners);
        });
    }

    private void populateSpinners() {
        // Course spinner
        List<String> courseNames = new ArrayList<>();
        for (CourseEntity c : myCourses) courseNames.add(c.name);
        ArrayAdapter<String> cAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, courseNames);
        cAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerModuleCourse.setAdapter(cAdapter);

        // Module spinners
        List<String> moduleNames = new ArrayList<>();
        for (ModuleEntity m : allModules) moduleNames.add(m.title);
        ArrayAdapter<String> mAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, moduleNames);
        mAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerLessonModule.setAdapter(mAdapter);
        binding.spinnerQuizModule.setAdapter(mAdapter);

        // Lesson spinner
        List<String> lessonNames = new ArrayList<>();
        for (LessonEntity l : allLessons) lessonNames.add(l.title);
        ArrayAdapter<String> lAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, lessonNames);
        lAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerExerciseLesson.setAdapter(lAdapter);
    }

    private void saveContent() {
        int checkedId = binding.rgContentType.getCheckedRadioButtonId();

        if (checkedId == R.id.rbModule) {
            saveModule();
        } else if (checkedId == R.id.rbLesson) {
            saveLesson();
        } else if (checkedId == R.id.rbQuiz) {
            saveQuizQuestion();
        } else if (checkedId == R.id.rbExercise) {
            saveExercise();
        }
    }

    private void saveModule() {
        String title = binding.etModuleTitle.getText().toString().trim();
        String desc = binding.etModuleDescription.getText().toString().trim();
        if (title.isEmpty()) {
            binding.etModuleTitle.setError("Requerido");
            return;
        }
        int courseIdx = binding.spinnerModuleCourse.getSelectedItemPosition();
        if (myCourses.isEmpty() || courseIdx < 0) {
            Toast.makeText(this, "No tienes cursos disponibles", Toast.LENGTH_SHORT).show();
            return;
        }
        long courseId = myCourses.get(courseIdx).id;
        executor.execute(() -> {
            ModuleEntity m = new ModuleEntity();
            m.courseId = courseId;
            m.title = title;
            m.description = desc;
            m.orderNumber = allModules.size() + 1;
            db.moduleDao().insertModule(m);
            mainHandler.post(() -> {
                Toast.makeText(this, "Módulo creado: " + title, Toast.LENGTH_SHORT).show();
                loadData();
                binding.etModuleTitle.setText("");
                binding.etModuleDescription.setText("");
            });
        });
    }

    private void saveLesson() {
        String title = binding.etLessonTitle.getText().toString().trim();
        String content = binding.etLessonContent.getText().toString().trim();
        if (title.isEmpty()) {
            binding.etLessonTitle.setError("Requerido");
            return;
        }
        int moduleIdx = binding.spinnerLessonModule.getSelectedItemPosition();
        if (allModules.isEmpty() || moduleIdx < 0) {
            Toast.makeText(this, "No hay módulos disponibles", Toast.LENGTH_SHORT).show();
            return;
        }
        long moduleId = allModules.get(moduleIdx).id;
        executor.execute(() -> {
            LessonEntity lesson = new LessonEntity();
            lesson.moduleId = moduleId;
            lesson.title = title;
            lesson.content = content;
            lesson.orderNumber = allLessons.size() + 1;
            db.lessonDao().insertLesson(lesson);
            mainHandler.post(() -> {
                Toast.makeText(this, "Lección creada: " + title, Toast.LENGTH_SHORT).show();
                loadData();
                binding.etLessonTitle.setText("");
                binding.etLessonContent.setText("");
            });
        });
    }

    private void saveQuizQuestion() {
        String questionText = binding.etQuizQuestion.getText().toString().trim();
        String optA = binding.etOptionA.getText().toString().trim();
        String optB = binding.etOptionB.getText().toString().trim();
        String optC = binding.etOptionC.getText().toString().trim();
        String optD = binding.etOptionD.getText().toString().trim();

        if (questionText.isEmpty() || optA.isEmpty() || optB.isEmpty() || optC.isEmpty() || optD.isEmpty()) {
            Toast.makeText(this, "Completa la pregunta y todas las opciones", Toast.LENGTH_SHORT).show();
            return;
        }

        int moduleIdx = binding.spinnerQuizModule.getSelectedItemPosition();
        if (allModules.isEmpty() || moduleIdx < 0) {
            Toast.makeText(this, "No hay módulos disponibles", Toast.LENGTH_SHORT).show();
            return;
        }

        ModuleEntity selectedModule = allModules.get(moduleIdx);
        String type = binding.rbTheory.isChecked() ? "THEORY" : "PRACTICE";

        // Determine correct answer index (0=A, 1=B, 2=C, 3=D)
        int correctIdx = 0;
        int correctId = binding.rgCorrectOption.getCheckedRadioButtonId();
        if (correctId == R.id.rbCorrectB) correctIdx = 1;
        else if (correctId == R.id.rbCorrectC) correctIdx = 2;
        else if (correctId == R.id.rbCorrectD) correctIdx = 3;

        final int finalCorrectIdx = correctIdx;
        executor.execute(() -> {
            // Get or create quiz for this module
            QuizEntity quiz = db.quizDao().getQuizByModule(selectedModule.id);
            if (quiz == null) {
                quiz = new QuizEntity();
                quiz.moduleId = selectedModule.id;
                quiz.title = selectedModule.title + " - Quiz";
                long qId = db.quizDao().insertQuiz(quiz);
                quiz.id = qId;
            }

            // Create question
            QuestionEntity question = new QuestionEntity();
            question.quizId = quiz.id;
            question.text = questionText;
            question.codeSnippet = binding.etQuizCode.getText().toString().trim();
            question.type = type;
            question.orderNumber = 1;
            long questionId = db.quizDao().insertQuestion(question);

            // Create options
            String[] options = {optA, optB, optC, optD};
            for (int i = 0; i < options.length; i++) {
                OptionEntity opt = new OptionEntity();
                opt.questionId = questionId;
                opt.text = options[i];
                opt.isCorrect = (i == finalCorrectIdx);
                db.quizDao().insertOption(opt);
            }

            mainHandler.post(() -> {
                Toast.makeText(this, "Pregunta creada", Toast.LENGTH_SHORT).show();
                binding.etQuizQuestion.setText("");
                binding.etQuizCode.setText("");
                binding.etOptionA.setText("");
                binding.etOptionB.setText("");
                binding.etOptionC.setText("");
                binding.etOptionD.setText("");
            });
        });
    }

    private void saveExercise() {
        String title = binding.etExerciseTitle.getText().toString().trim();
        String instructions = binding.etExerciseInstructions.getText().toString().trim();
        if (title.isEmpty() || instructions.isEmpty()) {
            Toast.makeText(this, "Título e instrucciones son requeridos", Toast.LENGTH_SHORT).show();
            return;
        }

        int lessonIdx = binding.spinnerExerciseLesson.getSelectedItemPosition();
        if (allLessons.isEmpty() || lessonIdx < 0) {
            Toast.makeText(this, "No hay lecciones disponibles", Toast.LENGTH_SHORT).show();
            return;
        }
        long lessonId = allLessons.get(lessonIdx).id;
        int difficulty = binding.spinnerDifficulty.getSelectedItemPosition() + 1; // 1,2,3

        executor.execute(() -> {
            PracticeExercise ex = new PracticeExercise();
            ex.lessonId = lessonId;
            ex.title = title;
            ex.instructions = instructions;
            ex.codeExample = binding.etExerciseCode.getText().toString().trim();
            ex.expectedOutput = binding.etExerciseExpected.getText().toString().trim();
            ex.hint = binding.etExerciseHint.getText().toString().trim();
            ex.explanation = binding.etExerciseExplanation.getText().toString().trim();
            ex.difficulty = difficulty;
            ex.orderNumber = 1;
            db.practiceExerciseDao().insertExercise(ex);
            mainHandler.post(() -> {
                Toast.makeText(this, "Ejercicio creado: " + title, Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
