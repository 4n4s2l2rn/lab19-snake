# LAB 19 — Snake Game Android

> TP Développement Mobile — ENSA Marrakech

## Présentation

Implémentation du jeu Snake classique sur Android avec Canvas et SurfaceView.

## Structure

```
Lab19-Snake/
├── app/src/main/
│   ├── java/com/example/snake/
│   │   ├── MainActivity.java
│   │   ├── SnakeGame.java
│   │   └── SnakeView.java
│   ├── res/layout/activity_main.xml
│   ├── res/values/strings.xml
│   └── AndroidManifest.xml
├── build.gradle
└── settings.gradle
```

## Lancer le projet

1. Ouvrir dans Android Studio
2. Sync Gradle
3. Run sur émulateur ou device

## Contrôles

- Swipe haut / bas / gauche / droite pour diriger le serpent
- Le serpent grandit en mangeant la nourriture
- Game over si collision avec un mur ou soi-même
