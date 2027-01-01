<!-- Final build trigger after module category cleanup -->
# NIGHTSHADE

Клієнтський Fabric-мод для Minecraft Java Edition 1.21.11. Інтерфейс і документація українською, оформлення — графітове з фіолетовим акцентом.

## Реалізовано

- Fabric entrypoint, Java 21 і Gradle-проєкт на офіційних Mojang mappings для Minecraft 1.21.11.
- Реєстр модулів із категоріями, незалежним життєвим циклом та обробкою помилок під час tick.
- ClickGUI відкривається Right Shift та має оновлений графітово-фіолетовий інтерфейс із категоріями Рендер, Гравець, Світ і Профілі, картками модулів та панеллю параметрів.
- JSON-конфігурація зберігає стани модулів і keybinds, позицію GUI та прозорість.
- Combat і Movement вилучені з реєстру та інтерфейсу першого релізу.

## Збірка

Потрібні JDK 21 і Gradle 9.2.1 або сумісний Gradle.

```sh
./gradlew clean build
```

У PowerShell: `.gradlew.bat clean build`.

JAR з'явиться в `build/libs/`. Для запуску потрібні Fabric Loader і Fabric API для Minecraft 1.21.11.

## Стан і обмеження

Це початковий візуальний зріз. Категорії Render і Player містять зареєстровані модулі; World наразі підготовлена в інтерфейсі, але ще не має реалізованих модулів. Ігрове тестування окремо від CI ще не виконувалося.

Minecraft є торговельною маркою Mojang Studios. NIGHTSHADE — незалежний проєкт.
