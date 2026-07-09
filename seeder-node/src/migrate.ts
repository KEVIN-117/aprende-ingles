import * as admin from 'firebase-admin';
import * as path from 'path';
import * as fs from 'fs';
import dotenv from 'dotenv';

// Load environment variables
dotenv.config();

const credPath = process.env.GOOGLE_APPLICATION_CREDENTIALS || 'firebase-key.json';
const resolvedPath = path.isAbsolute(credPath) ? credPath : path.resolve(__dirname, '..', credPath);

if (!fs.existsSync(resolvedPath)) {
  console.error('\x1b[31m%s\x1b[0m', `Error: Firebase private key JSON file not found at: ${resolvedPath}`);
  process.exit(1);
}

// Initialize Firebase Admin SDK
admin.initializeApp({
  credential: admin.credential.cert(resolvedPath),
});

const db = admin.firestore();

// Specialized verbs to add for category support
const specializedVerbs = [
  // General (if any new ones are needed, but we keep existing ones)
  // Software Engineering
  {
    present: 'compile',
    past: 'compiled',
    participle: 'compiled',
    spanish: 'compilar',
    pronunciation: '/kəmˈpaɪl/',
    isIrregular: false,
    exampleEnglish: 'You must compile the code before running it.',
    exampleSpanish: 'Debes compilar el código antes de ejecutarlo.',
    category: 'Ingeniería de Software',
  },
  {
    present: 'debug',
    past: 'debugged',
    participle: 'debugged',
    spanish: 'depurar / buscar errores',
    pronunciation: '/diːˈbʌɡ/',
    isIrregular: false,
    exampleEnglish: 'I spent two hours trying to debug this function.',
    exampleSpanish: 'Pasé dos horas intentando depurar esta función.',
    category: 'Ingeniería de Software',
  },
  {
    present: 'deploy',
    past: 'deployed',
    participle: 'deployed',
    spanish: 'desplegar / poner en producción',
    pronunciation: '/dɪˈplɔɪ/',
    isIrregular: false,
    exampleEnglish: 'We deploy the application to the cloud every Friday.',
    exampleSpanish: 'Desplegamos la aplicación en la nube cada viernes.',
    category: 'Ingeniería de Software',
  },
  {
    present: 'run',
    past: 'ran',
    participle: 'run',
    spanish: 'ejecutar / correr',
    pronunciation: '/rʌn/',
    isIrregular: true,
    exampleEnglish: 'Run the script to start the server.',
    exampleSpanish: 'Ejecuta el script para iniciar el servidor.',
    category: 'Ingeniería de Software',
  },
  {
    present: 'integrate',
    past: 'integrated',
    participle: 'integrated',
    spanish: 'integrar',
    pronunciation: '/ˈɪntɪɡreɪt/',
    isIrregular: false,
    exampleEnglish: 'We need to integrate the database with the new API.',
    exampleSpanish: 'Necesitamos integrar la base de datos con la nueva API.',
    category: 'Ingeniería de Software',
  },
  // Medicine
  {
    present: 'diagnose',
    past: 'diagnosed',
    participle: 'diagnosed',
    spanish: 'diagnosticar',
    pronunciation: '/ˌdaɪəɡˈnoʊz/',
    isIrregular: false,
    exampleEnglish: 'The doctor diagnosed the patient with flu.',
    exampleSpanish: 'El médico diagnosticó al paciente con gripe.',
    category: 'Medicina',
  },
  {
    present: 'prescribe',
    past: 'prescribed',
    participle: 'prescribed',
    spanish: 'recetar',
    pronunciation: '/prɪˈskraɪb/',
    isIrregular: false,
    exampleEnglish: 'She prescribed a low dose of aspirin.',
    exampleSpanish: 'Ella recetó una dosis baja de aspirina.',
    category: 'Medicina',
  },
  {
    present: 'treat',
    past: 'treated',
    participle: 'treated',
    spanish: 'tratar / atender',
    pronunciation: '/triːt/',
    isIrregular: false,
    exampleEnglish: 'They treat patients with respiratory illnesses.',
    exampleSpanish: 'Ellos tratan a pacientes con enfermedades respiratorias.',
    category: 'Medicina',
  },
  {
    present: 'cure',
    past: 'cured',
    participle: 'cured',
    spanish: 'curar',
    pronunciation: '/kjʊər/',
    isIrregular: false,
    exampleEnglish: 'This medicine will cure your headache.',
    exampleSpanish: 'Esta medicina curará tu dolor de cabeza.',
    category: 'Medicina',
  },
  {
    present: 'examine',
    past: 'examined',
    participle: 'examined',
    spanish: 'examinar',
    pronunciation: '/ɪɡˈzæmɪn/',
    isIrregular: false,
    exampleEnglish: 'The pediatrician examined the baby carefully.',
    exampleSpanish: 'El pediatra examinó al bebé cuidadosamente.',
    category: 'Medicina',
  },
  // Law
  {
    present: 'sue',
    past: 'sued',
    participle: 'sued',
    spanish: 'demandar / entablar pleito',
    pronunciation: '/suː/',
    isIrregular: false,
    exampleEnglish: 'He decided to sue the company for breach of contract.',
    exampleSpanish: 'Él decidió demandar a la empresa por incumplimiento de contrato.',
    category: 'Derecho',
  },
  {
    present: 'appeal',
    past: 'appealed',
    participle: 'appealed',
    spanish: 'apelar',
    pronunciation: '/əˈpiːl/',
    isIrregular: false,
    exampleEnglish: 'The lawyer intends to appeal the verdict next week.',
    exampleSpanish: 'El abogado tiene la intención de apelar el veredicto la próxima semana.',
    category: 'Derecho',
  },
  {
    present: 'defend',
    past: 'defended',
    participle: 'defended',
    spanish: 'defender',
    pronunciation: '/dɪˈfɛnd/',
    isIrregular: false,
    exampleEnglish: 'She will defend her client in court.',
    exampleSpanish: 'Ella defenderá a su cliente en el tribunal.',
    category: 'Derecho',
  },
  {
    present: 'testify',
    past: 'testified',
    participle: 'testified',
    spanish: 'testificar / declarar',
    pronunciation: '/ˈtɛstɪfaɪ/',
    isIrregular: false,
    exampleEnglish: 'The witness testified under oath.',
    exampleSpanish: 'El testigo testificó bajo juramento.',
    category: 'Derecho',
  },
  {
    present: 'prosecute',
    past: 'prosecuted',
    participle: 'prosecuted',
    spanish: 'procesar / enjuiciar',
    pronunciation: '/ˈprɒsɪkjuːt/',
    isIrregular: false,
    exampleEnglish: 'The state will prosecute the trespassers.',
    exampleSpanish: 'El estado enjuiciará a los infractores.',
    category: 'Derecho',
  },
];

async function migrate() {
  try {
    console.log('Starting migration to verbs-only schema...');

    // 1. Fetch all words from the "words" collection
    console.log('Fetching words from "words" collection...');
    const wordsSnapshot = await db.collection('words').get();
    console.log(`Found ${wordsSnapshot.size} word documents.`);

    const verbBatch = db.batch();
    let migratedCount = 0;

    // Check if the word "succeed" (or others) exists and migrate it
    wordsSnapshot.forEach((doc) => {
      const data = doc.data();
      const englishWord = (data.english || '').toLowerCase().trim();

      if (englishWord === 'succeed') {
        const docRef = db.collection('verbs').doc('succeed');
        verbBatch.set(docRef, {
          present: 'succeed',
          past: 'succeeded',
          participle: 'succeeded',
          spanish: 'tener éxito',
          pronunciation: '/səkˈsiːd/',
          isIrregular: false,
          exampleEnglish: data.exampleEnglish || 'With constant practice, you will succeed.',
          exampleSpanish: data.exampleSpanish || 'Con práctica constante, tendrás éxito.',
          category: 'General',
        });
        migratedCount++;
        console.log('Migrated "succeed" from words to verbs.');
      }
    });

    // 2. Add specialized verbs for Software, Medicine, and Law
    console.log('Adding specialized verbs for categories...');
    specializedVerbs.forEach((verb) => {
      const docRef = db.collection('verbs').doc(verb.present);
      verbBatch.set(docRef, verb);
      migratedCount++;
    });

    if (migratedCount > 0) {
      await verbBatch.commit();
      console.log(`Successfully committed ${migratedCount} new/migrated verbs.`);
    }

    // 3. Delete all documents in "words" collection
    if (wordsSnapshot.size > 0) {
      console.log('Deleting "words" collection documents...');
      const deleteBatch = db.batch();
      wordsSnapshot.forEach((doc) => {
        deleteBatch.delete(doc.ref);
      });
      await deleteBatch.commit();
      console.log('All documents in "words" collection deleted successfully.');
    }

    console.log('\x1b[32m%s\x1b[0m', 'Migration completed successfully! 🎉');
  } catch (error) {
    console.error('\x1b[31m%s\x1b[0m', 'Migration failed with error:', error);
  } finally {
    process.exit();
  }
}

migrate();
