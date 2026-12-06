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
├── interest    # InterestPolicy (Strategy) ve FixedRateInterestPolicy
└── model       # Customer, Account (Checking / Savings), Transaction
src/test/java/com/arslan/bank
├── interest    # Faiz hesaplama testleri
└── model       # Hesap ve müşteri davranış testleri
```

## Alan kuralları

| Hesap türü | Eksi bakiye | Aylık çekim sınırı |
|------------|-------------|--------------------|
| Vadesiz (`CheckingAccount`) | Ek hesap limiti kadar | Yok |
| Tasarruf (`SavingsAccount`) | İzin verilmez | Ayda en fazla 3 çekim |

Aylık faiz, hesaba verilen `InterestPolicy` ile hesaplanır; eksi bakiyeye faiz verilmez
ve her ay için yalnızca bir kez uygulanabilir.

Tarihe bağlı her metot tarihi parametre olarak alır; sistem saati okunmaz.
