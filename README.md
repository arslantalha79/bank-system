# Bank System

İleri Nesne Tabanlı Programlama final projesi — **Bankacılık (2)**.

Küçük bir bankanın hesap işlemlerini yöneten Java sınıfları ve birim testleri.
Projede `main` metodu, menü veya kullanıcı arayüzü yoktur; kod yalnızca birim testleriyle çalıştırılır.

## Gereksinimler

- Java 17
- Maven 3.9+ (veya IntelliJ IDEA'nın gömülü Maven'ı)

## Testleri çalıştırma

```bash
mvn test
```

## Paket yapısı

```
src/main/java/com/arslan/bank
├── exception   # BankException ve ondan türeyen özel exception'lar
├── factory     # AccountFactory (Factory) ve hesap türü kuralları
├── interest    # InterestPolicy (Strategy) ve FixedRateInterestPolicy
├── model       # Customer, Account (Checking / Savings), Transaction
├── repository  # AccountRepository (Repository) ve bellek içi uygulaması
└── service     # Bank (Facade) ve hesap numarası üretici
src/test/java/com/arslan/bank
├── factory     # Hesap üretimi ve tür bazlı oran testleri
├── interest    # Faiz hesaplama testleri
├── model       # Hesap ve müşteri davranış testleri
├── repository  # Hesap deposu testleri
└── service     # Banka işlemleri uçtan uca testleri
```

## Tasarım

Sınıf diyagramı, tasarım kalıpları, exception hiyerarşisi ve SOLID eşleşmesi için
[docs/DESIGN.md](docs/DESIGN.md) dosyasına bakın.

## Alan kuralları

| Hesap türü | Eksi bakiye | Aylık çekim sınırı | Aylık faiz |
|------------|-------------|--------------------|------------|
| Vadesiz (`CheckingAccount`) | 1000 TL ek hesap limiti | Yok | %0,1 |
| Tasarruf (`SavingsAccount`) | İzin verilmez | Ayda en fazla 3 çekim | %1,5 |

Tasarruf hesabındaki aylık sınıra hem para çekimleri hem giden transferler sayılır.
Transfer ya tamamen gerçekleşir ya da iki hesap da değişmeden kalır.

Aylık faiz, hesaba verilen `InterestPolicy` ile hesaplanır; eksi bakiyeye faiz verilmez
ve her ay için yalnızca bir kez uygulanabilir.

Tarihe bağlı her metot tarihi parametre olarak alır; sistem saati okunmaz.
