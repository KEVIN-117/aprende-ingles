package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.ProgressDao
import com.example.data.dao.VerbDao
import com.example.data.dao.LinkingWordDao
import com.example.data.model.Progress
import com.example.data.model.Verb
import com.example.data.model.LinkingWord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Verb::class, Progress::class, LinkingWord::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun verbDao(): VerbDao
    abstract fun progressDao(): ProgressDao
    abstract fun linkingWordDao(): LinkingWordDao


    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "english_learner_database"
                )
                .fallbackToDestructiveMigration() // Reset schema cleanly on version upgrades
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.verbDao())
                }
            }
        }

        suspend fun populateDatabase(verbDao: VerbDao) {
            val defaultVerbs = listOf(
                // --- General ---
                Verb(
                    present = "go", past = "went", participle = "gone",
                    spanish = "Ir", pronunciation = "/ɡoʊ/", isIrregular = true,
                    exampleEnglish = "I want to go to the park.",
                    exampleSpanish = "Quiero ir al parque.",
                    category = "General"
                ),
                Verb(
                    present = "speak", past = "spoke", participle = "spoken",
                    spanish = "Hablar", pronunciation = "/spiːk/", isIrregular = true,
                    exampleEnglish = "She can speak English fluently.",
                    exampleSpanish = "Ella puede hablar inglés con fluidez.",
                    category = "General"
                ),
                Verb(
                    present = "understand", past = "understood", participle = "understood",
                    spanish = "Entender", pronunciation = "/ˌʌndərˈstænd/", isIrregular = true,
                    exampleEnglish = "Do you understand the question?",
                    exampleSpanish = "¿Entiendes la pregunta?",
                    category = "General"
                ),
                Verb(
                    present = "take", past = "took", participle = "taken",
                    spanish = "Tomar", pronunciation = "/teɪk/", isIrregular = true,
                    exampleEnglish = "Take a deep breath and relax.",
                    exampleSpanish = "Toma una respiración profunda y relájate.",
                    category = "General"
                ),
                Verb(
                    present = "learn", past = "learned", participle = "learned",
                    spanish = "Aprender", pronunciation = "/lɜːrn/", isIrregular = false,
                    exampleEnglish = "I want to learn new English words every day.",
                    exampleSpanish = "Quiero aprender nuevas palabras en inglés todos los días.",
                    category = "General"
                ),
                Verb(
                    present = "write", past = "wrote", participle = "written",
                    spanish = "Escribir", pronunciation = "/raɪt/", isIrregular = true,
                    exampleEnglish = "Write your name on the paper.",
                    exampleSpanish = "Escribe tu nombre en el papel.",
                    category = "General"
                ),
                Verb(
                    present = "begin", past = "began", participle = "begun",
                    spanish = "Comenzar", pronunciation = "/bɪˈɡɪn/", isIrregular = true,
                    exampleEnglish = "Let us begin the English lesson.",
                    exampleSpanish = "Comencemos la lección de inglés.",
                    category = "General"
                ),
                Verb(
                    present = "break", past = "broke", participle = "broken",
                    spanish = "Romper", pronunciation = "/breɪk/", isIrregular = true,
                    exampleEnglish = "Don't break the glass window.",
                    exampleSpanish = "No rompas la ventana de vidrio.",
                    category = "General"
                ),
                Verb(
                    present = "choose", past = "chose", participle = "chosen",
                    spanish = "Elegir", pronunciation = "/tʃuːz/", isIrregular = true,
                    exampleEnglish = "Please choose your favorite option.",
                    exampleSpanish = "Por favor elige tu opción favorita.",
                    category = "General"
                ),
                Verb(
                    present = "succeed", past = "succeeded", participle = "succeeded",
                    spanish = "Tener éxito / triunfar", pronunciation = "/səkˈsiːd/", isIrregular = false,
                    exampleEnglish = "With constant practice, you will succeed.",
                    exampleSpanish = "Con práctica constante, tendrás éxito.",
                    category = "General"
                ),

                // --- Ingeniería de Software ---
                Verb(
                    present = "develop", past = "developed", participle = "developed",
                    spanish = "Desarrollar", pronunciation = "/dɪˈvɛləp/", isIrregular = false,
                    exampleEnglish = "We develop secure software applications.",
                    exampleSpanish = "Desarrollamos aplicaciones de software seguras.",
                    category = "Ingeniería de Software"
                ),
                Verb(
                    present = "solve", past = "solved", participle = "solved",
                    spanish = "Resolver", pronunciation = "/sɒlv/", isIrregular = false,
                    exampleEnglish = "They solved the programming issue.",
                    exampleSpanish = "Resolvieron el problema de programación.",
                    category = "Ingeniería de Software"
                ),
                Verb(
                    present = "implement", past = "implemented", participle = "implemented",
                    spanish = "Implementar", pronunciation = "/ˈɪmplɪˌmɛnt/", isIrregular = false,
                    exampleEnglish = "We must implement a clean design.",
                    exampleSpanish = "Debemos implementar un diseño limpio.",
                    category = "Ingeniería de Software"
                ),
                Verb(
                    present = "compile", past = "compiled", participle = "compiled",
                    spanish = "Compilar", pronunciation = "/kəmˈpaɪl/", isIrregular = false,
                    exampleEnglish = "You must compile the code before running it.",
                    exampleSpanish = "Debes compilar el código antes de ejecutarlo.",
                    category = "Ingeniería de Software"
                ),
                Verb(
                    present = "debug", past = "debugged", participle = "debugged",
                    spanish = "Depurar / buscar errores", pronunciation = "/diːˈbʌɡ/", isIrregular = false,
                    exampleEnglish = "I spent two hours trying to debug this function.",
                    exampleSpanish = "Pasé dos horas intentando depurar esta función.",
                    category = "Ingeniería de Software"
                ),
                Verb(
                    present = "deploy", past = "deployed", participle = "deployed",
                    spanish = "Desplegar / poner en producción", pronunciation = "/dɪˈplɔɪ/", isIrregular = false,
                    exampleEnglish = "We deploy the application to the cloud every Friday.",
                    exampleSpanish = "Desplegamos la aplicación en la nube cada viernes.",
                    category = "Ingeniería de Software"
                ),
                Verb(
                    present = "run", past = "ran", participle = "run",
                    spanish = "Ejecutar / correr", pronunciation = "/rʌn/", isIrregular = true,
                    exampleEnglish = "Run the script to start the server.",
                    exampleSpanish = "Ejecuta el script para iniciar el servidor.",
                    category = "Ingeniería de Software"
                ),
                Verb(
                    present = "integrate", past = "integrated", participle = "integrated",
                    spanish = "Integrar", pronunciation = "/ˈɪntɪɡreɪt/", isIrregular = false,
                    exampleEnglish = "We need to integrate the database with the new API.",
                    exampleSpanish = "Necesitamos integrar la base de datos con la nueva API.",
                    category = "Ingeniería de Software"
                ),

                // --- Medicina ---
                Verb(
                    present = "prescribe", past = "prescribed", participle = "prescribed",
                    spanish = "Recetar", pronunciation = "/prɪˈskraɪb/", isIrregular = false,
                    exampleEnglish = "The doctor prescribed these antibiotics.",
                    exampleSpanish = "El doctor recetó estos antibióticos.",
                    category = "Medicina"
                ),
                Verb(
                    present = "diagnose", past = "diagnosed", participle = "diagnosed",
                    spanish = "Diagnosticar", pronunciation = "/ˌdaɪəɡˈnoʊz/", isIrregular = false,
                    exampleEnglish = "The doctor diagnosed the patient with flu.",
                    exampleSpanish = "El médico diagnosticó al paciente con gripe.",
                    category = "Medicina"
                ),
                Verb(
                    present = "treat", past = "treated", participle = "treated",
                    spanish = "Tratar / atender", pronunciation = "/triːt/", isIrregular = false,
                    exampleEnglish = "They treat patients with respiratory illnesses.",
                    exampleSpanish = "Ellos tratan a pacientes con enfermedades respiratorias.",
                    category = "Medicina"
                ),
                Verb(
                    present = "cure", past = "cured", participle = "cured",
                    spanish = "Curar", pronunciation = "/kjʊər/", isIrregular = false,
                    exampleEnglish = "This medicine will cure your headache.",
                    exampleSpanish = "Esta medicina curará tu dolor de cabeza.",
                    category = "Medicina"
                ),
                Verb(
                    present = "examine", past = "examined", participle = "examined",
                    spanish = "Examinar", pronunciation = "/ɪɡˈzæmɪn/", isIrregular = false,
                    exampleEnglish = "The pediatrician examined the baby carefully.",
                    exampleSpanish = "El pediatra examinó al bebé cuidadosamente.",
                    category = "Medicina"
                ),

                // --- Derecho ---
                Verb(
                    present = "defend", past = "defended", participle = "defended",
                    spanish = "Defender", pronunciation = "/dɪˈfɛnd/", isIrregular = false,
                    exampleEnglish = "A lawyer will defend your case in court.",
                    exampleSpanish = "Un abogado defenderá tu caso en el tribunal.",
                    category = "Derecho"
                ),
                Verb(
                    present = "sue", past = "sued", participle = "sued",
                    spanish = "Demandar / entablar pleito", pronunciation = "/suː/", isIrregular = false,
                    exampleEnglish = "He decided to sue the company for breach of contract.",
                    exampleSpanish = "Él decidió demandar a la empresa por incumplimiento de contrato.",
                    category = "Derecho"
                ),
                Verb(
                    present = "appeal", past = "appealed", participle = "appealed",
                    spanish = "Apelar", pronunciation = "/əˈpiːl/", isIrregular = false,
                    exampleEnglish = "The lawyer intends to appeal the verdict next week.",
                    exampleSpanish = "El abogado tiene la intención de apelar el veredicto la próxima semana.",
                    category = "Derecho"
                ),
                Verb(
                    present = "testify", past = "testified", participle = "testified",
                    spanish = "Testificar / declarar", pronunciation = "/ˈtɛstɪfaɪ/", isIrregular = false,
                    exampleEnglish = "The witness testified under oath.",
                    exampleSpanish = "El testigo testificó bajo juramento.",
                    category = "Derecho"
                ),
                Verb(
                    present = "prosecute", past = "prosecuted", participle = "prosecuted",
                    spanish = "Procesar / enjuiciar", pronunciation = "/ˈprɒsɪkjuːt/", isIrregular = false,
                    exampleEnglish = "The state will prosecute the trespassers.",
                    exampleSpanish = "El estado enjuiciará a los infractores.",
                    category = "Derecho"
                )
            )
            verbDao.insertVerbs(defaultVerbs)
        }
    }
}
