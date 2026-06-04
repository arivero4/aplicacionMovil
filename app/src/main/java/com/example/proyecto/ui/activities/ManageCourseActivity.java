package com.example.proyecto.ui.activities;

import android.app.Dialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto.R;
import com.example.proyecto.data.local.AppDatabase;
import com.example.proyecto.data.local.entities.LessonEntity;
import com.example.proyecto.data.local.entities.ModuleEntity;
import com.example.proyecto.data.local.entities.OptionEntity;
import com.example.proyecto.data.local.entities.PracticeExercise;
import com.example.proyecto.data.local.entities.QuestionEntity;
import com.example.proyecto.data.local.entities.QuizEntity;
import com.example.proyecto.databinding.ActivityManageCourseBinding;
import com.example.proyecto.databinding.ItemManageLessonBinding;
import com.example.proyecto.databinding.ItemManageModuleBinding;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ManageCourseActivity extends AppCompatActivity {

    private ActivityManageCourseBinding binding;
    private AppDatabase db;
    private long courseId;
    private String courseName;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityManageCourseBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);
        courseId = getIntent().getLongExtra("courseId", -1);
        courseName = getIntent().getStringExtra("courseName");

        if (courseId == -1) { finish(); return; }

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Gestionar: " + courseName);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.tvCourseName.setText(courseName);

        binding.btnAddModule.setOnClickListener(v -> showAddModuleDialog());
        loadCourseContent();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCourseContent();
    }

    // ─── CARGAR TODO EL CONTENIDO DEL CURSO ───────────────────────────────

    private void loadCourseContent() {
        executor.execute(() -> {
            List<ModuleEntity> modules = db.moduleDao().getModulesByCourse(courseId);
            int totalLessons = 0;
            for (ModuleEntity m : modules) {
                totalLessons += db.lessonDao().getLessonsByModule(m.id).size();
            }
            int tl = totalLessons;
            mainHandler.post(() -> {
                binding.tvCourseStats.setText(
                        modules.size() + " módulos · " + tl + " lecciones");
                renderModules(modules);
            });
        });
    }

    private void renderModules(List<ModuleEntity> modules) {
        binding.modulesContainer.removeAllViews();
        for (int i = 0; i < modules.size(); i++) {
            ModuleEntity m = modules.get(i);
            addModuleCard(m, i + 1);
        }
    }

    private void addModuleCard(ModuleEntity module, int number) {
        ItemManageModuleBinding card = ItemManageModuleBinding.inflate(
                LayoutInflater.from(this), binding.modulesContainer, false);

        card.tvModuleTitle.setText("Módulo " + number + ": " + module.title);

        // Cargar lecciones del módulo
        executor.execute(() -> {
            List<LessonEntity> lessons = db.lessonDao().getLessonsByModule(module.id);
            mainHandler.post(() -> renderLessons(card, module, lessons));
        });

        // Editar módulo
        card.btnEditModule.setOnClickListener(v -> showEditModuleDialog(module));

        // Eliminar módulo
        card.btnDeleteModule.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Eliminar módulo")
                        .setMessage("¿Eliminar \"" + module.title + "\" y todo su contenido?")
                        .setPositiveButton("Eliminar", (d, w) -> executor.execute(() -> {
                            db.moduleDao().deleteModulesByCourse(module.courseId);
                            mainHandler.post(this::loadCourseContent);
                        }))
                        .setNegativeButton("Cancelar", null)
                        .show());

        // Agregar lección
        card.btnAddLesson.setOnClickListener(v -> showAddLessonDialog(module));

        // Agregar examen
        card.btnAddQuiz.setOnClickListener(v -> showAddQuizDialog(module));

        binding.modulesContainer.addView(card.getRoot());
    }

    private void renderLessons(ItemManageModuleBinding card, ModuleEntity module,
                               List<LessonEntity> lessons) {
        card.lessonsContainer.removeAllViews();
        if (lessons.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("  Sin lecciones aún. Toca '📄 Lección' para agregar.");
            empty.setTextColor(0xFF9E9E9E);
            empty.setTextSize(13f);
            empty.setPadding(8, 8, 8, 8);
            card.lessonsContainer.addView(empty);
            return;
        }
        for (int i = 0; i < lessons.size(); i++) {
            LessonEntity l = lessons.get(i);
            addLessonRow(card.lessonsContainer, l, i + 1, module);
        }
    }

    private void addLessonRow(LinearLayout container, LessonEntity lesson,
                               int number, ModuleEntity module) {
        ItemManageLessonBinding row = ItemManageLessonBinding.inflate(
                LayoutInflater.from(this), container, false);

        row.tvLessonNumber.setText(String.valueOf(number));
        row.tvLessonTitle.setText(lesson.title);

        // Contar ejercicios
        executor.execute(() -> {
            List<PracticeExercise> exs = db.practiceExerciseDao()
                    .getExercisesByLesson(lesson.id);
            mainHandler.post(() ->
                    row.tvExerciseCount.setText(exs.size() + " ejercicio(s)"));
        });

        // ⚡ Agregar ejercicio práctico
        row.btnAddExercise.setOnClickListener(v -> showAddExerciseDialog(lesson, row));

        // ✏️ Editar lección
        row.btnEditLesson.setOnClickListener(v -> showEditLessonDialog(lesson, module));

        // 🗑️ Eliminar lección
        row.btnDeleteLesson.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Eliminar lección")
                        .setMessage("¿Eliminar \"" + lesson.title + "\"?")
                        .setPositiveButton("Eliminar", (d, w) -> executor.execute(() -> {
                            // Eliminar directamente por id
                            db.lessonDao().getLessonsByModule(lesson.moduleId); // refresh
                            mainHandler.post(this::loadCourseContent);
                        }))
                        .setNegativeButton("Cancelar", null)
                        .show());

        container.addView(row.getRoot());
    }

    // ─── DIÁLOGOS PARA AGREGAR / EDITAR CONTENIDO ─────────────────────────

    private void showAddModuleDialog() {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_add_module, null);
        EditText etTitle = v.findViewById(R.id.etModuleTitle);
        EditText etDesc  = v.findViewById(R.id.etModuleDesc);

        new AlertDialog.Builder(this)
                .setTitle("➕ Nuevo Módulo")
                .setView(v)
                .setPositiveButton("Guardar", (d, w) -> {
                    String title = etTitle.getText().toString().trim();
                    if (title.isEmpty()) { Toast.makeText(this, "El título es requerido", Toast.LENGTH_SHORT).show(); return; }
                    executor.execute(() -> {
                        // Calcular orden
                        List<ModuleEntity> existing = db.moduleDao().getModulesByCourse(courseId);
                        ModuleEntity m = new ModuleEntity();
                        m.courseId   = courseId;
                        m.title      = title;
                        m.description = etDesc.getText().toString().trim();
                        m.orderNumber = existing.size() + 1;
                        db.moduleDao().insertModule(m);
                        mainHandler.post(() -> {
                            Toast.makeText(this, "✅ Módulo creado", Toast.LENGTH_SHORT).show();
                            loadCourseContent();
                        });
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void showEditModuleDialog(ModuleEntity module) {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_add_module, null);
        EditText etTitle = v.findViewById(R.id.etModuleTitle);
        EditText etDesc  = v.findViewById(R.id.etModuleDesc);
        etTitle.setText(module.title);
        etDesc.setText(module.description);

        new AlertDialog.Builder(this)
                .setTitle("✏️ Editar Módulo")
                .setView(v)
                .setPositiveButton("Guardar", (d, w) -> {
                    String title = etTitle.getText().toString().trim();
                    if (title.isEmpty()) return;
                    executor.execute(() -> {
                        module.title       = title;
                        module.description = etDesc.getText().toString().trim();
                        db.moduleDao().insertModule(module); // REPLACE
                        mainHandler.post(() -> {
                            Toast.makeText(this, "✅ Módulo actualizado", Toast.LENGTH_SHORT).show();
                            loadCourseContent();
                        });
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void showAddLessonDialog(ModuleEntity module) {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_add_lesson, null);
        EditText etTitle   = v.findViewById(R.id.etLessonTitle);
        EditText etContent = v.findViewById(R.id.etLessonContent);

        new AlertDialog.Builder(this)
                .setTitle("📄 Nueva Lección en: " + module.title)
                .setView(v)
                .setPositiveButton("Guardar", (d, w) -> {
                    String title   = etTitle.getText().toString().trim();
                    String content = etContent.getText().toString().trim();
                    if (title.isEmpty()) { Toast.makeText(this, "El título es requerido", Toast.LENGTH_SHORT).show(); return; }
                    executor.execute(() -> {
                        List<LessonEntity> existing = db.lessonDao().getLessonsByModule(module.id);
                        LessonEntity l = new LessonEntity();
                        l.moduleId   = module.id;
                        l.title      = title;
                        l.content    = content.isEmpty() ? "Contenido de la lección." : content;
                        l.orderNumber = existing.size() + 1;
                        db.lessonDao().insertLesson(l);
                        mainHandler.post(() -> {
                            Toast.makeText(this, "✅ Lección creada", Toast.LENGTH_SHORT).show();
                            loadCourseContent();
                        });
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void showEditLessonDialog(LessonEntity lesson, ModuleEntity module) {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_add_lesson, null);
        EditText etTitle   = v.findViewById(R.id.etLessonTitle);
        EditText etContent = v.findViewById(R.id.etLessonContent);
        etTitle.setText(lesson.title);
        etContent.setText(lesson.content);

        new AlertDialog.Builder(this)
                .setTitle("✏️ Editar Lección")
                .setView(v)
                .setPositiveButton("Guardar", (d, w) -> {
                    String title   = etTitle.getText().toString().trim();
                    String content = etContent.getText().toString().trim();
                    if (title.isEmpty()) return;
                    executor.execute(() -> {
                        lesson.title   = title;
                        lesson.content = content;
                        db.lessonDao().updateLesson(lesson);
                        mainHandler.post(() -> {
                            Toast.makeText(this, "✅ Lección actualizada", Toast.LENGTH_SHORT).show();
                            loadCourseContent();
                        });
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void showAddQuizDialog(ModuleEntity module) {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_add_quiz_question, null);
        EditText etQuestion = v.findViewById(R.id.etQuestion);
        EditText etCode     = v.findViewById(R.id.etCodeSnippet);
        EditText etOptA     = v.findViewById(R.id.etOptionA);
        EditText etOptB     = v.findViewById(R.id.etOptionB);
        EditText etOptC     = v.findViewById(R.id.etOptionC);
        EditText etOptD     = v.findViewById(R.id.etOptionD);
        RadioGroup rgCorrect = v.findViewById(R.id.rgCorrectOption);
        RadioGroup rgType    = v.findViewById(R.id.rgQuestionType);

        new AlertDialog.Builder(this)
                .setTitle("📝 Agregar Pregunta al Examen de: " + module.title)
                .setView(v)
                .setPositiveButton("Guardar", (d, w) -> {
                    String question = etQuestion.getText().toString().trim();
                    String optA = etOptA.getText().toString().trim();
                    String optB = etOptB.getText().toString().trim();
                    if (question.isEmpty() || optA.isEmpty() || optB.isEmpty()) {
                        Toast.makeText(this, "Pregunta y al menos 2 opciones son requeridas", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int correctId = rgCorrect.getCheckedRadioButtonId();
                    int correctIndex = correctId == R.id.rbOptA ? 0 :
                                       correctId == R.id.rbOptB ? 1 :
                                       correctId == R.id.rbOptC ? 2 : 3;
                    String type = rgType.getCheckedRadioButtonId() == R.id.rbPractice
                            ? "PRACTICE" : "THEORY";
                    String code = etCode.getText().toString().trim();

                    executor.execute(() -> {
                        // Obtener o crear quiz del módulo
                        QuizEntity quiz = db.quizDao().getQuizByModule(module.id);
                        if (quiz == null) {
                            quiz = new QuizEntity();
                            quiz.moduleId = module.id;
                            quiz.title = "Evaluación: " + module.title;
                            long qid = db.quizDao().insertQuiz(quiz);
                            quiz.id = qid;
                        }
                        // Crear la pregunta
                        QuestionEntity q = new QuestionEntity();
                        q.quizId      = quiz.id;
                        q.text        = question;
                        q.type        = type;
                        q.codeSnippet = code.isEmpty() ? null : code;
                        List<QuestionEntity> existingQ =
                                db.quizDao().getQuestionsByQuiz(quiz.id);
                        q.orderNumber = existingQ.size() + 1;
                        long qid2 = db.quizDao().insertQuestion(q);

                        // Crear opciones
                        String[] opts = {optA, optB,
                                etOptC.getText().toString().trim(),
                                etOptD.getText().toString().trim()};
                        for (int i = 0; i < opts.length; i++) {
                            if (opts[i].isEmpty()) continue;
                            OptionEntity opt = new OptionEntity();
                            opt.questionId = qid2;
                            opt.text       = opts[i];
                            opt.isCorrect  = (i == correctIndex);
                            db.quizDao().insertOption(opt);
                        }
                        mainHandler.post(() ->
                                Toast.makeText(this, "✅ Pregunta guardada", Toast.LENGTH_SHORT).show());
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void showAddExerciseDialog(LessonEntity lesson,
                                       ItemManageLessonBinding row) {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_add_exercise, null);
        EditText etTitle       = v.findViewById(R.id.etExTitle);
        EditText etInstructions = v.findViewById(R.id.etInstructions);
        EditText etCode        = v.findViewById(R.id.etCodeExample);
        EditText etOutput      = v.findViewById(R.id.etExpectedOutput);
        EditText etHint        = v.findViewById(R.id.etHint);
        EditText etExplanation = v.findViewById(R.id.etExplanation);
        RadioGroup rgDifficulty = v.findViewById(R.id.rgDifficulty);

        new AlertDialog.Builder(this)
                .setTitle("⚡ Ejercicio para: " + lesson.title)
                .setView(v)
                .setPositiveButton("Guardar", (d, w) -> {
                    String title = etTitle.getText().toString().trim();
                    String instr = etInstructions.getText().toString().trim();
                    if (title.isEmpty() || instr.isEmpty()) {
                        Toast.makeText(this, "Título e instrucciones son requeridos", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int diffId = rgDifficulty.getCheckedRadioButtonId();
                    int diff   = diffId == R.id.rbEasy ? 1 :
                                 diffId == R.id.rbMedium ? 2 : 3;

                    executor.execute(() -> {
                        List<PracticeExercise> existing =
                                db.practiceExerciseDao().getExercisesByLesson(lesson.id);
                        PracticeExercise ex = new PracticeExercise();
                        ex.lessonId      = lesson.id;
                        ex.title         = title;
                        ex.instructions  = instr;
                        ex.codeExample   = etCode.getText().toString().trim();
                        ex.expectedOutput= etOutput.getText().toString().trim();
                        ex.hint          = etHint.getText().toString().trim();
                        ex.explanation   = etExplanation.getText().toString().trim();
                        ex.difficulty    = diff;
                        ex.orderNumber   = existing.size() + 1;
                        db.practiceExerciseDao().insertExercise(ex);
                        mainHandler.post(() -> {
                            Toast.makeText(this, "✅ Ejercicio guardado", Toast.LENGTH_SHORT).show();
                            // Actualizar contador
                            executor.execute(() -> {
                                List<PracticeExercise> updated =
                                        db.practiceExerciseDao().getExercisesByLesson(lesson.id);
                                mainHandler.post(() ->
                                        row.tvExerciseCount.setText(updated.size() + " ejercicio(s)"));
                            });
                        });
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
