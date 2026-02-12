# Разворачивание нативного Android-проекта (Kotlin) в VS Code на macOS
(by DeepSeek)
## ▎1. Проверка обязательных компонентов

До начала работы необходимо убедиться в наличии следующих компонентов:

**1.1. Java Development Kit (JDK)**
```
java -version
```
Требуется JDK 11 или 17. Если JDK не установлен:
- Скачать с oracle.com или adoptium.net
- Установить .pkg-файл

**1.2. Android SDK**
```
echo $ANDROID_HOME
```
Стандартный путь: `~/Library/Android/sdk`

Если SDK не установлен:
- Установить Android Studio (developer.android.com/studio)
- После установки Android Studio SDK появится по указанному пути
- Android Studio далее не используется, нужен только SDK

**1.3. Принятие лицензий Android**
```
~/Library/Android/sdk/tools/bin/sdkmanager --licenses
```
Ввести `y` для всех запросов

---

## ▎2. Клонирование проекта

```
git clone [URL-репозитория]
cd [имя-проекта]
```

Структура нативного Android-проекта в корне должна содержать:
- `build.gradle` (файл проекта)
- `settings.gradle`
- папку `app/`

---

## ▎3. Настройка VS Code

**3.1. Установка расширений**

Открыть VS Code → вкладка Extensions (`⇧⌘X`) → установить:

- **Kotlin** — базовая поддержка языка
- **Android Development Tools** — интеграция с Android SDK
- **Java Extension Pack** — необходим для Gradle и сборки
- **Gradle for Java** — работа с задачами Gradle

**3.2. Настройка путей к SDK**

1. Открыть настройки VS Code (`⌘,`)
2. Перейти в раздел **Extensions → Android Development Tools**
3. В поле `Android › Sdk: Path` указать путь:
   ```
   /Users/[имя_пользователя]/Library/Android/sdk
   ```
   Или отредактировать `settings.json`:
   ```json
   {
     "android.sdkPath": "/Users/[имя_пользователя]/Library/Android/sdk"
   }
   ```

**3.3. Настройка JDK**

В `settings.json` добавить:
```json
{
  "java.configuration.runtimes": [
    {
      "name": "JavaSE-11",
      "path": "/Library/Java/JavaVirtualMachines/jdk-11.jdk/Contents/Home"
    }
  ],
  "java.home": "/Library/Java/JavaVirtualMachines/jdk-11.jdk/Contents/Home"
}
```
Путь к JDK зависит от версии и способа установки.

---

## ▎4. Подготовка эмулятора

**4.1. Создание виртуального устройства (AVD)**

Открыть терминал:

```
~/Library/Android/sdk/cmdline-tools/latest/bin/avdmanager create avd \
  -n pixel_4 \
  -k "system-images;android-30;google_apis;x86_64" \
  -d pixel_4
```

Если команда не найдена, уточнить путь к `cmdline-tools`:
```
find ~/Library/Android/sdk -name "avdmanager" -type f
```

**4.2. Запуск эмулятора**

```
~/Library/Android/sdk/emulator/emulator -avd pixel_4
```

Эмулятор запустится в отдельном окне. Не закрывать его в процессе работы.

**4.3. Альтернативный способ создания эмулятора**

- Однократно запустить Android Studio
- Открыть **Device Manager** → **Create Device**
- Создать виртуальное устройство через интерфейс
- После создания закрыть Android Studio
- Запускать эмулятор можно из терминала командой из п. 4.2

---

## ▎5. Сборка и запуск проекта

**5.1. Синхронизация Gradle**

Открыть терминал в корне проекта:

```
./gradlew build
```

Первая сборка занимает 5–15 минут. Gradle скачает зависимости, выполнит компиляцию.

Признак успеха: `BUILD SUCCESSFUL`

**5.2. Установка приложения на эмулятор**

```
./gradlew installDebug
```

Приложение будет установлено на запущенный эмулятор, но автоматически не запустится.

**5.3. Запуск приложения**

Найти package name в файле `app/build.gradle`:
```gradle
android {
    namespace "com.example.app"
}
```

Запустить приложение через ADB:
```
adb shell monkey -p com.example.app 1
```

**5.4. Полный цикл сборки и запуска**

```
./gradlew clean installDebug && adb shell monkey -p com.example.app 1
```

---

## ▎6. Запуск без терминала (через задачи VS Code)

1. Открыть палитру команд (`⇧⌘P`)
2. Выбрать **Tasks: Configure Task**
3. Выбрать **Create tasks.json file from template** → **Others**
4. Вставить конфигурацию:

```json
{
  "version": "2.0.0",
  "tasks": [
    {
      "label": "build and run",
      "type": "shell",
      "command": "./gradlew installDebug && adb shell monkey -p com.example.app 1",
      "group": {
        "kind": "build",
        "isDefault": true
      },
      "problemMatcher": []
    }
  ]
}
```

Запуск: **Terminal → Run Build Task** (`⇧⌘B`)

---

## ▎7. Проверка подключенных устройств

```
adb devices
```

Вывод:
```
List of devices attached
emulator-5554   device
```

Устройство присутствует — эмулятор подключен корректно.

---

## ▎8. Типовые проблемы

**8.1. Gradle sync failed / SDK not found**

Проверить наличие файла `local.properties` в корне проекта:

```
sdk.dir=/Users/[имя]/Library/Android/sdk
```

Если файл отсутствует — создать вручную.

**8.2. minSdkVersion несовместим с устройством**

В `app/build.gradle` проверить:
```gradle
defaultConfig {
    minSdkVersion 21
}
```
При необходимости увеличить версию.

**8.3. Недостаточно памяти при сборке**

В `gradle.properties` добавить:
```
org.gradle.jvmargs=-Xmx2048m
org.gradle.daemon=true
```

**8.4. ADB не видит эмулятор**

1. Перезапустить ADB-сервер:
   ```
   adb kill-server
   adb start-server
   ```
2. Перезапустить эмулятор

**8.5. Зависимости не загружаются**

Проверить подключение к интернету.
Очистить кэш Gradle:
```
rm -rf ~/.gradle/caches/
```

---

## ▎9. Просмотр логов

Через терминал:
```
adb logcat | grep [package-name]
```

Очистка логов:
```
adb logcat -c
```

---

## ▎Краткий чек-лист для первого запуска

1. Установлен JDK, Android SDK
2. Приняты лицензии
3. Установлены расширения в VS Code
4. Создан и запущен эмулятор
5. Склонирован проект, открыта его корневая папка
6. Выполнена сборка: `./gradlew build`
7. Установлено приложение: `./gradlew installDebug`
8. Приложение запущено через `adb shell monkey -p [package] 1`
