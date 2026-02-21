# Student Grades API

API REST Spring Boot pour gérer des étudiants, des cours et des notes, avec calcul de moyenne et top 10.

## Prérequis

- Java 17+
- MySQL (XAMPP) en cours d’exécution
- Maven (ou Maven Wrapper `mvnw.cmd`)

## Configuration base de données

1. Ouvrir phpMyAdmin.
2. Créer la base: `student_grades`.
3. Vérifier les identifiants MySQL (par défaut XAMPP):
   - utilisateur: `root`
   - mot de passe: vide

Le fichier `src/main/resources/application.properties` est déjà configuré pour cette base.

## Données de démarrage (seed)

Un jeu de données est fourni dans:

`src/main/resources/data.sql`

Il est chargé automatiquement au démarrage pour MySQL.

## Lancer l’application

```powershell
.\mvnw.cmd spring-boot:run
```

L’application démarre sur `http://localhost:8080`.

## Endpoints

### Students

- `POST /api/students`
- `GET /api/students` (pagination + tri: `?page=0&size=20&sort=lastName,asc`)
- `GET /api/students/{id}`
- `PUT /api/students/{id}`
- `DELETE /api/students/{id}`
- `GET /api/students/{id}/average`
- `GET /api/students/{id}/grades` (pagination + tri: `?page=0&size=20&sort=value,desc`)
- `GET /api/students/rankings`
- `GET /api/students/top10`

### Courses

- `POST /api/courses`
- `GET /api/courses` (pagination + tri: `?page=0&size=20&sort=code,asc`)
- `GET /api/courses/{id}`
- `GET /api/courses/{id}/stats`
- `PUT /api/courses/{id}`
- `DELETE /api/courses/{id}`

### Grades

- `POST /api/grades`
- `GET /api/grades` (pagination + tri)
- `GET /api/grades/student/{studentId}` (pagination + tri: `?page=0&size=20&sort=value,desc`)
- `PUT /api/grades/{id}`
- `DELETE /api/grades/{id}`

### Enrollments

- `POST /api/enrollments`
- `GET /api/enrollments/course/{courseId}`

### Registrations

- `POST /api/registrations`

### Stats

- `GET /api/stats/overview`
- `GET /api/stats/gender`

### Admin

- `POST /api/admin/seed` (recharge data.sql sans suppression)

### Exports

- `GET /api/exports/students.xlsx`
- `GET /api/exports/courses-students.xlsx`
- `GET /api/exports/enrollments.xlsx`
- `GET /api/exports/bulletin/{studentId}.pdf`
- `GET /api/exports/all.zip`

## Exemples de payloads

### Créer un étudiant

`POST /api/students`
```json
{
  "firstName": "Aya",
  "lastName": "Benali",
  "email": "aya@school.com",
  "gender": "FEMALE",
  "nationality": "Maroc",
  "courseIds": [1, 2]
}
```

### Créer un cours

`POST /api/courses`
```json
{
  "name": "Math",
  "code": "MATH101"
}
```

### Créer une note

`POST /api/grades`
```json
{
  "value": 17.5,
  "studentId": 1,
  "courseId": 1
}
```

### Lire la moyenne d’un étudiant

`GET /api/students/1/average`

### Lire le top 10

`GET /api/students/top10`

## Réponses d’erreur

Les erreurs sont renvoyées au format JSON avec un message clair.

## Validation (extraits)

- `firstName` et `lastName`: 2 à 50 caractères
- `email`: format valide, max 100 caractères
- `course.name`: 2 à 100 caractères
- `course.code`: 2 à 20 caractères

## Pagination (format de réponse)

Les endpoints paginés renvoient un objet avec:

- `content`: liste des éléments
- `totalElements`: total
- `totalPages`: pages
- `number`: page courante

## Swagger (OpenAPI)

Documentation interactive:

- `http://localhost:8080/swagger-ui/index.html`

### Exemple: ressource introuvable

```json
{
  "timestamp": "2026-02-21T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Student not found: 999",
  "path": "/api/students/999"
}
```

### Exemple: règle métier (unicité)

```json
{
  "timestamp": "2026-02-21T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Email already used: aya@school.com",
  "path": "/api/students"
}
```

## Tests

Les tests d’intégration utilisent H2 (base en mémoire).

```powershell
.\mvnw.cmd test
```

## Postman

Une collection prête à importer est disponible ici:

`postman/Student-Grades-API.postman_collection.json`

