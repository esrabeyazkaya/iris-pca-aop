# Iris PCA - AOP Projesi

Iris veri seti üzerinde **Temel Bileşenler Analizi (PCA)** uygulayan ve tüm süreci **Aspect Oriented Programming (AOP)** yaklaşımıyla izleyen, loglayan ve performans analizini yapan bir Java projesidir.

PCA algoritması hazır bir kütüphane kullanılmadan, **Jacobi özdeğer yöntemi** ile bu projede yazılmıştır.

## Grup Üyeleri

| Ad Soyad |
|---|
| Esra Beyazkaya |
| Gülcan Yaman |
| Hüda Nur Sel |

## İçindekiler

1. [Kullanılan Teknolojiler](#kullanılan-teknolojiler)
2. [Veri Seti](#veri-seti)
3. [PCA Uygulaması](#pca-uygulaması)
4. [AOP Mimarisi](#aop-mimarisi)
5. [Proje Yapısı](#proje-yapısı)
6. [Kurulum ve Çalıştırma](#kurulum-ve-çalıştırma)
7. [Örnek Çıktı](#örnek-çıktı)
8. [Hata Senaryoları](#hata-senaryoları)
9. [Loglama](#loglama)
10. [Performans Metrikleri](#performans-metrikleri)
11. [Testler](#testler)
12. [Bilinen Sınırlamalar](#bilinen-sınırlamalar)

## Kullanılan Teknolojiler

| Alan | Teknoloji |
|---|---|
| Dil | Java 21 |
| Build aracı | Maven |
| AOP | Spring AOP + AspectJ annotation'ları (`@Aspect`, `@Before`, `@Around`, `@AfterThrowing`) |
| Loglama | SLF4J + Logback (konsol ve dosya) |
| Grafik | JFreeChart |
| Test | JUnit 5 |

## Veri Seti

Iris veri seti `src/main/resources/iris.csv` dosyasındadır.

- **150 kayıt**, **4 sayısal özellik**, **3 tür** (her birinden 50 kayıt)
- Özellikler: çanak yaprak uzunluğu ve genişliği (sepal), taç yaprak uzunluğu ve genişliği (petal), hepsi santimetre
- Türler: *setosa*, *versicolor*, *virginica*

| Özellik | Min | Maks | Ortalama | Std. sapma |
|---|---|---|---|---|
| Sepal length | 4.3 | 7.9 | 5.84 | 0.83 |
| Sepal width | 2.0 | 4.4 | 3.06 | 0.44 |
| Petal length | 1.0 | 6.9 | 3.76 | 1.77 |
| Petal width | 0.1 | 2.5 | 1.20 | 0.76 |

Veri yüklenirken şu kontroller yapılır: sütun sayısı, sayısal değer, geçerli tür adı, pozitif ölçüm ve toplam kayıt sayısı (150).

## PCA Uygulaması

PCA adımları `PCAProcessor` sınıfında uygulanır:

1. **Standardizasyon (z-skoru):** Her özellik ortalaması 0 ve standart sapması 1 olacak şekilde ölçeklenir (`Standardizer`).
2. **Ortalama çıkarma:** Veri sütun ortalamalarından arındırılır.
3. **Kovaryans matrisi:** 4x4 kovaryans matrisi hesaplanır (`n-1` ile).
4. **Özdeğer ve özvektörler:** Jacobi döndürme yöntemiyle bulunur.
5. **Sıralama:** Özdeğerler büyükten küçüğe sıralanır, özvektörler aynı sırayla dizilir.
6. **İzdüşüm:** Veri, seçilen `k` özvektörün oluşturduğu uzaya izdüşürülür.
7. **Açıklanan varyans:** Her bileşenin özdeğeri toplam varyansa bölünerek oran bulunur.

Sonuçlar `PCAResult` nesnesinde döndürülür (dönüştürülmüş veri, varyans oranları, toplam açıklanan varyans).

### Sonuçlar

| Bileşen | Özdeğer | Açıklanan varyans |
|---|---|---|
| PC1 | 2.938 | %72,96 |
| PC2 | 0.920 | %22,85 |
| PC3 | 0.148 | %3,67 |
| PC4 | 0.021 | %0,52 |

İlk iki bileşen toplam varyansın **%95,81**'ini açıklar. Sonuçlar, bağımsız bir NumPy hesabıyla karşılaştırılmış ve eşleştiği görülmüştür. `PCAProcessorTest` içindeki bir test bu değerleri otomatik olarak doğrular.

> Not: Standardizasyon `n`, kovaryans `n-1` ile hesaplandığı için özdeğerlerin toplamı 4 yerine yaklaşık 4,027 çıkar. Varyans oranları bundan etkilenmez.

### Görselleştirme

PC1 ve PC2 uzayındaki dağılım, türlere göre renklendirilerek `output/iris-pca-chart.png` dosyasına kaydedilir. Eksen etiketlerinde her bileşenin açıklanan varyans oranı yazar.

![PCA Görselleştirmesi](output/iris-pca-chart.png)

Setosa türü diğer ikisinden net biçimde ayrılır. Versicolor ve virginica kısmen iç içe geçer.

## AOP Mimarisi

İş mantığı sınıflarında (`IrisDataLoader`, `Standardizer`, `PCAProcessor`, `PCAVisualizer`) loglama ve süre ölçümü kodu bulunmaz. Bu işler aspect'ler tarafından yapılır.

| Aspect | Advice | Görevi | Sıra |
|---|---|---|---|
| `ExceptionHandlingAspect` | `@AfterThrowing` | Fırlatılan hatayı metot adı, tür ve mesajla loglar | 1 (en dış) |
| `LoggingAspect` | `@Before`, `@AfterReturning` | Metot girişini (parametre özetiyle) ve çıkışını loglar | 2 |
| `PerformanceMetricsAspect` | `@Around` | Metot süresini ölçer ve metrikleri toplar | 3 |
| `ValidationAspect` | `@Before` | PCA girdisini metot çalışmadan önce doğrular | 4 (en iç) |

`@Order` değerleri sayesinde `ExceptionHandlingAspect` en dışta çalışır. Doğrulama hataları dahil içerideki her hata loglanır.

### Doğrulama kontrolleri (`ValidationAspect`)

- Girdinin boş veya `null` olmaması
- En az 2 kayıt ve 2 özellik
- Satırlarda `null` olmaması ve eşit uzunlukta olması
- `NaN` ve sonsuz değer olmaması
- Bileşen sayısı `k` için `1 <= k <= özellik sayısı`

### Özel exception'lar

| Sınıf | Üst sınıf | Kullanım |
|---|---|---|
| `DataLoadException` | `IOException` | Dosya bulunamadı, bozuk CSV, geçersiz kayıt |
| `DataValidationException` | `IllegalArgumentException` | Geçersiz girdi, NaN, geçersiz `k` |
| `PCAException` | `RuntimeException` | Hesaplama hataları (örneğin sıfır toplam varyans) |

## Proje Yapısı

```
iris-pca-aop/
├── pom.xml
├── README.md
├── output/
│   └── iris-pca-chart.png
├── logs/
│   └── iris-pca-aop.log
└── src/
    ├── main/
    │   ├── java/com/iris/
    │   │   ├── App.java
    │   │   ├── aspect/           (Logging, Validation, ExceptionHandling, PerformanceMetrics)
    │   │   ├── config/           (SpringConfig)
    │   │   ├── data/             (IrisDataLoader, Standardizer)
    │   │   ├── exception/        (DataLoadException, DataValidationException, PCAException)
    │   │   ├── pca/              (PCAProcessor, PCAResult)
    │   │   └── visualization/    (PCAVisualizer)
    │   └── resources/
    │       ├── iris.csv
    │       └── logback.xml
    └── test/java/com/iris/
        ├── AppTest.java
        ├── IrisDataLoaderTest.java
        ├── PCAProcessorTest.java
        ├── StandardizerTest.java
        └── ValidationTest.java
```

## Kurulum ve Çalıştırma

**Gereksinimler:** JDK 21 ve Maven 3.9 veya üstü.

```bash
git clone https://github.com/esrabeyazkaya/iris-pca-aop.git
cd iris-pca-aop
mvn clean compile
mvn exec:java "-Dexec.mainClass=com.iris.App"
```

Çıktı olarak konsolda analiz sonuçları ve performans raporu görünür. Grafik `output/` klasörüne, loglar `logs/iris-pca-aop.log` dosyasına yazılır.

> Not: Spring AOP aspect'leri proxy üzerinden çalıştığı için uygulama `App.main` ile (Spring context içinde) çalıştırılmalıdır.

## Örnek Çıktı

```
IRIS DATASET DESCRIPTION
------------------------
Total records: 150
Number of species: 3
Number of features: 4

Species distribution:
- setosa: 50 records
- versicolor: 50 records
- virginica: 50 records

PC1 explained variance: 72,96%
PC2 explained variance: 22,85%
Total explained variance: 95,81%
```

## Hata Senaryoları

Hata senaryoları `-Dexec.args` ile tetiklenir:

```bash
mvn exec:java "-Dexec.mainClass=com.iris.App" "-Dexec.args=k10"
```

| Senaryo | Argüman | Beklenen hata | Mesaj |
|---|---|---|---|
| Dosya bulunamadı | `missing-file` | `DataLoadException` | `Iris dataset could not be found: /olmayan.csv` |
| Bozuk CSV | `bad-csv` | `DataLoadException` | `Invalid column count at line 1` |
| NaN değer | `nan` | `DataValidationException` | `Invalid numeric value at row 2, feature 1` |
| Geçersiz bileşen sayısı | `k10` | `DataValidationException` | `Component count must be between 1 and 4 but was 10.` |

Her senaryoda hata `ExceptionHandlingAspect` tarafından loglanır, konsola `ERROR: ...` mesajı yazılır ve program `1` çıkış koduyla sonlanır. Örnek log satırı:

```
ERROR c.i.aspect.ExceptionHandlingAspect - EXCEPTION OCCURRED | Method: PCAProcessor.applyPCA(..) | Type: DataValidationException | Message: Component count must be between 1 and 4 but was 10.
```

## Loglama

Loglar Logback ile hem konsola hem `logs/iris-pca-aop.log` dosyasına yazılır. Her adım için giriş, çıkış ve parametre özeti loglanır. Parametrelerin kendisi değil, özeti yazılır (örneğin matris boyutu):

```
INFO  LoggingAspect - STARTED: Standardizer.fitTransform(..) | args: [150x4]
INFO  ValidationAspect - VALIDATION SUCCESS: 150 records, 4 features, k=2 checked.
INFO  LoggingAspect - STARTED: PCAProcessor.applyPCA(..) | args: [150x4, 2]
INFO  LoggingAspect - COMPLETED: PCAProcessor.applyPCA(..)
```

## Performans Metrikleri

`PerformanceMetricsAspect`, her metot için şunları toplar: çağrı sayısı, başarılı ve başarısız çağrı sayıları, toplam, ortalama, en kısa ve en uzun süre. Süreler `System.nanoTime()` ile ölçülür ve milisaniye cinsinden ondalıklı yazılır. Rapor program sonunda metot adına göre sıralı basılır:

```
========== PERFORMANCE REPORT ==========
PCAProcessor.applyPCA(..) | Calls: 1 | Success: 1 | Failures: 0 | Total: 3.5857 ms | Average: 3.5857 ms | Min: 3.5857 ms | Max: 3.5857 ms
...
=========================================
```

## Testler

Projede **39 birim testi** bulunur. Çalıştırmak için:

```bash
mvn clean test
```

| Test sınıfı | Test sayısı | Kapsam |
|---|---|---|
| `AppTest` | 1 | Spring context'in yüklenmesi |
| `IrisDataLoaderTest` | 11 | Yükleme, 150 kayıt, 3 tür, eksik sütun, sayısal olmayan değer, bilinmeyen tür, dosya bulunamadı, veri seti açıklaması |
| `StandardizerTest` | 10 | Ortalama 0, null ve boş girdi, sıfır standart sapma, NaN ve sonsuz değer |
| `PCAProcessorTest` | 7 | Boyut, varyans oranları, Iris için %72,96 ve %22,85 doğrulaması, sonuç nesnesinin korunması |
| `ValidationTest` | 10 | Aspect'in proxy olarak bağlanması, geçersiz girdi, geçersiz `k`, hata logunun doğrulanması |

## Bilinen Sınırlamalar

- **Spring AOP** proxy tabanlıdır. Aynı sınıf içindeki bir metodun başka bir metodu doğrudan çağırması aspect'ten geçmez. Bu nedenle `IrisDataLoader.load()` içinden çağrılan yardımcı metotlar ayrı loglanmaz ve ayrı ölçülmez.
- Aspect'ler yalnızca Spring bean'i olarak alınan sınıflarda çalışır. `new` ile oluşturulan nesneler izlenmez.
- Doğrulama kontrolleri hem `ValidationAspect` içinde hem iş mantığı sınıflarında savunmacı katman olarak bulunur. Sınıflar tek başına kullanıldığında da güvenli kalır.