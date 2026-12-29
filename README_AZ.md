# Azərbaycan Namaz — Android v0.2.0

Bu versiyada əlavə edilən işlək imkanlar:
- Ağsu daxil olmaqla Azərbaycan şəhər və rayonları üçün ilkin offline astronomik namaz vaxtı hesablaması.
- Hənəfi/Şafii Əsr vaxtı fərqi.
- Növbəti namaza saniyəlik geri sayım.
- Vaxta görə dəyişən rəngli fon.
- Hicri/miladi tarix (Android HijrahDate).
- Quran surələrinin QuranEnc API-dən Əlixan Musayev Azərbaycan tərcüməsi və ərəb mətni ilə onlayn yüklənməsi.
- Fiqh mövzularının açılıb-bağlanması (hazırda mövzu girişləri; tam məzhəb fətvaları deyil).
- Zikir sayğacı, səs seçimi, zikr adını və sayını cihazda saxlamaq.
- Telefonun rotation-vector sensoru ilə Qiblə kompasının göstəricisi.
- GitHub Actions ilə debug APK.

Vacib məhdudiyyətlər:
1. Namaz vaxtları hazırda ilkin astronomik hesablamadır, Diyanətin rəsmi cədvəli deyil. Diyanət Awqat Salah API üçün qeydiyyat və təsdiq tələb olunur. İcazə alındıqdan sonra inteqrasiya edilməlidir.
2. Şəhər koordinatları ilkin məlumatlardır və rayon mərkəzlərinə aid təxmini koordinatlardır; rəsmi dəqiqlik yoxlanmalıdır.
3. Quran tərcüməsi QuranEnc.com / Əlixan Musayev mənbəyindən onlayn alınır. Offline Quran bazası, lisenziya qeydləri və tam keşləmə hələ tamamlanmayıb.
4. Fiqh ekranı mövzu girişləridir, tam Hənəfi/Şafii hökmləri və fətvalar deyil; alim yoxlaması tələb olunur.
5. Əzan audio, dəqiq planlaşdırılmış namaz bildirişləri, dini günlərə xüsusi şəkillər, təsbeh muncuq animasiyası və geniş hədis bazası bu versiyada hələ tam deyil.
6. Release imzalanması, real cihaz testləri və Play Store hazırlığı ayrıca mərhələdir.

Quran tərcüməsinin mənbəyi: QuranEnc.com. Yenidən nəşrdə tərcümə dəyişdirilməməli, mənbə və versiya göstərilməli, son versiyaya yenilənməlidir.
