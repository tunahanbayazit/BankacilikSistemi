# Bankacılık Yönetim Sistemi (İleri Nesne Tabanlı Programlama Final Projesi)

Bu proje; vadesiz ve tasarruf hesaplarının yönetimini, para yatırma/çekme, hesaplar arası atomik transfer, aylık faiz hesaplama, hesap dondurma ve işlem geçmişi takibini nesne yönelimli tasarım ilkelerine uygun şekilde gerçekleştiren bir Java kütüphanesidir.

## Mimari ve Paket Yapısı
* **`model`**: Temel alan varlıkları (`Musteri`, `Hesap`, `VadesizHesap`, `TasarrufHesap`, `Islem`, `HesapTuru`, `IslemTuru`).
* **`service`**: İş akışlarını ve hesaplar arası koordinasyonu yöneten ana servis sınıfı (`Banka`).
* **`strategy`**: Hesap türlerine göre değişen aylık faiz oranlarını soyutlayan strateji arayüzü ve uygulamaları (`FaizStratejisi`, `VadesizFaizStratejisi`, `TasarrufFaizStratejisi`).
* **`factory`**: Hesap nesnelerinin üretim sorumluluğunu merkezileştiren fabrika sınıfı (`HesapFabrikasi`).
* **`exception`**: Hata durumlarını yöneten özel istisna hiyerarşisi (`BankaException` ve alt sınıfları).

## UML Sınıf Diyagramı

```mermaid
classDiagram
    class Banka {
        -Map~String, Hesap~ hesaplar
        -HesapFabrikasi hesapFabrikasi
        +hesapAc(HesapTuru, String, Musteri, double) Hesap
        +hesapGetir(String) Hesap
        +paraYatir(String, double, LocalDate) void
        +paraCek(String, double, LocalDate) void
        +transferYap(String, String, double, LocalDate) void
        +islemGecmisiniGetir(String) List~Islem~
        +aylikFaizUygula(String, LocalDate) void
        +hesabiDondur(String) void
        +hesabiAktiflestir(String) void
    }

    class HesapFabrikasi {
        +hesapOlustur(HesapTuru, String, Musteri, double) Hesap
    }

    class Hesap {
        <<abstract>>
        -String hesapNo
        -Musteri sahip
        -double bakiye
        -boolean dondurulmus
        -FaizStratejisi faizStratejisi
        -List~Islem~ islemGecmisi
        +paraYatir(double, LocalDate) void
        +paraCek(double, LocalDate) void
        +transferGonder(double, LocalDate, String) void
        +transferAl(double, LocalDate, String) void
        +aylikFaizUygula(LocalDate) void
        +dondur() void
        +aktiflestir() void
        #cekimKuraliKontrolEt(double)* void
    }

    class VadesizHesap {
        -double GUNLUK_CEKIM_LIMITI
        #cekimKuraliKontrolEt(double) void
    }

    class TasarrufHesap {
        -double MINIMUM_BAKIYE
        #cekimKuraliKontrolEt(double) void
    }

    class FaizStratejisi {
        <<interface>>
        +faizHesapla(double) double
    }

    class VadesizFaizStratejisi {
        -double AYLIK_ORAN
        +faizHesapla(double) double
    }

    class TasarrufFaizStratejisi {
        -double AYLIK_ORAN
        +faizHesapla(double) double
    }

    class Musteri {
        -String musteriNo
        -String adSoyad
    }

    class Islem {
        -IslemTuru tur
        -double tutar
        -LocalDate tarih
        -String aciklama
    }

    class BankaException {
        <<RuntimeException>>
    }
    class YetersizBakiyeException
    class HesapDondurulmusException
    class GecersizTutarException
    class HesapBulunamadiException

    Banka --> HesapFabrikasi : kullanır
    Banka o-- Hesap : yönetir
    HesapFabrikasi ..> VadesizHesap : üretir
    HesapFabrikasi ..> TasarrufHesap : üretir
    Hesap <|-- VadesizHesap
    Hesap <|-- TasarrufHesap
    Hesap --> Musteri : aittir
    Hesap o-- Islem : içerir
    Hesap --> FaizStratejisi : kullanır
    FaizStratejisi <|.. VadesizFaizStratejisi
    FaizStratejisi <|.. TasarrufFaizStratejisi
    BankaException <|-- YetersizBakiyeException
    BankaException <|-- HesapDondurulmusException
    BankaException <|-- GecersizTutarException
    BankaException <|-- HesapBulunamadiException