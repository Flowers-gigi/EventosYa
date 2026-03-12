service cloud.firestore {
  match /databases/{database}/documents {
    // Regla para la colección de eventos
    match /events/{event} {
      allow read, write: if request.auth != null;
    }
    
    // Regla para la colección de usuarios (necesaria para el perfil)
    match /users/{user} {
      allow read, write: if request.auth != null;
    }
  }
}