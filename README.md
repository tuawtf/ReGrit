# ReGrit

**ReGrit**, [shub39/Grit](https://github.com/shub39/Grit) projesinin kişisel ihtiyaçlarıma ve kullanım alışkanlıklarıma göre özelleştirilmiş bir sürümüdür.

## Ana Kaynak ve Teşekkür

Bu proje, **Shubham Gorai ([shub39](https://github.com/shub39))** tarafından geliştirilen açık kaynaklı **[Grit](https://github.com/shub39/Grit)** uygulaması temel alınarak oluşturulmuştur. Böyle sade, şık ve kullanışlı bir yapılacaklar listesi ve alışkanlık takip uygulaması geliştirdiği ve açık kaynak olarak paylaştığı için **shub39**'a teşekkür ederim.

- Orijinal Repo: https://github.com/shub39/Grit
- Lisans: GNU General Public License v3.0 ([LICENSE](LICENSE))

## Orijinal Projeden Farkları

Bu repoda orijinal **Grit** uygulamasına ek olarak aşağıdaki özelleştirmeler yapılmıştır:

- **Alışkanlık Ekleme/Düzenleme Menüsüne "Günün Saati" Seçeneği Eklendi:**
  Alışkanlık oluştururken veya düzenlerken alışkanlığın günün hangi zaman diliminde yapılacağını seçebilmek için *Herhangi / Sabah / Öğlen / Akşam* (*Anytime / Morning / Afternoon / Evening*) buton grubu eklendi.
- **Alışkanlık Kartlarında Zaman Dilimi Gösterimi:**
  Seçilen zaman dilimi (`Herhangi` dışında bir değer seçildiğinde), alışkanlık kartının alt bilgisinde (varsa hatırlatıcı saatiyle birlikte) gösteriliyor.
- **Veritabanı ve Yedekleme Desteği:**
  Seçilen zaman diliminin kalıcı olarak saklanabilmesi için `Habit` modeli, Room veritabanı şeması (v7 → v8 migrasyonu) ve yedekleme/geri yükleme şeması güncellendi.
- **Türkçe ve İngilizce Dil Desteği:**
  Yeni eklenen zaman dilimi seçenekleri için Türkçe ve İngilizce metin kaynakları (`strings.xml`) eklendi.

## Derleme

```bash
./gradlew :androidApp:assembleFossDebug
```