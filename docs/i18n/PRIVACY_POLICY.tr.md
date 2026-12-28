# NotanView Gizlilik Politikası

**Yürürlük Tarihi:** 28 Aralık 2026  
**Geliştirici:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)  
**Adres:** 89 Queens Head Road, Birmingham, UK

## 1. Çevrimdışı Öncelikli & Minimum İzinler
NotanView, sıfır reklam ve sıfır üçüncü taraf reklam izleyicisi ile %100 çevrimdışı çalışacak şekilde tasarlanmıştır.
- **Kamera (`android.permission.CAMERA`):** Gerçek zamanlı parlaklık değer haritaları oluşturmak ve yerel arazi çalışmaları yakalamak için kesinlikle cihaz üzerinde kullanılır. Ham kamera kareleri açık eyleminiz olmadan asla yüklenmez.
- **Yerel Depolama:** Yakalanan çalışmalar, pigment paleti kartları ve tercihler Room ve DataStore kullanılarak cihazınızda yerel olarak saklanır.

## 2. İsteğe Bağlı Bulut Senkronizasyonu & AI Eleştirisi (Pro)
- **İsteğe Bağlı Google ile Oturum Açma:** Oturum açmak asla zorunlu değildir. Ayarlarda Bulut Eskiz Defteri Senkronizasyonunu etkinleştirmeyi seçerseniz, Firebase Authentication (`notan-view-35949`) ve Cloud Firestore (`notan-view`) yalnızca kendi çalışma meta verilerinizi ve pigment notlarınızı özel kullanıcı belgeniz altında saklar.
- **AI Değer Eleştirisi (Firebase AI Logic üzerinden Gemini 2.5 Flash):** *Değer Kütlelerini Analiz Et (AI)* öğesine açıkça dokunduğunuzda, yalnızca seçilen çalışma küçük resmi ve değer dağılım metrikleri eleştiri üretimi için gönderilir.
- **Play Faturalandırma:** Uygulama içi satın alımlar ve abonelikler münhasıran Google Play Billing tarafından işlenir.

## 3. Veri Silme & İletişim
Uygulama içinde doğrudan bireysel çalışmaları ve pigment kartlarını silebilir, istediğiniz zaman oturumu kapatabilir veya bulut kayıt silme talebinde bulunmak için `support@northfieldsoftware.co.uk` adresine ulaşabilirsiniz.