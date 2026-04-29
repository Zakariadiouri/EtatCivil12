# 🇲🇦 État Civil - Application Mobile Maroc

Application Android permettant aux citoyens marocains de demander des actes de naissance numériquement.

## Architecture

```
MVVM + Repository Pattern
├── UI Layer (Fragments + Activities)
├── ViewModel Layer (state management)
├── Repository Layer (data abstraction)
└── Data Layer (Firebase Firestore + Storage)
```

## Stack Technique

| Composant | Technologie |
|-----------|-------------|
| Langage | Kotlin |
| Architecture | MVVM + Repository |
| UI | XML + Material Design 3 |
| Base de données | Firebase Firestore |
| Auth | Firebase Authentication |
| Stockage | Firebase Storage |
| API | Retrofit + Gson |
| Images | Glide |
| OCR | Google ML Kit |
| Async | Kotlin Coroutines + Flow |
| Navigation | Jetpack Navigation Component |
| CI/CD | GitHub Actions + Fastlane |

## Structure du Projet

```
app/src/main/java/com/morocco/etatcivil/
├── EtatCivilApp.kt                    # Application class
├── model/
│   ├── Demande.kt                     # Modèle principal (acte de naissance)
│   ├── User.kt                        # Modèle utilisateur
│   └── Resource.kt                    # Wrapper générique Success/Error/Loading
├── repository/
│   ├── AuthRepository.kt              # Opérations Firebase Auth
│   └── DemandeRepository.kt          # CRUD Firestore + Storage upload
├── viewmodel/
│   ├── AuthViewModel.kt               # État auth (login/register)
│   ├── DemandeViewModel.kt            # Gestion des demandes citoyen
│   └── AdminViewModel.kt             # Panel administrateur
├── network/
│   ├── ApiService.kt                  # Interface Retrofit
│   └── RetrofitClient.kt              # Singleton OkHttp + Retrofit
├── adapters/
│   └── DemandeAdapter.kt             # RecyclerView ListAdapter avec DiffUtil
├── utils/
│   ├── OcrHelper.kt                   # ML Kit OCR + parsing CIN
│   ├── GlideHelper.kt                 # Chargement d'images
│   ├── DateUtils.kt                   # Formatage dates Firebase
│   ├── Extensions.kt                  # Extensions Kotlin/Android
│   └── ValidationUtils.kt            # Validation formulaires
└── ui/
    ├── auth/
    │   ├── AuthActivity.kt            # Host navigation auth
    │   ├── LoginFragment.kt           # Écran connexion
    │   └── RegisterFragment.kt        # Écran inscription
    ├── citizen/
    │   ├── MainActivity.kt            # Host navigation citoyen
    │   ├── DashboardFragment.kt       # Tableau de bord citoyen
    │   ├── RequestsListFragment.kt    # Liste des demandes (RecyclerView)
    │   ├── NewDemandeFragment.kt      # Formulaire + OCR CIN
    │   └── RequestDetailFragment.kt   # Détail demande citoyen
    └── admin/
        ├── AdminActivity.kt           # Host navigation admin
        ├── AdminDashboardFragment.kt  # Panel toutes demandes
        └── AdminDetailFragment.kt     # Traitement demande (valider/rejeter)
```

## Fonctionnalités

### Citoyen
- ✅ Inscription / Connexion / Déconnexion
- ✅ Tableau de bord avec statistiques
- ✅ Créer une demande d'acte de naissance
- ✅ Uploader une image CIN vers Firebase Storage
- ✅ Scanner CIN avec ML Kit OCR (extraction automatique)
- ✅ Suivi du statut en temps réel (Firestore listeners)
- ✅ Voir l'historique des demandes

### Admin
- ✅ Voir toutes les demandes (temps réel)
- ✅ Statistiques globales
- ✅ Changer le statut (en cours / validé / rejeté)
- ✅ Ajouter un commentaire administratif
- ✅ Voir l'image CIN du citoyen

## Setup Firebase

1. Créer un projet Firebase sur https://console.firebase.google.com
2. Ajouter l'app Android: `com.morocco.etatcivil`
3. Télécharger `google-services.json` → placer dans `app/`
4. Activer:
   - Authentication → Email/Password
   - Firestore Database
   - Storage
5. Déployer les règles:
   ```bash
   firebase deploy --only firestore:rules,storage
   ```
6. Créer un admin dans Firestore:
   ```
   users/{uid} → isAdmin: true
   ```

## Firestore Structure

```
demandes/
  {id}/
    nom: String
    prenom: String
    dateNaissance: String
    lieuNaissance: String
    nomPere: String
    nomMere: String
    copies: Number
    cinImage: String (URL Storage)
    cinNumber: String
    statut: "en_attente" | "en_cours" | "validee" | "rejetee"
    userId: String
    userEmail: String
    dateDemande: Timestamp
    dateTraitement: Timestamp
    commentaireAdmin: String

users/
  {uid}/
    uid: String
    email: String
    displayName: String
    phoneNumber: String
    isAdmin: Boolean
    createdAt: Timestamp
```

## Lancer le projet

```bash
# Clone
git clone https://github.com/yourorg/etatcivil-android.git
cd etatcivil-android

# Setup Firebase (voir section ci-dessus)

# Build debug
./gradlew assembleDebug

# Run tests
./gradlew test

# Fastlane
bundle install
bundle exec fastlane test
bundle exec fastlane build_debug
```

## GitHub Actions

Secrets requis dans les paramètres du dépôt:
- `GOOGLE_SERVICES_JSON` (base64 du fichier google-services.json)
- `KEYSTORE_BASE64` (base64 du keystore de signature)
- `KEY_ALIAS`, `KEY_PASSWORD`, `STORE_PASSWORD`

## Screens

| Screen | Description |
|--------|-------------|
| Login | Email + mot de passe, redirection admin/citoyen |
| Register | Création compte citoyen |
| Dashboard | Stats + actions rapides |
| New Request | Formulaire + upload CIN + OCR |
| My Requests | Liste RecyclerView + statuts |
| Request Detail | Vue lecture + commentaire admin |
| Admin Panel | Toutes demandes + stats |
| Admin Detail | Valider/Rejeter avec commentaire |

## Licence

Projet gouvernemental marocain — Usage interne uniquement.
