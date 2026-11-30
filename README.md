# Telsiz Sesleri (Android)

50 Counter-Strike Türkçe telsiz sesi. Tek dokunuşla WhatsApp'a gönderir; WhatsApp açıkken ekranın kenarında yüzen bir telsiz düğmesi gösterebilir.

## APK'yı almak (bilgisayar gerekmez, GitHub hesabı yeter)

1. github.com'da **New repository** ile yeni bir depo aç (Private olabilir).
2. Bu zip'in içindeki her şeyi (gizli `.github` klasörü dahil) depoya yükle.
   Web'den yüklerken `.github` klasörü görünmezse: depoda **Add file → Create new file** ile
   `.github/workflows/build.yml` adlı dosyayı aç ve bu zip'teki aynı dosyanın içeriğini yapıştır.
3. **Actions** sekmesinde "APK derle" çalışır (yaklaşık 3–5 dk). Yeşil tik gelince çalıştırmaya tıkla,
   en alttaki **telsiz-sesleri-apk** dosyasını indir, zip'ten `app-debug.apk` çıkar.
4. APK'yı telefona at ve aç. "Bilinmeyen uygulamaları yükle" iznini ver; Play Protect uyarırsa
   "Yine de yükle" de.

## Kullanım

- Sese dokun: dinle · **WhatsApp**: doğrudan kişi seçme ekranı · Basılı tut: yeniden adlandır / başka uygulama.
- **Yüzen telsizi aç**: ilk seferde "Diğer uygulamaların üzerinde göster" izni ister. Sonra WhatsApp'a geç,
  turuncu düğmeye dokun, listeden sese dokun → kişi seç → gönder. Düğmeyi sürükleyerek taşıyabilirsin;
  kapatmak için bildirimdeki "Kapat".
- **Sesli mesaj gibi gönder (deneme)**: sesi opus/ogg olarak gönderir; WhatsApp'ta sesli mesaj gibi
  görünebilir, görünmezse kapat.
- Başka uygulamalardaki "ses ekle / dosya seç" ekranlarında da kaynak olarak görünebilir.

İsimlerin yanındaki "(?)" emin olunamayan dökümlerdir; uygulamada basılı tutup düzeltebilirsin.
