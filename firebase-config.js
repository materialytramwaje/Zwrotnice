/* Konfiguracja Firebase dla aplikacji Zwrotnice (plan Spark – darmowy).
 *
 * Jak uzyskać dane (szczegóły w README.md):
 *   1. https://console.firebase.google.com → Dodaj projekt (np. "zwrotnice").
 *   2. W projekcie: Dodaj aplikację → WWW (</>) → nazwa np. "Zwrotnice" → Zarejestruj.
 *   3. Skopiuj obiekt firebaseConfig i wklej go poniżej zamiast null.
 *   4. W konsoli włącz: Authentication → Sign-in method → Google,
 *      oraz Firestore Database → Utwórz bazę danych (tryb produkcyjny).
 *   5. Firestore Database → Rules → wklej zawartość firestore.rules → Opublikuj.
 *   6. Authentication → Settings → Authorized domains → dodaj materialytramwaje.github.io
 *
 * Klucz apiKey nie jest tajny – może być w repozytorium publicznym.
 */

window.FIREBASE_CONFIG = null;

/*
window.FIREBASE_CONFIG = {
  apiKey: "AIzaSy...",
  authDomain: "zwrotnice-xxxxx.firebaseapp.com",
  projectId: "zwrotnice-xxxxx",
  storageBucket: "zwrotnice-xxxxx.firebasestorage.app",
  messagingSenderId: "123456789012",
  appId: "1:123456789012:web:abcdef1234567890"
};
*/

// true tylko do testów na emulatorach Firebase (localhost:9099 i localhost:8080).
window.FIREBASE_EMULATORY = false;
