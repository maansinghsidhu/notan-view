# NotanView — Plein-Air Değer Bulucu & Kompozisyon HUD

**NotanView** (`com.northfield.notanview`), yerel Kotlin ve Jetpack Compose ile oluşturulmuş özel bir plein-air resim ve eskiz vizörüdür.

## Temel Özellikler
- **Canlı Tonsal Vizör:** Gerçek zamanlı 2 adımlı Notan (ayarlanabilir siyah/beyaz eşik yay kadranı), 3/5/9 adımlı Munsell değer haritaları ve Kırmızı/Yeşil optik izolatör filtreler.
- **İnteraktif Kompozisyon Kılavuzları:** Üçler Kuralı, döndürülebilir ve aynalanabilir Altın Sarmal, Barok & Sinister Köşegenler ve `1:1.414` / `4:5` / `16:9` / `1:1` kırpma maskeleri.
- **Eldiven Dostu Arazi Süper Güçleri:** Donanım Ses Tuşu Deklanşörü, Hızlı Ayarlar Kutucuğu, Başlatıcı Kısayolları ve Jetpack Glance Ana Ekran Bileşeni.
- **Pigment Paleti Kartları:** Her noktanın yanında sulu boya, guaj veya yağlı boya tüp karışım oranlarını ve kağıt notlarını çevrimdışı kaydedin.
- **Çevrimdışı Öncelikli & Ticari Pro:** Sıfır reklam ve sıfır zorunlu oturum açma ile %100 çevrimdışı ücretsiz çekirdek. İsteğe bağlı Pro; Gemini 2.5 Flash değer-kütle eleştirisini, yazdırılabilir PDF arazi çalışma sayfalarını, özel 2 ila 12 değer adımı ön ayarlarını ve isteğe bağlı Google bulut eskiz defteri senkronizasyonunu açar.

## Derleme
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```