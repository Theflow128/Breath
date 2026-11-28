<div align="center">

<img src="docs/logo.png" alt="Breath app logo" width="192" height="192" />

# Breath — Interval Breathing Timer

![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Room-2.7.0-00897B)
![License](https://img.shields.io/badge/License-MIT-blue)

</div>

<details>
<summary><b>🇬🇧 English — Expand to read</b></summary>

## Overview

**Breath** is a minimalist, offline-first Android app for guided interval breathing practices. It combines a smooth animated breathing guide, real-time procedural audio and haptic cues, customizable presets stored locally, and reliable background execution via a Foreground Service.

## Key Features

- **Flexible Phase Timing**: Configure Inhale (1–30s), Inhale Hold (0–30s), Exhale (1–30s), Exhale Hold (0–30s), and session length (no limit or 1–120 min).
- **Custom Presets**: Create, edit, reorder, and delete breathing patterns stored locally in Room Database.
- **Procedural Audio & Haptics**: Assign distinct synthesized sounds per phase with master volume control, plus adjustable vibration intensity and pulse duration.
- **Background Execution**: Powered by a `specialUse` Foreground Service with `PARTIAL_WAKE_LOCK` and lock-screen notification controls (Pause, Resume, Finish).
- **In-App Language Switcher**: Switch instantly between English and Russian in Settings.

## Built-in Presets & Audio Cues

### Built-in Presets

| Preset | Inhale | Hold | Exhale | Hold (Exhale) | Default Duration |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **Box Breathing** | 4s | 4s | 4s | 4s | 5 min |
| **Relaxation** | 4s | 7s | 8s | 0s | 5 min |
| **Calming** | 4s | 0s | 6s | 0s | 10 min |
| **Coherent** | 5s | 0s | 5s | 0s | 10 min |
| **Energizing** | 4s | 2s | 2s | 0s | 3 min |

### Synthesized Audio Cues

| Sound | Character | Duration |
| :--- | :--- | :---: |
| **Click (Metronome)** | Short wooden knock | 40 ms |
| **Bell** | Clear chime crystal | 200 ms |
| **Water Drop** | Soft splash drop | 55 ms |
| **Marimba** | Warm melodic chord | 130 ms |
| **Zen Gong** | Deep meditative gong | 320 ms |
| **Digital Beep** | Minimalist pulse | 35 ms |
| **Mute** | No audio cue | — |

## Tech Stack

- **Language**: Kotlin `2.2.10`
- **UI**: Jetpack Compose & Material Design 3
- **Architecture**: MVVM + Repository pattern + Manual DI (`AppContainer`)
- **Storage**: Room `2.7.0` (KSP) & `SharedPreferences`
- **Async & Background**: Kotlin Coroutines & Flow, Foreground Service, `SoundPool` / `AudioTrack`
- **Testing**: JUnit 4, Robolectric `4.16.1`, Roborazzi `1.59.0`

## Build & Testing

### Requirements

- Android Studio (Ladybug or newer)
- JDK 11+
- Android SDK: Min SDK `24` (Android 7.0) · Target SDK `36`

### Commands

```bash
git clone <REPOSITORY_URL>
cd Breath

# Build Debug APK
gradle assembleDebug

# Run unit, Robolectric, and Roborazzi screenshot tests
gradle :app:testDebugUnitTest
```

Or open the project directory directly in Android Studio and run the `:app` configuration on an emulator or physical device.

## License

Distributed under the **MIT License**.

</details>

<details>
<summary><b>🇷🇺 Русский — Развернуть описание</b></summary>

## О проекте

**Breath** — минималистичное автономное Android-приложение для интервальных дыхательных практик. Оно объединяет плавную визуализацию дыхательного цикла, процедурный синтез звука и тактильный отклик, локальные пользовательские пресеты и стабильную работу в фоне через Foreground Service.

## Основные возможности

- **Гибкая настройка фаз**: Регулировка длительности вдоха (1–30 с), задержки после вдоха (0–30 с), выдоха (1–30 с), задержки после выдоха (0–30 с) и времени сессии (без лимита или 1–120 мин).
- **Управление пресетами**: Создание, редактирование, изменение порядка и удаление программ дыхания с хранением в базе данных Room.
- **Синтез звука и виброотклик**: Выбор отдельного звука для каждой фазы, общая громкость, а также настройка интенсивности и длительности вибрации.
- **Работа в фоне**: Фоновый сервис (`specialUse` Foreground Service) с `PARTIAL_WAKE_LOCK` и кнопками управления в уведомлении (Пауза, Продолжить, Завершить).
- **Переключение языка**: Мгновенная смена языка интерфейса (EN / RU) в настройках приложения.

## Встроенные пресеты и звуковые сигналы

### Встроенные пресеты

| Пресет | Вдох | Задержка | Выдох | Задержка (выдох) | Длительность |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **Квадратное дыхание** | 4 с | 4 с | 4 с | 4 с | 5 мин |
| **Расслабление** | 4 с | 7 с | 8 с | 0 с | 5 мин |
| **Успокаивающее** | 4 с | 0 с | 6 с | 0 с | 10 мин |
| **Когерентное** | 5 с | 0 с | 5 с | 0 с | 10 мин |
| **Энергизирующее** | 4 с | 2 с | 2 с | 0 с | 3 мин |

### Синтезируемые звуковые сигналы

| Звук | Характер звучания | Длительность |
| :--- | :--- | :---: |
| **Щелчок (Метроном)** | Короткий деревянный стук | 40 мс |
| **Колокольчик** | Чистый звонкий хрусталь | 200 мс |
| **Капля воды** | Мягкий всплеск капли | 55 мс |
| **Маримба** | Теплый мелодичный аккорд | 130 мс |
| **Дзен-гонг** | Глубокий медитативный гонг | 320 мс |
| **Электронный пип** | Минималистичный импульс | 35 мс |
| **Без звука** | Без звукового сигнала | — |

## Технологический стек

- **Язык**: Kotlin `2.2.10`
- **UI**: Jetpack Compose и Material Design 3
- **Архитектура**: MVVM + паттерн Repository + ручной DI (`AppContainer`)
- **Хранение данных**: Room `2.7.0` (KSP) и `SharedPreferences`
- **Асинхронность и фон**: Kotlin Coroutines и Flow, Foreground Service, `SoundPool` / `AudioTrack`
- **Тестирование**: JUnit 4, Robolectric `4.16.1`, Roborazzi `1.59.0`

## Сборка и тестирование

### Требования

- Android Studio (Ladybug или новее)
- JDK 11+
- Android SDK: Min SDK `24` (Android 7.0) · Target SDK `36`

### Команды

```bash
git clone <REPOSITORY_URL>
cd Breath

# Сборка Debug APK
gradle assembleDebug

# Запуск unit-, Robolectric- и скриншот-тестов Roborazzi
gradle :app:testDebugUnitTest
```

Также проект можно открыть в Android Studio и запустить конфигурацию `:app` на эмуляторе или реальном устройстве.

## Лицензия

Проект распространяется под лицензией **MIT**.

</details>
