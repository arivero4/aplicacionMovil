package com.example.proyecto.data.local;

import com.example.proyecto.data.local.entities.CourseEntity;
import com.example.proyecto.data.local.entities.LessonEntity;
import com.example.proyecto.data.local.entities.ModuleEntity;
import com.example.proyecto.data.local.entities.OptionEntity;
import com.example.proyecto.data.local.entities.PracticeExercise;
import com.example.proyecto.data.local.entities.QuestionEntity;
import com.example.proyecto.data.local.entities.QuizEntity;
import com.example.proyecto.utils.AppLogger;

public class DatabaseSeeder {

    public static void seed(AppDatabase db) {
        if (db.courseDao().getCourseCount() > 0) {
            // Ya hay cursos — verificar si faltan ejercicios y agregarlos
            if (db.practiceExerciseDao().getExerciseCount() < 10) {
                AppLogger.d("DatabaseSeeder", "Ejercicios incompletos — complementando...");
                seedMissingExercises(db);
            }
            return;
        }
        AppLogger.d("DatabaseSeeder", "Insertando datos iniciales...");
        seedCourse1(db);
        seedCourse2(db);
        seedCourse3(db);
        seedCourse4(db);
        seedCourse5(db);
        seedCourse6(db);
        seedCourse7(db);
        seedCourse8(db);
        AppLogger.d("DatabaseSeeder", "Datos iniciales insertados correctamente");
    }

    /** Agrega ejercicios y preguntas prácticas a los cursos que no los tienen */
    private static void seedMissingExercises(AppDatabase db) {
        java.util.List<com.example.proyecto.data.local.entities.CourseEntity> courses =
                db.courseDao().getAllCourses();
        for (com.example.proyecto.data.local.entities.CourseEntity course : courses) {
            java.util.List<com.example.proyecto.data.local.entities.ModuleEntity> modules =
                    db.moduleDao().getModulesByCourse(course.id);
            for (com.example.proyecto.data.local.entities.ModuleEntity module : modules) {
                java.util.List<com.example.proyecto.data.local.entities.LessonEntity> lessons =
                        db.lessonDao().getLessonsByModule(module.id);
                for (int i = 0; i < lessons.size(); i++) {
                    com.example.proyecto.data.local.entities.LessonEntity lesson = lessons.get(i);
                    // Solo agregar si no tiene ejercicios
                    if (db.practiceExerciseDao().getExercisesByLesson(lesson.id).isEmpty()) {
                        addGenericExercise(db, lesson, course.category, i + 1);
                    }
                }
                // Actualizar quiz del módulo con preguntas prácticas si no las tiene
                com.example.proyecto.data.local.entities.QuizEntity quiz =
                        db.quizDao().getQuizByModule(module.id);
                if (quiz != null) {
                    addPracticeQuestionsIfMissing(db, quiz, module, course.category);
                }
            }
        }
        AppLogger.d("DatabaseSeeder", "Ejercicios complementados correctamente");
    }

    private static void addGenericExercise(AppDatabase db,
            com.example.proyecto.data.local.entities.LessonEntity lesson,
            String category, int order) {
        String[] code = getExerciseCode(category, lesson.title);
        insertExercise(db, lesson.id, 1,
                "Práctica: " + lesson.title,
                "Lee el contenido de esta lección y aplica lo aprendido. " +
                "Analiza el código de ejemplo, identifica cada parte y " +
                "trata de modificarlo para ver cómo cambia el resultado.",
                code[0],
                code[1],
                "Este ejercicio refuerza " + lesson.title + ". " +
                "Practica el concepto varias veces hasta que lo domines.",
                "Revisa la lección nuevamente si algo no está claro.", 1);
    }

    private static String[] getExerciseCode(String category, String title) {
        if (category != null && category.equals("Programación")) {
            return new String[]{
                "// Ejemplo en Java:\npublic class Ejemplo {\n    public static void main(String[] args) {\n        // Escribe tu código aquí\n        System.out.println(\"Hola desde \" + \"" + title + "\");\n    }\n}",
                "Hola desde " + title
            };
        } else if (category != null && category.equals("Diseño")) {
            return new String[]{
                "<!-- Ejemplo XML en Android -->\n<LinearLayout\n    android:layout_width=\"match_parent\"\n    android:layout_height=\"wrap_content\"\n    android:orientation=\"vertical\">\n\n    <TextView\n        android:layout_width=\"wrap_content\"\n        android:layout_height=\"wrap_content\"\n        android:text=\"" + title + "\"\n        android:textSize=\"18sp\"/>\n\n</LinearLayout>",
                "Se muestra un TextView con el texto: " + title
            };
        } else {
            return new String[]{
                "// Aplica el concepto de " + title + "\n// Paso 1: Analiza el patrón\n// Paso 2: Implementa la solución\n// Paso 3: Verifica el resultado",
                "La implementación correcta del concepto: " + title
            };
        }
    }

    private static void addPracticeQuestionsIfMissing(AppDatabase db,
            com.example.proyecto.data.local.entities.QuizEntity quiz,
            com.example.proyecto.data.local.entities.ModuleEntity module,
            String category) {
        java.util.List<com.example.proyecto.data.local.entities.QuestionEntity> existing =
                db.quizDao().getQuestionsByQuiz(quiz.id);
        // Verificar si ya hay preguntas de tipo PRACTICE
        boolean hasPractice = false;
        for (com.example.proyecto.data.local.entities.QuestionEntity q : existing) {
            if ("PRACTICE".equals(q.type)) { hasPractice = true; break; }
        }
        // Actualizar todas las existentes sin tipo a THEORY
        for (com.example.proyecto.data.local.entities.QuestionEntity q : existing) {
            if (q.type == null || q.type.isEmpty()) {
                q.type = "THEORY";
                db.quizDao().insertQuestion(q); // REPLACE actualiza
            }
        }
        if (!hasPractice) {
            // Agregar una pregunta práctica con código
            String[] pq = getPracticeQuestion(category, module.title);
            com.example.proyecto.data.local.entities.QuestionEntity q =
                    new com.example.proyecto.data.local.entities.QuestionEntity();
            q.quizId = quiz.id;
            q.text = pq[0];
            q.type = "PRACTICE";
            q.codeSnippet = pq[1];
            q.orderNumber = existing.size() + 1;
            long qId = db.quizDao().insertQuestion(q);

            String[][] opts = {{"A. " + pq[2], "B. " + pq[3], "C. " + pq[4], "D. " + pq[5]}};
            for (int j = 0; j < 4; j++) {
                com.example.proyecto.data.local.entities.OptionEntity opt =
                        new com.example.proyecto.data.local.entities.OptionEntity();
                opt.questionId = qId;
                opt.text = opts[0][j];
                opt.isCorrect = (j == 0);
                db.quizDao().insertOption(opt);
            }
        }
    }

    private static String[] getPracticeQuestion(String category, String moduleTitle) {
        if ("Programación".equals(category)) {
            return new String[]{
                "¿Cuál es la salida de este código?",
                "int a = 5;\nint b = 3;\nint c = a * b + 2;\nSystem.out.println(c);",
                "17", "13", "15", "8"
            };
        } else if ("Diseño".equals(category)) {
            return new String[]{
                "¿Qué atributo XML define el color de fondo de una vista?",
                "<View\n    android:layout_width=\"match_parent\"\n    android:layout_height=\"100dp\"\n    android:background=\"#FF5722\"/>",
                "android:background", "android:color", "android:fill", "android:paint"
            };
        } else {
            return new String[]{
                "¿Cuál de estas opciones es correcta según el patrón estudiado?",
                "// Patrón aplicado en: " + moduleTitle,
                "Separar responsabilidades", "Mezclar todo en una clase", "Usar solo herencia", "Evitar interfaces"
            };
        }
    }

    private static void seedCourse1(AppDatabase db) {
        long courseId = db.courseDao().insertCourse(newCourse(
                "Introducción a Android",
                "Aprende a desarrollar aplicaciones móviles desde cero con Android Studio y Java. Desde tu primera app hasta actividades, intents y layouts.",
                "Programación", "Principiante", "Juan Pérez"));

        long m1 = insertModule(db, courseId, 1, "Configuración del entorno", "Instala y configura Android Studio");
        long l1 = db.lessonDao().insertLesson(newLesson(m1, 1, "Instalación de Android Studio",
                "Android Studio es el IDE oficial de Google para desarrollo Android.\n\n" +
                "Pasos de instalación:\n" +
                "1. Descarga desde developer.android.com/studio\n" +
                "2. Ejecuta el instalador y acepta los términos\n" +
                "3. Elige 'Standard Installation' para configuración automática\n" +
                "4. El instalador descargará el SDK de Android\n" +
                "5. Acepta las licencias del SDK\n\n" +
                "Requisitos mínimos:\n" +
                "• RAM: 8 GB (recomendado 16 GB)\n" +
                "• Espacio en disco: 8 GB\n" +
                "• Sistema operativo: Windows 10/11, macOS 10.14+, Linux Ubuntu 20.04+"));
        insertExercise(db, l1, 1,
                "Verifica tu instalación",
                "Abre Android Studio y verifica que el SDK Manager muestre al menos Android 14 (API 34) instalado. Ve a Tools → SDK Manager y anota qué versiones están disponibles.",
                "// En tu archivo build.gradle verifica:\nandroid {\n    compileSdk = 34\n    defaultConfig {\n        minSdk = 24\n        targetSdk = 34\n    }\n}",
                "El archivo build.gradle debe mostrar compileSdk = 34 y targetSdk = 34",
                "Estas versiones indican que tu proyecto usa Android 14 como objetivo. compileSdk es para compilar, targetSdk es el objetivo de ejecución.",
                "Busca el archivo app/build.gradle.kts en el panel de proyecto de Android Studio", 1);

        long l2 = db.lessonDao().insertLesson(newLesson(m1, 2, "Crear tu primer proyecto",
                "Crea tu primera aplicación Android paso a paso:\n\n" +
                "1. File → New → New Project\n" +
                "2. Selecciona 'Empty Views Activity'\n" +
                "3. Configura:\n" +
                "   • Name: MiPrimeraApp\n" +
                "   • Package: com.miempresa.miprimerapp\n" +
                "   • Language: Java\n" +
                "   • Minimum SDK: API 24\n" +
                "4. Clic en Finish\n\n" +
                "Android Studio creará automáticamente:\n" +
                "• MainActivity.java — lógica principal\n" +
                "• activity_main.xml — diseño de la pantalla\n" +
                "• AndroidManifest.xml — configuración de la app\n" +
                "• build.gradle — dependencias del proyecto"));
        insertExercise(db, l2, 1,
                "Cambia el texto de bienvenida",
                "En tu proyecto nuevo, modifica el TextView en activity_main.xml para que muestre tu nombre en lugar de 'Hello World'. Luego ejecuta la app en el emulador.",
                "<!-- En activity_main.xml -->\n<TextView\n    android:id=\"@+id/tvGreeting\"\n    android:layout_width=\"wrap_content\"\n    android:layout_height=\"wrap_content\"\n    android:text=\"¡Hola, Juan!\"\n    android:textSize=\"24sp\"\n    android:textStyle=\"bold\"/>",
                "La app muestra: ¡Hola, [Tu nombre]!",
                "El atributo android:text define el texto visible. Puedes cambiarlo directamente en el XML o en res/values/strings.xml para mejor mantenimiento.",
                "Abre activity_main.xml en modo Design y haz doble clic sobre el TextView", 1);

        long l3 = db.lessonDao().insertLesson(newLesson(m1, 3, "Estructura del proyecto Android",
                "Entender la estructura del proyecto es fundamental:\n\n" +
                "📁 app/src/main/\n" +
                "├── java/ → Todo el código Java/Kotlin\n" +
                "├── res/ → Recursos de la app\n" +
                "│   ├── layout/ → Archivos XML de pantallas\n" +
                "│   ├── values/ → Strings, colores, estilos\n" +
                "│   ├── drawable/ → Imágenes y gráficos\n" +
                "│   └── mipmap/ → Íconos de la app\n" +
                "└── AndroidManifest.xml → Configuración global\n\n" +
                "📁 app/\n" +
                "└── build.gradle.kts → Dependencias y configuración de compilación\n\n" +
                "Regla de oro: El código va en java/, los recursos visuales van en res/"));
        insertExercise(db, l3, 1,
                "Agrega un color personalizado",
                "Abre res/values/colors.xml y agrega un color personalizado llamado 'mi_color_favorito'. Luego úsalo como fondo de tu pantalla principal.",
                "<!-- En res/values/colors.xml -->\n<resources>\n    <color name=\"mi_color_favorito\">#FF6B6B</color>\n</resources>\n\n<!-- En activity_main.xml -->\n<LinearLayout\n    android:background=\"@color/mi_color_favorito\"\n    ...>",
                "La pantalla muestra un fondo de color #FF6B6B (rojo suave)",
                "Los colores en Android se definen en formato hexadecimal #RRGGBB o #AARRGGBB (con transparencia). Siempre defínelos en colors.xml para reutilizarlos.",
                "El archivo colors.xml está en app/src/main/res/values/", 1);

        insertQuiz(db, m1, "Evaluación: Entorno Android",
                new String[]{
                    "¿Cuál es el IDE oficial para desarrollar apps Android?",
                    "¿Qué archivo contiene los permisos y configuración global de la app?",
                    "¿Cuál es la salida de este código en un TextView?",
                    "¿En qué carpeta se colocan los archivos de diseño XML?",
                    "¿Cuál de estos es un tipo de recurso válido en Android?"
                },
                new String[]{"THEORY","THEORY","PRACTICE","THEORY","THEORY"},
                new String[]{null, null,
                    "String nombre = \"Android\";\nint version = 14;\nString texto = nombre + \" \" + version;\ntv.setText(texto);",
                    null, null},
                new String[][]{
                    {"Android Studio","Eclipse","IntelliJ IDEA","NetBeans"},
                    {"AndroidManifest.xml","build.gradle","MainActivity.java","strings.xml"},
                    {"Android14","Android 14","android 14","Error de compilación"},
                    {"res/layout","src/design","app/views","main/screens"},
                    {"@drawable","@code","@logic","@program"}
                },
                new int[]{0, 0, 1, 0, 0});

        long m2 = insertModule(db, courseId, 2, "Fundamentos de Java para Android", "Conceptos esenciales de Java");
        long lj1 = db.lessonDao().insertLesson(newLesson(m2, 1, "Variables, tipos y operadores",
                "Java es un lenguaje fuertemente tipado. Cada variable debe tener un tipo declarado.\n\n" +
                "Tipos primitivos más usados:\n" +
                "• int — números enteros: int edad = 25;\n" +
                "• double — decimales: double precio = 9.99;\n" +
                "• boolean — verdadero/falso: boolean activo = true;\n" +
                "• char — un carácter: char letra = 'A';\n\n" +
                "Tipo referencia más usado:\n" +
                "• String — cadenas de texto: String nombre = \"María\";\n\n" +
                "Operadores aritméticos: + - * / %\n" +
                "Operadores de comparación: == != > < >= <=\n" +
                "Operadores lógicos: && (Y) || (O) ! (NO)"));
        insertExercise(db, lj1, 1,
                "Calcula el área de un rectángulo",
                "Declara dos variables 'base' y 'altura' de tipo double. Calcula el área (base * altura) y guárdala en una tercera variable. Muestra el resultado en un TextView.",
                "// En MainActivity.java\ndouble base = 5.0;\ndouble altura = 3.5;\ndouble area = base * altura;\n\nString resultado = \"Área = \" + area + \" m²\";\nbinding.tvResultado.setText(resultado);",
                "Área = 17.5 m²",
                "El operador * multiplica los valores. La concatenación con + convierte el double a String automáticamente en Java.",
                "Recuerda declarar las variables con su tipo antes de usarlas", 1);

        insertExercise(db, lj1, 2,
                "Comprueba si un número es par",
                "Usa el operador módulo (%) para verificar si un número es par o impar. Si el número % 2 == 0, es par. Muestra el resultado en pantalla.",
                "int numero = 42;\nboolean esPar = (numero % 2 == 0);\n\nString mensaje;\nif (esPar) {\n    mensaje = numero + \" es par\";\n} else {\n    mensaje = numero + \" es impar\";\n}\nbinding.tvResultado.setText(mensaje);",
                "42 es par",
                "El operador módulo (%) devuelve el resto de la división. 42 % 2 = 0 porque 42 es divisible por 2 sin residuo.",
                "El operador % en Java da el residuo de la división entera", 1);

        long lj2 = db.lessonDao().insertLesson(newLesson(m2, 2, "Métodos y clases",
                "Los métodos son bloques de código reutilizables que realizan una tarea específica.\n\n" +
                "Estructura de un método:\n" +
                "tipoRetorno nombreMetodo(parámetros) {\n" +
                "    // cuerpo\n" +
                "    return valor; // si no es void\n" +
                "}\n\n" +
                "Ejemplo:\n" +
                "public int sumar(int a, int b) {\n" +
                "    return a + b;\n" +
                "}\n\n" +
                "Una clase agrupa datos (atributos) y comportamiento (métodos):\n" +
                "public class Persona {\n" +
                "    String nombre;\n" +
                "    int edad;\n\n" +
                "    public String saludar() {\n" +
                "        return \"Hola, soy \" + nombre;\n" +
                "    }\n" +
                "}"));
        insertExercise(db, lj2, 1,
                "Crea una clase Estudiante",
                "Crea una clase llamada 'Estudiante' con los atributos nombre (String), edad (int) y promedio (double). Agrega un método 'getInfo()' que retorne un String con la información del estudiante.",
                "public class Estudiante {\n    String nombre;\n    int edad;\n    double promedio;\n\n    public Estudiante(String nombre, int edad, double promedio) {\n        this.nombre = nombre;\n        this.edad = edad;\n        this.promedio = promedio;\n    }\n\n    public String getInfo() {\n        return nombre + \" | \" + edad + \" años | Promedio: \" + promedio;\n    }\n}",
                "Ana | 20 años | Promedio: 4.5",
                "El constructor inicializa los atributos. La palabra 'this' se refiere al objeto actual. El método getInfo() construye un String con concatenación.",
                "El constructor tiene el mismo nombre que la clase y no tiene tipo de retorno", 2);

        insertQuiz(db, m2, "Evaluación: Java para Android",
                new String[]{
                    "¿Cuál es el tipo correcto para almacenar texto en Java?",
                    "¿Qué imprime este código?",
                    "¿Cuál es la salida de este programa?",
                    "¿Qué operador verifica igualdad en Java?",
                    "¿Qué devuelve este método?"
                },
                new String[]{"THEORY","PRACTICE","PRACTICE","THEORY","PRACTICE"},
                new String[]{
                    null,
                    "int x = 10;\nint y = 3;\nint resultado = x % y;\nSystem.out.println(resultado);",
                    "String msg = \"Hola\";\nmsg = msg + \" Mundo\";\nmsg = msg + \"!\";\nSystem.out.println(msg.length());",
                    null,
                    "public int cuadrado(int n) {\n    return n * n;\n}\n// Llamada:\ncuadrado(5);"
                },
                new String[][]{
                    {"String","Text","char","word"},
                    {"1","3","10","0"},
                    {"11","10","12","9"},
                    {"==","=","equals()","compare()"},
                    {"25","10","5","Error"}
                },
                new int[]{0, 0, 0, 0, 0});
    }

    private static void seedCourse2(AppDatabase db) {
        long courseId = db.courseDao().insertCourse(newCourse(
                "Diseño de Interfaces con XML",
                "Domina los layouts de Android: ConstraintLayout, RecyclerView y Material Design.",
                "Diseño", "Intermedio", "María García"));

        long m1 = insertModule(db, courseId, 1, "Layouts básicos", "LinearLayout, RelativeLayout y ConstraintLayout");
        long lc1 = db.lessonDao().insertLesson(newLesson(m1, 1, "LinearLayout",
                "LinearLayout organiza sus hijos en una sola fila horizontal o vertical.\n\n" +
                "Atributos clave:\n" +
                "• android:orientation=\"vertical\" — apila vistas de arriba a abajo\n" +
                "• android:orientation=\"horizontal\" — coloca vistas de izquierda a derecha\n" +
                "• android:layout_weight — distribuye el espacio proporcionalmente\n\n" +
                "Ejemplo: un formulario de login usa LinearLayout vertical con campos de email y contraseña."));
        insertExercise(db, lc1, 1,
                "Crea un formulario con LinearLayout",
                "Diseña un LinearLayout vertical que contenga: un TextView de título, un EditText para email y un Button de enviar. Usa layout_weight para que el EditText ocupe más espacio.",
                "<LinearLayout\n    android:layout_width=\"match_parent\"\n    android:layout_height=\"match_parent\"\n    android:orientation=\"vertical\"\n    android:padding=\"16dp\">\n\n    <TextView\n        android:text=\"Formulario\"\n        android:textSize=\"20sp\"\n        android:layout_width=\"wrap_content\"\n        android:layout_height=\"wrap_content\"/>\n\n    <EditText\n        android:hint=\"Email\"\n        android:layout_width=\"match_parent\"\n        android:layout_height=\"0dp\"\n        android:layout_weight=\"1\"/>\n\n    <Button\n        android:text=\"Enviar\"\n        android:layout_width=\"match_parent\"\n        android:layout_height=\"wrap_content\"/>\n\n</LinearLayout>",
                "Un formulario con título, campo de email expandido y botón al final",
                "android:layout_height=\"0dp\" con layout_weight=\"1\" hace que el EditText tome todo el espacio disponible entre el título y el botón.",
                "Usa android:layout_weight='1' en el EditText para que se expanda", 1);

        long lc2 = db.lessonDao().insertLesson(newLesson(m1, 2, "ConstraintLayout",
                "ConstraintLayout es el layout más flexible y eficiente de Android.\n\n" +
                "Funciona con restricciones (constraints) que definen la posición de cada vista relativa a otras o al contenedor:\n\n" +
                "• app:layout_constraintTop_toTopOf=\"parent\" — pega al tope\n" +
                "• app:layout_constraintStart_toEndOf=\"@id/otraVista\" — va después de otraVista\n" +
                "• app:layout_constraintHorizontal_bias=\"0.5\" — centra horizontalmente\n\n" +
                "Ventaja: evita jerarquías anidadas, mejorando el rendimiento."));
        insertExercise(db, lc2, 1,
                "Centra un elemento en pantalla",
                "Usa ConstraintLayout para centrar perfectamente un TextView en la pantalla, tanto horizontal como verticalmente.",
                "<androidx.constraintlayout.widget.ConstraintLayout\n    android:layout_width=\"match_parent\"\n    android:layout_height=\"match_parent\">\n\n    <TextView\n        android:id=\"@+id/tvCenter\"\n        android:layout_width=\"wrap_content\"\n        android:layout_height=\"wrap_content\"\n        android:text=\"¡Centrado!\"\n        android:textSize=\"24sp\"\n        app:layout_constraintTop_toTopOf=\"parent\"\n        app:layout_constraintBottom_toBottomOf=\"parent\"\n        app:layout_constraintStart_toStartOf=\"parent\"\n        app:layout_constraintEnd_toEndOf=\"parent\"/>\n\n</androidx.constraintlayout.widget.ConstraintLayout>",
                "Un TextView con el texto '¡Centrado!' en el centro exacto de la pantalla",
                "Para centrar en ConstraintLayout necesitas 4 constraints: Top, Bottom, Start y End anclados al parent. Esto crea una tensión igual en todas las direcciones.",
                "Necesitas 4 constraints: Top, Bottom, Start y End al 'parent'", 1);

        long lc3 = db.lessonDao().insertLesson(newLesson(m1, 3, "RecyclerView",
                "RecyclerView es el componente para mostrar listas y grids de forma eficiente.\n\n" +
                "Componentes necesarios:\n" +
                "1. RecyclerView — el contenedor en el XML\n" +
                "2. Adapter — convierte datos en vistas (ViewHolder pattern)\n" +
                "3. LayoutManager — define cómo se organizan los items\n\n" +
                "Ventaja sobre ListView: reutiliza vistas (recicla), por eso es más rápido con listas largas.\n\n" +
                "Tipos de LayoutManager:\n" +
                "• LinearLayoutManager — lista vertical u horizontal\n" +
                "• GridLayoutManager — cuadrícula\n" +
                "• StaggeredGridLayoutManager — cuadrícula escalonada"));
        insertExercise(db, lc3, 1,
                "Configura un RecyclerView básico",
                "En tu Activity, configura un RecyclerView con LinearLayoutManager y un Adapter simple que muestre una lista de 5 nombres.",
                "// En tu Activity:\nRecyclerView rv = findViewById(R.id.recyclerView);\nrv.setLayoutManager(new LinearLayoutManager(this));\n\nList<String> nombres = Arrays.asList(\n    \"Ana\", \"Carlos\", \"María\", \"Juan\", \"Sofía\"\n);\n\n// Necesitas crear un Adapter que extienda\n// RecyclerView.Adapter<TuViewHolder>",
                "Una lista vertical con 5 nombres, uno por fila",
                "El Adapter es el puente entre los datos (List<String>) y las vistas. Debes sobrescribir onCreateViewHolder(), onBindViewHolder() y getItemCount().",
                "Primero configura el LayoutManager, luego asigna el Adapter con setAdapter()", 2);

        insertQuiz(db, m1, "Evaluación: Layouts Android",
                new String[]{
                    "¿Qué layout es más recomendado para interfaces complejas?",
                    "¿Cuál es la salida de este atributo XML?",
                    "¿Qué necesita obligatoriamente un RecyclerView?",
                    "¿Cómo se centra una vista con ConstraintLayout?"
                },
                new String[]{"THEORY","PRACTICE","THEORY","THEORY"},
                new String[]{null,
                    "<TextView\n    android:layout_width=\"0dp\"\n    android:layout_height=\"wrap_content\"\n    android:layout_weight=\"2\"/>",
                    null, null},
                new String[][]{
                    {"ConstraintLayout","LinearLayout","RelativeLayout","FrameLayout"},
                    {"La vista ocupa 2/3 del espacio disponible","La vista tiene ancho fijo de 2dp","La vista desaparece","Error de compilación"},
                    {"Adapter y LayoutManager","Solo un Adapter","Solo un LayoutManager","Nada extra"},
                    {"Constraints al parent en los 4 lados","Solo constraint Top","Solo constraint Start","margin: auto"}
                },
                new int[]{0,0,0,0});

        long m2 = insertModule(db, courseId, 2, "Material Design", "Guías de diseño de Google");
        long lm1 = db.lessonDao().insertLesson(newLesson(m2, 1, "Colores y tipografía",
                "Material Design define un sistema de colores coherente:\n\n" +
                "• Primary: color principal de la marca\n" +
                "• Secondary: color de acento para elementos destacados\n" +
                "• Surface: fondo de cards y sheets\n" +
                "• Error: para mensajes de error\n\n" +
                "En Android, defínelos en res/values/colors.xml:\n" +
                "<color name=\"primary\">#1A237E</color>\n\n" +
                "Tipografía Material:\n" +
                "• Headline: títulos grandes\n" +
                "• Body: texto de contenido\n" +
                "• Caption: texto pequeño de apoyo"));
        insertExercise(db, lm1, 1,
                "Define tu paleta de colores",
                "Crea una paleta de colores Material Design en colors.xml con un color primario azul oscuro, uno secundario verde teal y uno de error rojo.",
                "<resources>\n    <!-- Colores Material Design -->\n    <color name=\"colorPrimary\">#1A237E</color>\n    <color name=\"colorPrimaryDark\">#000051</color>\n    <color name=\"colorSecondary\">#00BFA5</color>\n    <color name=\"colorError\">#D32F2F</color>\n    <color name=\"colorSurface\">#FFFFFF</color>\n    <color name=\"colorBackground\">#F5F5F7</color>\n</resources>",
                "El archivo colors.xml con 6 colores definidos correctamente",
                "Los colores deben usarse con @color/nombre en los layouts XML. Nunca escribas valores hexadecimales directamente en los layouts — siempre referencía los colores del archivo.",
                "Usa formato #RRGGBB para colores sólidos", 1);

        long lm2 = db.lessonDao().insertLesson(newLesson(m2, 2, "Componentes Material",
                "Material Components for Android (MDC) provee widgets prediseñados:\n\n" +
                "• MaterialButton — botón con esquinas redondeadas y ripple\n" +
                "• TextInputLayout + TextInputEditText — campo con label flotante\n" +
                "• MaterialCardView — card con sombra y esquinas redondeadas\n" +
                "• BottomNavigationView — navegación inferior\n" +
                "• Chip — etiqueta interactiva\n" +
                "• FloatingActionButton (FAB) — botón de acción flotante\n\n" +
                "Para usarlos, agrega en build.gradle:\nimplementation 'com.google.android.material:material:1.x.x'"));
        insertExercise(db, lm2, 1,
                "Crea una card con Material Design",
                "Diseña una MaterialCardView que muestre el nombre y descripción de un curso. Usa TextInputLayout para un campo de búsqueda encima.",
                "<LinearLayout\n    android:orientation=\"vertical\"\n    android:padding=\"16dp\">\n\n    <com.google.android.material.textfield.TextInputLayout\n        android:hint=\"Buscar curso...\"\n        style=\"@style/Widget.MaterialComponents.TextInputLayout.OutlinedBox\">\n        <com.google.android.material.textfield.TextInputEditText\n            android:layout_width=\"match_parent\"\n            android:layout_height=\"wrap_content\"/>\n    </com.google.android.material.textfield.TextInputLayout>\n\n    <com.google.android.material.card.MaterialCardView\n        app:cardCornerRadius=\"12dp\"\n        app:cardElevation=\"4dp\">\n        <LinearLayout android:padding=\"16dp\" android:orientation=\"vertical\">\n            <TextView android:text=\"Curso de Android\" android:textStyle=\"bold\"/>\n            <TextView android:text=\"Aprende desarrollo móvil\"/>\n        </LinearLayout>\n    </com.google.android.material.card.MaterialCardView>\n\n</LinearLayout>",
                "Un campo de búsqueda Material seguido de una card con título y descripción",
                "MaterialCardView reemplaza a CardView simple. Los atributos app:cardCornerRadius y app:cardElevation definen la apariencia visual.",
                "Importa 'com.google.android.material.card.MaterialCardView' en el XML", 1);

        insertQuiz(db, m2, "Evaluación: Material Design",
                new String[]{
                    "¿Dónde se definen los colores en Android?",
                    "¿Qué muestra este componente Material?",
                    "¿Qué componente muestra navegación inferior?"
                },
                new String[]{"THEORY","PRACTICE","THEORY"},
                new String[]{null,
                    "<com.google.android.material.chip.Chip\n    android:text=\"Android\"\n    android:checkable=\"true\"\n    style=\"@style/Widget.MaterialComponents.Chip.Filter\"/>",
                    null},
                new String[][]{
                    {"res/values/colors.xml","res/color.xml","src/colors.java","manifest/colors.xml"},
                    {"Una etiqueta filtrable con texto 'Android'","Un botón con texto Android","Un campo de texto","Un ícono"},
                    {"BottomNavigationView","NavigationView","TabLayout","ActionBar"}
                },
                new int[]{0,0,0});
    }

    private static void seedCourse3(AppDatabase db) {
        long courseId = db.courseDao().insertCourse(newCourse(
                "Base de Datos con Room",
                "Aprende a persistir datos localmente usando Room, la librería oficial de Android.",
                "Programación", "Intermedio", "Carlos López"));

        long m1 = insertModule(db, courseId, 1, "Fundamentos de Room", "Entidades, DAOs y la base de datos");
        insertLesson(db, m1, 1, "¿Qué es Room?", "Room es una capa de abstracción sobre SQLite que simplifica el acceso a la base de datos. Hace parte de Android Jetpack.");
        insertLesson(db, m1, 2, "Entidades (@Entity)", "Una entidad es una clase Java anotada con @Entity que representa una tabla en la base de datos. Cada campo es una columna.");
        insertLesson(db, m1, 3, "DAOs (@Dao)", "Un DAO define los métodos para operar sobre la base de datos usando anotaciones @Insert, @Query, @Update, @Delete.");
        insertQuiz(db, m1, "Quiz: Room Básico", new String[]{
                "¿Qué anotación define una tabla en Room?",
                "¿Qué anotación define la clave primaria?",
                "¿Qué anotación marca una clase como DAO?"
        }, new String[][]{
                {"@Entity", "@Table", "@Database", "@Schema"},
                {"@PrimaryKey", "@Id", "@Key", "@Primary"},
                {"@Dao", "@Repository", "@Service", "@Interface"}
        }, new int[]{0, 0, 0});

        long m2 = insertModule(db, courseId, 2, "Consultas avanzadas", "Queries complejos con Room");
        insertLesson(db, m2, 1, "Consultas personalizadas", "Usa @Query(\"SELECT * FROM table WHERE campo = :valor\") para consultas personalizadas. Room valida el SQL en tiempo de compilación.");
        insertLesson(db, m2, 2, "LiveData con Room", "Los métodos DAO pueden retornar LiveData<List<Entity>> para que la UI se actualice automáticamente cuando cambian los datos.");
        insertQuiz(db, m2, "Quiz: Consultas Room", new String[]{
                "¿Qué anotación se usa para consultas SQL personalizadas?",
                "¿Qué retorna un método DAO para actualizar la UI automáticamente?"
        }, new String[][]{
                {"@Query", "@Select", "@SQL", "@Find"},
                {"LiveData", "List", "ArrayList", "Observable"}
        }, new int[]{0, 0});
    }

    private static void seedCourse4(AppDatabase db) {
        long courseId = db.courseDao().insertCourse(newCourse(
                "Arquitectura MVVM",
                "Implementa el patrón Model-View-ViewModel para apps escalables y testeables.",
                "Arquitectura", "Avanzado", "Ana Rodríguez"));

        long m1 = insertModule(db, courseId, 1, "Patrón MVVM", "Teoría y beneficios del patrón MVVM");
        insertLesson(db, m1, 1, "¿Qué es MVVM?", "MVVM separa la lógica de negocio (ViewModel) de la interfaz (View) y los datos (Model). Facilita el testing y el mantenimiento.");
        insertLesson(db, m1, 2, "ViewModel y LiveData", "ViewModel sobrevive a los cambios de configuración (rotación). LiveData notifica a la UI cuando los datos cambian de forma segura.");
        insertLesson(db, m1, 3, "Repository Pattern", "El Repository es la capa entre ViewModel y fuentes de datos (Room, API). Centraliza la lógica de obtención y caché de datos.");
        insertQuiz(db, m1, "Quiz: MVVM", new String[]{
                "¿Qué capa maneja la lógica de negocio en MVVM?",
                "¿Qué ventaja tiene el ViewModel ante rotaciones de pantalla?",
                "¿Qué patrón centraliza el acceso a los datos?"
        }, new String[][]{
                {"ViewModel", "View", "Model", "Controller"},
                {"Sobrevive a los cambios de configuración", "Se destruye y recrea", "Guarda datos en disco", "Llama al servidor"},
                {"Repository", "Singleton", "Factory", "Observer"}
        }, new int[]{0, 0, 0});
    }

    private static void seedCourse5(AppDatabase db) {
        long courseId = db.courseDao().insertCourse(newCourse(
                "Desarrollo Web con HTML y CSS",
                "Construye sitios web modernos y responsivos desde cero. Domina HTML5, CSS3 y Flexbox.",
                "Diseño", "Principiante", "Laura Martínez"));

        long m1 = insertModule(db, courseId, 1, "HTML5 Fundamentos", "Estructura de páginas web");
        insertLesson(db, m1, 1, "¿Qué es HTML?", "HTML (HyperText Markup Language) es el lenguaje de marcado estándar para crear páginas web. Define la estructura del contenido mediante etiquetas como <h1>, <p>, <div>, <img>.");
        insertLesson(db, m1, 2, "Etiquetas esenciales", "Las etiquetas más importantes: <html>, <head>, <body>, <title>, <meta>. El DOCTYPE declara el tipo de documento. Los atributos class e id identifican elementos.");
        insertLesson(db, m1, 3, "Formularios HTML", "Los formularios permiten recolectar datos del usuario. Usan <form>, <input>, <textarea>, <select>. El atributo action define dónde se envían los datos.");
        insertQuiz(db, m1, "Quiz: HTML5", new String[]{
                "¿Qué etiqueta define el título de una página?",
                "¿Cuál es la etiqueta para un párrafo?",
                "¿Qué atributo identifica un elemento de forma única?"
        }, new String[][]{
                {"<title>", "<heading>", "<head>", "<name>"},
                {"<p>", "<para>", "<text>", "<paragraph>"},
                {"id", "class", "name", "style"}
        }, new int[]{0, 0, 0});

        long m2 = insertModule(db, courseId, 2, "CSS3 y Estilos", "Diseño visual de páginas web");
        insertLesson(db, m2, 1, "Selectores CSS", "Los selectores apuntan a elementos HTML para aplicar estilos. Tipos: etiqueta (p{}), clase (.nombre{}), id (#id{}), y atributo ([type=\"text\"]{}). La especificidad determina qué estilo prevalece.");
        insertLesson(db, m2, 2, "Flexbox Layout", "Flexbox es un modelo de diseño unidimensional. Con display:flex, puedes alinear y distribuir elementos en filas o columnas. Propiedades clave: justify-content, align-items, flex-wrap.");
        insertLesson(db, m2, 3, "Diseño Responsivo", "Media queries adaptan el diseño a diferentes pantallas: @media (max-width: 768px) { ... }. El viewport meta tag es esencial: <meta name=\"viewport\" content=\"width=device-width\">");
        insertQuiz(db, m2, "Quiz: CSS3", new String[]{
                "¿Qué propiedad CSS hace un elemento flexible?",
                "¿Qué media query aplica a pantallas menores de 768px?",
                "¿Cómo se centra horizontalmente con Flexbox?"
        }, new String[][]{
                {"display: flex", "display: block", "display: grid", "display: inline"},
                {"@media (max-width: 768px)", "@media screen < 768px", "@media small", "@media phone"},
                {"justify-content: center", "align-items: center", "text-align: center", "margin: auto"}
        }, new int[]{0, 0, 0});
    }

    private static void seedCourse6(AppDatabase db) {
        long courseId = db.courseDao().insertCourse(newCourse(
                "Git y Control de Versiones",
                "Aprende a gestionar tu código con Git y GitHub. Colabora en proyectos de forma profesional.",
                "Programación", "Principiante", "Diego Fernández"));

        long m1 = insertModule(db, courseId, 1, "Git Básico", "Comandos fundamentales de Git");
        insertLesson(db, m1, 1, "¿Qué es Git?", "Git es un sistema de control de versiones distribuido. Guarda el historial completo de cambios en tu código. Creado por Linus Torvalds en 2005 para el kernel de Linux.");
        insertLesson(db, m1, 2, "Comandos básicos", "Los comandos esenciales: git init (inicializar), git add (preparar cambios), git commit (guardar cambios), git status (ver estado), git log (ver historial).");
        insertLesson(db, m1, 3, "Ramas (Branches)", "Las ramas permiten desarrollar funcionalidades en paralelo. git branch (listar/crear), git checkout (cambiar rama), git merge (fusionar), git branch -d (eliminar).");
        insertQuiz(db, m1, "Quiz: Git Básico", new String[]{
                "¿Qué comando inicializa un repositorio Git?",
                "¿Qué comando guarda cambios en el historial?",
                "¿Qué comando cambia de rama?"
        }, new String[][]{
                {"git init", "git start", "git create", "git new"},
                {"git commit", "git save", "git push", "git add"},
                {"git checkout", "git switch_branch", "git move", "git go"}
        }, new int[]{0, 0, 0});

        long m2 = insertModule(db, courseId, 2, "GitHub y Colaboración", "Trabajo en equipo con GitHub");
        insertLesson(db, m2, 1, "GitHub vs Git", "Git es la herramienta local, GitHub es la plataforma remota. GitHub almacena repositorios en la nube y facilita la colaboración. Alternativas: GitLab, Bitbucket.");
        insertLesson(db, m2, 2, "Pull Requests", "Un Pull Request (PR) propone fusionar cambios de una rama a otra. Es el mecanismo de revisión de código en equipos. Permite comentar, aprobar o solicitar cambios antes de merging.");
        insertQuiz(db, m2, "Quiz: GitHub", new String[]{
                "¿Cuál es la diferencia entre Git y GitHub?",
                "¿Qué es un Pull Request?"
        }, new String[][]{
                {"Git es local, GitHub es la plataforma remota", "Son exactamente lo mismo", "GitHub es local, Git es remoto", "Git es de Microsoft"},
                {"Una propuesta de fusionar cambios", "Un comando de Git", "Un tipo de rama", "Una carpeta del proyecto"}
        }, new int[]{0, 0});
    }

    private static void seedCourse7(AppDatabase db) {
        long courseId = db.courseDao().insertCourse(newCourse(
                "Kotlin para Android",
                "Moderniza tu desarrollo Android con Kotlin. Aprende su sintaxis concisa y sus características avanzadas.",
                "Programación", "Intermedio", "Sofia Herrera"));

        long m1 = insertModule(db, courseId, 1, "Fundamentos de Kotlin", "Sintaxis y características básicas");
        insertLesson(db, m1, 1, "¿Por qué Kotlin?", "Kotlin es el lenguaje oficial de Android desde 2017. Es 100% interoperable con Java, más conciso (reduce el código en ~40%) y tiene null-safety incorporada que previene NullPointerExceptions.");
        insertLesson(db, m1, 2, "Variables y tipos", "En Kotlin: val para inmutables, var para mutables. El sistema de tipos es seguro: String, Int, Double, Boolean. No hay primitivos — todo es objeto. Type inference: val nombre = \"Ana\"");
        insertLesson(db, m1, 3, "Funciones y Lambdas", "Las funciones se declaran con fun. Las lambdas son funciones anónimas: val suma = { a: Int, b: Int -> a + b }. Las funciones de extensión añaden métodos a clases existentes.");
        insertLesson(db, m1, 4, "Null Safety", "Kotlin distingue tipos nulos: String vs String?. El operador Elvis: val nombre = usuario?.nombre ?: \"Anónimo\". El operador !! fuerza un valor no nulo (usa con precaución).");
        insertQuiz(db, m1, "Quiz: Kotlin Básico", new String[]{
                "¿Qué palabra clave define una variable inmutable en Kotlin?",
                "¿Cómo se declara una función en Kotlin?",
                "¿Qué operador maneja valores nulos en Kotlin?"
        }, new String[][]{
                {"val", "final", "const", "immutable"},
                {"fun", "func", "function", "def"},
                {"?:", "??", "||", "&&"}
        }, new int[]{0, 0, 0});

        long m2 = insertModule(db, courseId, 2, "Kotlin Avanzado", "Corrutinas y programación asíncrona");
        insertLesson(db, m2, 1, "Data Classes", "Las data classes generan automáticamente equals(), hashCode(), toString() y copy(). Ejemplo: data class Usuario(val nombre: String, val edad: Int). Son ideales para modelos de datos.");
        insertLesson(db, m2, 2, "Corrutinas", "Las corrutinas permiten programación asíncrona de forma secuencial. launch {} inicia una corrutina, suspend indica funciones suspendibles, withContext cambia el dispatcher.");
        insertQuiz(db, m2, "Quiz: Kotlin Avanzado", new String[]{
                "¿Qué genera automáticamente una data class?",
                "¿Qué función inicia una corrutina?"
        }, new String[][]{
                {"equals(), hashCode(), toString()", "Solo toString()", "Solo equals()", "Nada automático"},
                {"launch", "start", "run", "begin"}
        }, new int[]{0, 0});
    }

    private static void seedCourse8(AppDatabase db) {
        long courseId = db.courseDao().insertCourse(newCourse(
                "Patrones de Diseño en Android",
                "Implementa patrones como Singleton, Observer, Factory y Repository para código mantenible y escalable.",
                "Arquitectura", "Avanzado", "Roberto Vargas"));

        long m1 = insertModule(db, courseId, 1, "Patrones Creacionales", "Singleton, Factory y Builder");
        insertLesson(db, m1, 1, "Patrón Singleton", "Singleton garantiza que una clase tenga una sola instancia. En Android se usa para bases de datos (Room), gestores de red (Retrofit), y preferencias compartidas. Se implementa con un campo static o con object en Kotlin.");
        insertLesson(db, m1, 2, "Patrón Factory", "Factory define una interfaz para crear objetos sin especificar su clase concreta. Útil cuando la creación de objetos es compleja. Ejemplo: ViewModelFactory crea ViewModels con parámetros.");
        insertLesson(db, m1, 3, "Patrón Builder", "Builder construye objetos complejos paso a paso. Muy común en Android: AlertDialog.Builder, Retrofit.Builder, NotificationCompat.Builder. Permite encadenar llamadas de configuración.");
        insertQuiz(db, m1, "Quiz: Patrones Creacionales", new String[]{
                "¿Qué patrón garantiza una única instancia?",
                "¿Qué patrón construye objetos paso a paso?",
                "¿Para qué sirve el patrón Factory?"
        }, new String[][]{
                {"Singleton", "Factory", "Builder", "Observer"},
                {"Builder", "Singleton", "Factory", "Decorator"},
                {"Crear objetos sin especificar su clase concreta", "Guardar el estado de un objeto", "Notificar cambios", "Separar interfaz de implementación"}
        }, new int[]{0, 0, 0});

        long m2 = insertModule(db, courseId, 2, "Patrones de Comportamiento", "Observer, Strategy y Command");
        insertLesson(db, m2, 1, "Patrón Observer", "Observer define una relación uno-a-muchos. Cuando un objeto cambia estado, todos sus dependientes son notificados. En Android: LiveData implementa este patrón. Los Observers se registran y reciben actualizaciones automáticamente.");
        insertLesson(db, m2, 2, "Patrón Repository", "Repository media entre el dominio y la capa de datos. Abstrae el origen de los datos (local/remoto). El ViewModel no sabe si los datos vienen de Room o de una API. Centraliza la lógica de caché.");
        insertQuiz(db, m2, "Quiz: Patrones de Comportamiento", new String[]{
                "¿Qué implementa LiveData en Android?",
                "¿Qué hace el patrón Repository?"
        }, new String[][]{
                {"Patrón Observer", "Patrón Singleton", "Patrón Factory", "Patrón Builder"},
                {"Media entre el dominio y los datos", "Crea objetos", "Guarda el estado", "Define una interfaz"}
        }, new int[]{0, 0});
    }

    // --- Helpers ---

    private static CourseEntity newCourse(String name, String desc, String cat, String diff, String instructor) {
        CourseEntity c = new CourseEntity();
        c.name = name;
        c.description = desc;
        c.category = cat;
        c.difficulty = diff;
        c.instructorName = instructor;
        return c;
    }

    private static long insertModule(AppDatabase db, long courseId, int order, String title, String desc) {
        ModuleEntity m = new ModuleEntity();
        m.courseId = courseId;
        m.title = title;
        m.description = desc;
        m.orderNumber = order;
        return db.moduleDao().insertModule(m);
    }

    private static void insertLesson(AppDatabase db, long moduleId, int order, String title, String content) {
        LessonEntity l = newLesson(moduleId, order, title, content);
        db.lessonDao().insertLesson(l);
    }

    private static LessonEntity newLesson(long moduleId, int order, String title, String content) {
        LessonEntity l = new LessonEntity();
        l.moduleId = moduleId;
        l.title = title;
        l.content = content;
        l.orderNumber = order;
        return l;
    }

    /** Quiz con preguntas mezcladas: teoría + práctica (con código) */
    private static void insertQuiz(AppDatabase db, long moduleId, String title,
                                    String[] questionTexts, String[] types,
                                    String[] codeSnippets,
                                    String[][] options, int[] correctIndexes) {
        QuizEntity quiz = new QuizEntity();
        quiz.moduleId = moduleId;
        quiz.title = title;
        long quizId = db.quizDao().insertQuiz(quiz);

        for (int i = 0; i < questionTexts.length; i++) {
            QuestionEntity q = new QuestionEntity();
            q.quizId = quizId;
            q.text = questionTexts[i];
            q.type = types != null && i < types.length ? types[i] : "THEORY";
            q.codeSnippet = codeSnippets != null && i < codeSnippets.length ? codeSnippets[i] : null;
            q.orderNumber = i + 1;
            long qId = db.quizDao().insertQuestion(q);

            for (int j = 0; j < options[i].length; j++) {
                OptionEntity opt = new OptionEntity();
                opt.questionId = qId;
                opt.text = options[i][j];
                opt.isCorrect = (j == correctIndexes[i]);
                db.quizDao().insertOption(opt);
            }
        }
    }

    /** Versión simplificada solo teoría (compatibilidad) */
    private static void insertQuiz(AppDatabase db, long moduleId, String title,
                                    String[] questions, String[][] options, int[] correctIndexes) {
        String[] types = new String[questions.length];
        for (int i = 0; i < questions.length; i++) types[i] = "THEORY";
        insertQuiz(db, moduleId, title, questions, types, null, options, correctIndexes);
    }

    /** Inserta un ejercicio de práctica vinculado a una lección */
    private static void insertExercise(AppDatabase db, long lessonId, int order,
                                        String title, String instructions,
                                        String codeExample, String expectedOutput,
                                        String explanation, String hint, int difficulty) {
        PracticeExercise ex = new PracticeExercise();
        ex.lessonId = lessonId;
        ex.orderNumber = order;
        ex.title = title;
        ex.instructions = instructions;
        ex.codeExample = codeExample;
        ex.expectedOutput = expectedOutput;
        ex.explanation = explanation;
        ex.hint = hint;
        ex.difficulty = difficulty;
        db.practiceExerciseDao().insertExercise(ex);
    }
}
