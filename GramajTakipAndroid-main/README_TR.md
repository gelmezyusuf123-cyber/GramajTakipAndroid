# Gramaj Takip Android – APK'yı Android Studio olmadan oluşturma

Bu proje, mevcut Gramaj Takip HTML ekranını Android WebView içinde açar. Sesli komutlar için Android'in konuşma tanıma servisini kullanır.

## APK'yı şirket bilgisayarına program kurmadan oluşturma

1. GitHub hesabınla https://github.com adresine gir. (Hesabın yoksa ücretsiz hesap aç.)
2. Sağ üstte **+ > New repository** seç. Depo adı `gramaj-takip-android` olabilir. **Public** veya **Private** seçip **Create repository** de.
3. Yeni depoda **Add file > Upload files** seç.
4. Bu ZIP'i bilgisayarında çıkart. İçindeki `GramajTakipAndroid` klasörünün içindeki tüm dosya ve klasörleri (özellikle `.github` klasörü dahil) GitHub yükleme alanına sürükle. `.github` görünmüyorsa dosya seçme penceresinde gizli dosyaları göster.
5. **Commit changes** düğmesine bas.
6. Depoda **Actions** sekmesine gir. `Android APK` iş akışının tamamlanmasını bekle. İlk derleme birkaç dakika sürebilir.
7. Yeşil tikli tamamlanan çalışmaya gir. Sayfanın altındaki **Artifacts** bölümünden `Gramaj-Takip-APK` dosyasını indir.
8. İnen ZIP'i aç. İçindeki `app-debug.apk` dosyasını Android telefona gönderip aç. Telefon izin isterse bu kaynaktan uygulama yüklemeye izin ver.

## Önemli bilgiler
- Android Studio bilgisayara kurulmaz; derleme GitHub'ın bulut sunucusunda yapılır.
- Bu sürüm verileri her telefonda yerel olarak saklar. Excel dosyalarını dışa aktarıp birbirinize gönderebilirsiniz.
- Ortak veritabanı ve kullanıcı girişi yoktur.
- APK şu an **debug/test APK'sıdır**; Google Play'e yayımlamak için imzalı release paketi gerekir.
- Uygulamanın Excel indirme ve sesli komut özelliklerini gerçek telefonda test edin. Telefonun konuşma tanıma hizmeti ve Türkçe dil desteği gerekebilir.
