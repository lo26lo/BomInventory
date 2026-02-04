# BomInventory 📦

Application Android + Serveur Web pour la gestion d'inventaire de composants électroniques.

## 🎯 Objectif

Inventorier tous les composants électroniques achetés avec traçabilité complète (quantité, date d'achat, projet associé, fournisseur, etc.).

## 🏗️ Architecture

```
┌─────────────────────┐         ┌─────────────────────┐
│   Application       │  Sync   │   Serveur Web       │
│     Android         │◄───────►│    (Docker)         │
│   (Mode Offline)    │  REST   │   (Mode Complet)    │
└─────────────────────┘         └─────────────────────┘
         │                               │
         ▼                               ▼
   SQLite Local                    PostgreSQL
```

### Composants principaux

| Composant | Technologie | Description |
|-----------|-------------|-------------|
| App Android | Kotlin + Jetpack Compose | Application mobile autonome |
| Backend API | FastAPI (Python) ou Spring Boot (Kotlin) | API REST + Logique métier |
| Base de données locale | SQLite + Room | Stockage offline Android |
| Base de données serveur | PostgreSQL | Stockage centralisé |
| Conteneurisation | Docker + Docker Compose | Déploiement simplifié |
| OCR/Scanner | ML Kit (Google) | Lecture étiquettes/codes-barres |

## 📥 Méthodes d'ajout de composants

### 1. Import PDF
- Parse les factures/listes de commandes PDF
- Extraction automatique via PDFBox ou Apache Tika
- Support des formats: Digikey, Mouser, LCSC, AliExpress

### 2. Import CSV
- Import manuel de fichiers CSV
- Mapping de colonnes configurable
- Templates pré-configurés par fournisseur

### 3. Scanner Caméra
- **Code-barres/QR Code**: Lecture directe du code produit
- **OCR (Reconnaissance de texte)**: Lecture des étiquettes composants
- **Reconnaissance de composants**: Identification visuelle (IA optionnelle)

### 4. Saisie manuelle
- Formulaire de saisie complète
- Auto-complétion basée sur l'historique
- Recherche dans les APIs fournisseurs

## 🏪 Fournisseurs supportés

| Fournisseur | Import PDF | Import CSV | API Catalogue |
|-------------|------------|------------|---------------|
| Digikey | ✅ | ✅ | ✅ (API officielle) |
| Mouser | ✅ | ✅ | ✅ (API officielle) |
| LCSC | ✅ | ✅ | ⚠️ (Scraping) |
| AliExpress | ✅ | ✅ | ⚠️ (Scraping) |

## 📊 Données inventoriées

### Composant
```
- ID unique
- Référence fabricant (MPN)
- Référence fournisseur (SKU)
- Description
- Catégorie (Résistance, Condensateur, IC, etc.)
- Valeur (ex: 10kΩ, 100µF)
- Boîtier/Package (0603, 0805, SOIC-8, etc.)
- Quantité en stock
- Quantité minimum (alerte)
- Emplacement stockage (tiroir, boîte, etc.)
- Datasheet URL
- Image
- Notes
```

### Achat
```
- ID unique
- Date d'achat
- Fournisseur
- Numéro de commande
- Prix unitaire
- Quantité achetée
- Frais de port (répartis)
- Projet associé
- Lien vers facture/PDF
```

### Projet
```
- ID unique
- Nom du projet
- Description
- Date de création
- Statut (En cours, Terminé, En pause)
- Budget estimé
- Liste des composants associés
```

## 🔄 Synchronisation

### Stratégie de synchronisation
1. **Mode Offline-First**: L'app fonctionne sans connexion
2. **Sync bidirectionnelle**: Modifications des deux côtés
3. **Gestion des conflits**: Last-write-wins ou merge manuel
4. **Delta sync**: Seules les modifications sont transférées

### États de synchronisation
- 🟢 Synchronisé
- 🟡 En attente de sync
- 🔴 Conflit à résoudre

## 💡 Idées additionnelles

### Fonctionnalités avancées
1. **Alertes de stock bas** - Notification quand stock < minimum
2. **Calcul BOM automatique** - Import schéma KiCad/Eagle → liste composants
3. **Historique des prix** - Suivi de l'évolution des prix par composant
4. **Statistiques** - Dépenses par projet, par fournisseur, par période
5. **Export BOM** - Génération de listes pour commande
6. **Partage d'inventaire** - Multi-utilisateurs sur le serveur
7. **Intégration KiCad** - Plugin pour vérifier stock depuis KiCad
8. **Étiquettes imprimables** - Génération d'étiquettes pour rangement
9. **Recherche intelligente** - "condensateur 100µF 25V" → résultats filtrés
10. **Mode sombre** - UI adaptative

### Intégrations possibles
- **Octopart API** - Recherche cross-référence composants
- **LCSC/JLC PCB** - Vérification disponibilité pour assemblage
- **Notion/Trello** - Sync projets
- **Home Assistant** - Domotique inventaire

## 📅 Plan de développement

### Phase 1: Fondations (2-3 semaines)
- [ ] Setup projet Android (Kotlin + Jetpack Compose)
- [ ] Setup projet Backend (FastAPI + PostgreSQL)
- [ ] Modèle de données (Composant, Achat, Projet)
- [ ] Base de données locale (Room)
- [ ] CRUD basique composants
- [ ] Interface liste/détail composants
- [ ] Docker Compose pour le backend

### Phase 2: Import de données (2-3 semaines)
- [ ] Import CSV avec mapping colonnes
- [ ] Templates CSV par fournisseur
- [ ] Parser PDF basique (extraction texte)
- [ ] Parser spécifique Digikey
- [ ] Parser spécifique Mouser
- [ ] Parser spécifique LCSC

### Phase 3: Scanner & OCR (2-3 semaines)
- [ ] Intégration ML Kit (code-barres)
- [ ] Lecture QR codes
- [ ] OCR pour étiquettes texte
- [ ] Interface caméra intuitive
- [ ] Historique des scans

### Phase 4: Synchronisation (2-3 semaines)
- [ ] API REST complète (backend)
- [ ] Client HTTP (Android)
- [ ] Logique de synchronisation
- [ ] Gestion des conflits
- [ ] Indicateurs de statut sync

### Phase 5: Fonctionnalités avancées (3-4 semaines)
- [ ] Gestion des projets
- [ ] Statistiques et graphiques
- [ ] Alertes stock bas
- [ ] Recherche avancée
- [ ] Export BOM
- [ ] Interface web (optionnel)

### Phase 6: Polish & Release (1-2 semaines)
- [ ] Tests unitaires et d'intégration
- [ ] Optimisation performances
- [ ] Documentation utilisateur
- [ ] Publication Play Store (optionnel)

## 🛠️ Stack technique recommandée

### Android
```kotlin
// build.gradle.kts (app)
dependencies {
    // UI
    implementation("androidx.compose.material3:material3")
    implementation("androidx.navigation:navigation-compose")
    
    // Database
    implementation("androidx.room:room-runtime")
    implementation("androidx.room:room-ktx")
    
    // Network
    implementation("com.squareup.retrofit2:retrofit")
    implementation("com.squareup.okhttp3:okhttp")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json")
    
    // Camera & ML
    implementation("androidx.camera:camera-camera2")
    implementation("com.google.mlkit:barcode-scanning")
    implementation("com.google.mlkit:text-recognition")
    
    // DI
    implementation("io.insert-koin:koin-android")
    
    // PDF
    implementation("com.tom-roush:pdfbox-android")
}
```

### Backend (FastAPI)
```python
# requirements.txt
fastapi>=0.100.0
uvicorn[standard]>=0.23.0
sqlalchemy>=2.0.0
psycopg2-binary>=2.9.0
pydantic>=2.0.0
python-multipart>=0.0.6
pdfplumber>=0.10.0
python-jose[cryptography]>=3.3.0
passlib[bcrypt]>=1.7.0
```

### Docker
```yaml
# docker-compose.yml
version: '3.8'
services:
  api:
    build: ./backend
    ports:
      - "8000:8000"
    depends_on:
      - db
    environment:
      - DATABASE_URL=postgresql://user:pass@db:5432/bominventory
      
  db:
    image: postgres:15-alpine
    volumes:
      - postgres_data:/var/lib/postgresql/data
    environment:
      - POSTGRES_USER=user
      - POSTGRES_PASSWORD=pass
      - POSTGRES_DB=bominventory

volumes:
  postgres_data:
```

## 📁 Structure du projet

```
BomInventory/
├── android/                    # Application Android
│   ├── app/
│   │   ├── src/main/
│   │   │   ├── java/com/bominventory/
│   │   │   │   ├── data/           # Room, Repository
│   │   │   │   ├── domain/         # Use cases, Models
│   │   │   │   ├── ui/             # Compose screens
│   │   │   │   ├── scanner/        # Camera & OCR
│   │   │   │   ├── import/         # CSV/PDF parsers
│   │   │   │   └── sync/           # Synchronization
│   │   │   └── res/
│   │   └── build.gradle.kts
│   └── build.gradle.kts
│
├── backend/                    # Serveur API
│   ├── app/
│   │   ├── api/                # Routes FastAPI
│   │   ├── models/             # SQLAlchemy models
│   │   ├── schemas/            # Pydantic schemas
│   │   ├── services/           # Business logic
│   │   └── main.py
│   ├── Dockerfile
│   └── requirements.txt
│
├── docker-compose.yml
└── README.md
```

## 🚀 Démarrage rapide

### Prérequis
- Android Studio Hedgehog ou supérieur
- Docker & Docker Compose
- Python 3.11+ (pour développement backend local)

### Lancer le backend
```bash
cd backend
docker-compose up -d
```

### Lancer l'app Android
1. Ouvrir le dossier `android/` dans Android Studio
2. Synchroniser Gradle
3. Lancer sur émulateur ou appareil

## 📝 License

MIT License - Voir [LICENSE](LICENSE)

## 👤 Auteur

Projet personnel de gestion d'inventaire électronique.

---

*Ce README sera mis à jour au fur et à mesure du développement.*
