# SettingsModule

[![JitPack](https://jitpack.io/v/enesduvan/SettingsModule.svg)](https://jitpack.io/#enesduvan/SettingsModule)
![Min SDK](https://img.shields.io/badge/Min%20SDK-29-brightgreen)
![Kotlin](https://img.shields.io/badge/Kotlin-Coroutines%20%26%20Flow-7F52FF)
![License](https://img.shields.io/badge/License-MIT-blue)

Android uygulamaları için **Room** tabanlı, reaktif (`Flow`), kategorilendirilebilir anahtar-değer (**key-value**) ayar yönetim kütüphanesi.

## Özellikler

- **Reaktif Veri Akışı (`Flow`):** Tüm ayarları veya tek bir ayarı gerçek zamanlı olarak dinleyin (`observeSettings()`, `getSettingsByKey()`).
- **Tek Seferlik Okuma:** Suspend fonksiyon ile anlık ayar okuma (`getSettingByKeyOnce()`).
- **Güvenli Varsayılan Değerler:** Mevcut kullanıcı tercihlerini ezmeden varsayılan ayarları ekler (`insertSettingIfAbsent()`, `insertDefaultSettings()`).
- **Kategorilendirme:** Her ayarı `appearance`, `notifications`, `general` gibi kategorilerle gruplayın.
- **Test Edilebilir Mimari:** `SettingsDataSource` arayüzü sayesinde ViewModel birim testlerinde kolayca sahte (fake/mock) veri kaynağı kullanılabilir.
- **Sıfır Kurulum Karmaşası:** İç veritabanı (`SettingsDatabase`) ve DAO katmanı modül içinde kapsüllenmiştir; yalnızca `SettingsRepository.getInstance(context)` çağrısı yeterlidir.

---

## Kurulum (JitPack)

### 1. `settings.gradle.kts` dosyasına JitPack deposunu ekleyin

```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

### 2. Modül düzeyindeki `build.gradle.kts` dosyasına bağımlılığı ekleyin

```kotlin
dependencies {
    implementation("com.github.enesduvan:SettingsModule:1.0.0")
}
```

> **Groovy (`build.gradle`) kullanıyorsanız:**
> ```groovy
> implementation 'com.github.enesduvan:SettingsModule:1.0.0'
> ```

---

## Hızlı Kullanım

### Repository örneğini alma

```kotlin
val settingsRepository: SettingsDataSource =
    SettingsRepository.getInstance(applicationContext)
```

### Varsayılan ayarları yükleme (mevcut değerleri ezmeden)

```kotlin
val defaults = listOf(
    Settings(key = "theme_mode", value = "SYSTEM", category = "appearance"),
    Settings(key = "app_language", value = "TR", category = "appearance"),
    Settings(key = "notifications", value = "true", category = "assistant")
)

lifecycleScope.launch {
    settingsRepository.insertDefaultSettings(defaults)
}
```

### Ayarları reaktif olarak dinleme (ViewModel + Jetpack Compose)

```kotlin
class SettingsViewModel(
    private val settingsDataSource: SettingsDataSource
) : ViewModel() {

    val allSettings: StateFlow<List<Settings>> = settingsDataSource
        .observeSettings()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    fun setTheme(mode: String) {
        viewModelScope.launch {
            settingsDataSource.updateSetting(
                Settings(key = "theme_mode", value = mode, category = "appearance")
            )
        }
    }
}
```

### Tek bir ayarı okuma veya silme

```kotlin
// Flow ile dinleme
settingsRepository.getSettingsByKey("theme_mode").collect { setting ->
    println("Aktif tema: ${setting?.value}")
}

// Tek seferlik okuma
val currentTheme = settingsRepository.getSettingByKeyOnce("theme_mode")?.value ?: "SYSTEM"

// Tekil silme veya tüm ayarları sıfırlama
settingsRepository.deleteSetting("theme_mode")
settingsRepository.clearAllSettings()
```

---

## API Özeti (`SettingsDataSource`)

| Metod | Açıklama |
| --- | --- |
| `observeSettings(): Flow<List<Settings>>` | Tüm ayarları anahtara göre sıralı canlı `Flow` olarak yayınlar. |
| `getSettingsByKey(key: String): Flow<Settings?>` | Belirli bir anahtarı canlı olarak dinler. |
| `getSettingByKeyOnce(key: String): Settings?` | Belirli bir anahtarın güncel değerini tek seferde okur. |
| `insertSetting(settings: Settings)` | Anahtar varsa günceller, yoksa ekler (upsert). |
| `insertSettingIfAbsent(settings: Settings)` | Yalnızca anahtar veritabanında yoksa ekler. |
| `insertDefaultSettings(settings: List<Settings>)` | Liste içindeki eksik varsayılan ayarları tek transaction'da ekler. |
| `updateSetting(settings: Settings)` | Anahtarı günceller; kayıt yoksa yeni ekler. |
| `insertAllSetting(settings: List<Settings>)` | Verilen tüm ayarları toplu olarak yazar/günceller. |
| `deleteSetting(key: String)` | İlgili anahtarı veritabanından siler. |
| `clearAllSettings()` | Tüm ayar kayıtlarını temizler. |

---

## Gereksinimler

- **Min SDK:** 29 (Android 10)
- **Java / Kotlin:** JDK 11+
- **AndroidX:** Room 3 & Coroutines Flow

---

## Lisans

Bu proje [MIT Lisansı](LICENSE) ile lisanslanmıştır.
