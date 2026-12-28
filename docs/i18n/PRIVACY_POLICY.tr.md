# Gizlilik Politikası — BeadCheck

**Yürürlük Tarihi:** 28 Aralık 2026  
**Geliştirici:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**İletişim:** maanindersinghsidhu@gmail.com

## 1. Çevrimdışı Öncelikli Mimari

BeadCheck\'in temel kaynak parametresi matrisi, interaktif dikiş profili kesit görselleştiricisi, hata kılavuzu ve yerel tarif depolaması; bir hesap veya internet bağlantısı gerektirmeden cihazınızda %100 çevrimdışı çalışır.

## 2. Kamera &amp; Fotoğraf Erişimi

- `android.permission.CAMERA` ve galeri fotoğraf seçimi, yalnızca Pro AI Dikiş Eleştirmeni için bir kaynak dikişi fotoğrafı çekmeyi veya seçmeyi tercih ettiğinizde kullanılır.
- Canlı Gemini 2.5 Flash eleştirmeni (Pro) kullanıldığında, seçilen kaynak fotoğrafı ve aktif kaynak parametreleri yalnızca teşhis sonucunuzu üretmek amacıyla güvenli bir şekilde Firebase AI Logic\'e gönderilir; satılmaz veya reklam amaçlı kullanılmaz.

## 3. İsteğe Bağlı Hesap &amp; Bulut Senkronizasyonu

- Google ile giriş yapmak (Android Credential Manager ve Firebase Authentication aracılığıyla) tamamen isteğe bağlıdır.
- Giriş yapar ve Filo Senkronizasyonu\'nu etkinleştirirseniz, kaynakçı makine profilleriniz, kaynak tarifleriniz ve dikiş denetimleriniz, yalnızca çoklu cihaz yedeği için Cloud Firestore (`fleet-04-maani` / `bead-check`) içindeki izole kullanıcı yolunuzda saklanır.

## 4. Abonelikler &amp; Ödemeler

Uygulama içi satın alımlar (`beadcheck_pro_monthly`, `beadcheck_pro_yearly`, `beadcheck_pro_lifetime`) Google Play Billing tarafından işlenir. Northfield Software LTD ödeme kartı numaralarını toplamaz veya saklamaz.

## 5. Veri Silme &amp; Talepler

Uygulama içinde kayıtlı tarifleri ve makineleri istediğiniz zaman silebilir veya çıkış yapabilirsiniz ya da bulut senkronizasyonlu kayıtların silinmesini istemek için `maanindersinghsidhu@gmail.com` adresine e-posta gönderebilirsiniz.
