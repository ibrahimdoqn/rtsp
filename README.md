# Nöbet

Android TV için RTSP kamera duvarı. Geliştirme aşamasında: şu an yalnızca **1. aşama (risk denemesi)** var.

- Ölçümü çalıştırmak: [olcum/OLCUM.md](olcum/OLCUM.md)
- Sonuçlar: [TEST_RAPORU.md](TEST_RAPORU.md)

## Derleme

JDK 21 ve Android SDK (platform 37.0) gerekir.

```bash
./gradlew testDebugUnitTest assembleOlcum
```
