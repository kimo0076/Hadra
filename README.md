# Hadre — Production Chat App MVP
### Package: `com.whidpdonk.hadre`

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────┐
│                 PRESENTATION LAYER                  │
│  Splash · Login · SignUp · ChatList · Conversation  │
│        NewChat · Profile · Settings                 │
│         (Jetpack Compose + ViewModels)              │
└────────────────────┬────────────────────────────────┘
                     │ StateFlow / collectAsState
┌────────────────────▼────────────────────────────────┐
│                  DOMAIN LAYER                       │
│   AuthRepository · ChatRepository · UserRepository  │
└──────────┬──────────────────────────┬───────────────┘
           │                          │
┌──────────▼──────────┐   ┌───────────▼──────────────┐
│   LOCAL (Room DB)   │   │   REMOTE (Firebase)       │
│                     │◄──┤                           │
│  messages           │   │  Firestore (realtime)     │
│  conversations      │   │  Firebase Auth            │
│  users              │   │  Firebase Messaging (FCM) │
└─────────────────────┘   └──────────────────────────┘
                                      │
                           ┌──────────▼──────────┐
                           │   Cloudinary CDN     │
                           │  (images + videos)   │
                           └─────────────────────┘
```

---

## Firestore Data Model

```
users/
  {uid}/
    uid, name, email, photoUrl, status,
    presence (ONLINE|AWAY|OFFLINE), lastSeen, fcmToken

conversations/
  {uid1_uid2}/                   ← sorted UIDs joined by "_"
    participants: [uid1, uid2]
    participantNames: {uid1: "Ali", uid2: "Sara"}
    participantPhotos: {uid1: "...", uid2: "..."}
    lastMessage: { text, senderId, mediaType, timestamp }
    unreadCount: { uid1: 0, uid2: 3 }
    updatedAt, createdAt

  {conversationId}/messages/
    {messageId}/
      id, localId, conversationId, senderId,
      text, mediaUrl, mediaType, mediaThumbnailUrl,
      replyToMessageId, replyToText,
      status (SENDING|SENT|DELIVERED|READ),
      timestamp, isDeleted
```

---

## Data Flow — Sending a Message

```
User types & sends
      │
      ▼
[Room] Insert locally (SENDING status) ← Instant UI update
      │
      ▼
[Cloudinary] Upload media if any ← background
      │
      ▼
[Firestore] Write message doc + update conversation
      │
      ▼
[Room] Update local record with Firestore ID + SENT status
      │
      ▼
[FCM] Cloud Function triggers push to recipient(s)
      │
      ▼
[Recipient's Room] Firestore listener → Room → Flow → UI
```

---

## File Structure

```
app/src/main/java/com/whidpdonk/hadre/
├── HadreApplication.kt
├── MainActivity.kt
├── data/
│   ├── local/
│   │   ├── HadreDatabase.kt
│   │   ├── dao/Daos.kt          (MessageDao, ConversationDao, UserDao)
│   │   └── entity/Entities.kt   (MessageEntity, ConversationEntity, UserEntity)
│   ├── model/
│   │   └── Models.kt            (User, Message, Conversation, enums)
│   ├── remote/
│   │   ├── FirestoreService.kt
│   │   └── CloudinaryService.kt
│   └── repository/
│       ├── AuthRepository.kt
│       ├── ChatRepository.kt
│       └── UserRepository.kt
├── di/
│   └── AppModule.kt
├── presentation/
│   ├── navigation/
│   │   ├── Screen.kt
│   │   └── HadreNavGraph.kt
│   ├── theme/
│   │   ├── Color.kt
│   │   ├── Theme.kt
│   │   └── Type.kt
│   ├── components/
│   │   ├── CommonComponents.kt  (CircularAvatar, HadreTopBar, GlassCard,
│   │   │                         HadreTextField, PrimaryButton, LoadingOverlay)
│   │   ├── MessageBubble.kt
│   │   └── ConversationItem.kt
│   └── screens/
│       ├── splash/SplashScreen.kt
│       ├── auth/
│       │   ├── AuthViewModel.kt
│       │   └── AuthScreens.kt   (LoginScreen + SignUpScreen)
│       ├── chatlist/
│       │   ├── ChatListViewModel.kt
│       │   └── ChatListScreen.kt
│       ├── conversation/
│       │   ├── ConversationViewModel.kt
│       │   └── ConversationScreen.kt
│       ├── newchat/
│       │   └── NewChatScreen.kt (ViewModel + Screen)
│       ├── profile/
│       │   └── ProfileScreen.kt (ViewModel + Screen)
│       └── settings/
│           └── SettingsScreen.kt (ViewModel + Screen)
└── service/
    └── HadreFCMService.kt
```

---

## Setup Checklist

### 1. Firebase
```
1. Create project at console.firebase.google.com
2. Add Android app (package: com.whidpdonk.hadre)
3. Download google-services.json → app/
4. Enable: Authentication (Email/Password), Firestore, Cloud Messaging
5. Set Firestore rules (see below)
```

### 2. Cloudinary
```
1. Sign up at cloudinary.com
2. In app/build.gradle replace:
   CLOUDINARY_CLOUD_NAME = "your_cloud_name"
   CLOUDINARY_API_KEY    = "your_api_key"
   CLOUDINARY_API_SECRET = "your_api_secret"
```

### 3. Firestore Security Rules
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    // Users: readable by all authenticated, writable by owner
    match /users/{uid} {
      allow read:  if request.auth != null;
      allow write: if request.auth.uid == uid;
    }

    // Conversations: only participants can read/write
    match /conversations/{convId} {
      allow read, write: if request.auth.uid in resource.data.participants;
      allow create: if request.auth.uid in request.resource.data.participants;

      match /messages/{msgId} {
        allow read:   if request.auth.uid in
                         get(/databases/$(database)/documents/conversations/$(convId)).data.participants;
        allow create: if request.auth.uid == request.resource.data.senderId;
        allow update: if request.auth.uid in
                         get(/databases/$(database)/documents/conversations/$(convId)).data.participants;
      }
    }
  }
}
```

### 4. FCM Cloud Function (optional but recommended)
```javascript
// functions/index.js
exports.onNewMessage = functions.firestore
  .document('conversations/{convId}/messages/{msgId}')
  .onCreate(async (snap, context) => {
    const msg  = snap.data();
    const conv = await admin.firestore()
      .doc(`conversations/${context.params.convId}`).get();
    const recipients = conv.data().participants
      .filter(uid => uid !== msg.senderId);

    for (const uid of recipients) {
      const user = await admin.firestore().doc(`users/${uid}`).get();
      const token = user.data().fcmToken;
      if (token) {
        await admin.messaging().send({
          token,
          data: {
            conversationId: context.params.convId,
            senderId: msg.senderId,
            text: msg.text
          },
          notification: {
            title: conv.data().participantNames[msg.senderId],
            body: msg.text || '[Media]'
          }
        });
      }
    }
  });
```

---

## Color Palette

| Token             | Hex       | Use                        |
|-------------------|-----------|----------------------------|
| BackgroundBase    | #0D0F1F   | Main background            |
| SurfaceCard       | #131628   | Cards, inputs              |
| SurfaceElevated   | #1A1D35   | Bottom bar, top bar        |
| PurplePrimary     | #7B5EA7   | CTA buttons, active states |
| BlueAccent        | #4B7BE8   | Secondary actions, sent    |
| PurpleLight       | #9D6FE8   | Links, highlights          |
| OnlineGreen       | #3DDC84   | Online indicator           |
| TextPrimary       | #F0F0F8   | Body text                  |
| TextSecondary     | #8B8BAE   | Hints, subtitles           |

---

## Key Design Decisions

**Offline-First:** Room is the single source of truth. UI always reads from Room.
Firestore pushes sync Room via real-time listeners running in the repository scope.

**Optimistic UI:** Text messages appear instantly with SENDING status.
Status updates to SENT once Firestore confirms, DELIVERED/READ via conversation metadata.

**Media Handling:** Media is picked locally, inserted into Room with `pendingUpload=true`,
uploaded to Cloudinary in background, then URL is stored back in Room and synced to Firestore.

**Conversation ID:** Deterministic — `sorted([uid1, uid2]).join("_")` —
so both users always reference the same document without a lookup.
