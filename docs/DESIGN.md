# Tasarım Dokümanı

Bu doküman projenin nihai sınıf yapısını, kullanılan tasarım kalıplarını, exception
hiyerarşisini ve SOLID ilkelerinin koddaki karşılıklarını özetler.

## 1. Sınıf diyagramı

```mermaid
classDiagram
    direction TB

    class Bank {
        -AccountRepository accounts
        -AccountFactory accountFactory
        -AccountNumberGenerator numberGenerator
        -Map customers
        +registerCustomer(customerId, fullName) Customer
        +findCustomer(customerId) Customer
        +openAccount(customerId, AccountType) Account
        +findAccount(accountNumber) Account
        +getAccountsOf(customerId) List~Account~
        +deposit(accountNumber, amount, date)
        +withdraw(accountNumber, amount, date)
        +transfer(from, to, amount, date)
        +getTransactionHistory(accountNumber) List~Transaction~
        +freezeAccount(accountNumber)
        +applyMonthlyInterest(date) BigDecimal
    }

    class Account {
        <<abstract>>
        -String accountNumber
        -Customer owner
        -InterestPolicy interestPolicy
        -BigDecimal balance
        -AccountStatus status
        -YearMonth lastInterestMonth
        -List~Transaction~ transactions
        +deposit(amount, date)
        +withdraw(amount, date)
        +transferTo(target, amount, date)
        +applyMonthlyInterest(date) BigDecimal
        +isInterestDue(date) boolean
        +freeze()
        +getTransactionHistory() List~Transaction~
        #checkWithdrawalRules(amount, date)*
        #countWithdrawalsInMonth(date) long
    }

    class CheckingAccount {
        -BigDecimal overdraftLimit
        #checkWithdrawalRules(amount, date)
    }

    class SavingsAccount {
        +int MAX_MONTHLY_WITHDRAWALS = 3
        #checkWithdrawalRules(amount, date)
    }

    class Customer {
        -String id
        -String fullName
    }

    class Transaction {
        -TransactionType type
        -BigDecimal amount
        -LocalDate date
        -BigDecimal balanceAfter
        +getCounterpartyAccountNumber() Optional~String~
    }

    class TransactionType {
        <<enumeration>>
        DEPOSIT
        WITHDRAWAL
        INTEREST
        TRANSFER_IN
        TRANSFER_OUT
    }

    class AccountStatus {
        <<enumeration>>
        ACTIVE
        FROZEN
    }

    class InterestPolicy {
        <<interface>>
        +calculateMonthlyInterest(balance) BigDecimal
    }

    class FixedRateInterestPolicy {
        -BigDecimal monthlyRate
    }

    class AccountFactory {
        <<interface>>
        +create(AccountType, accountNumber, owner) Account
    }

    class DefaultAccountFactory {
        +CHECKING_MONTHLY_RATE = 0.001
        +SAVINGS_MONTHLY_RATE = 0.015
        +CHECKING_OVERDRAFT_LIMIT = 1000.00
    }

    class AccountType {
        <<enumeration>>
        CHECKING
        SAVINGS
    }

    class AccountRepository {
        <<interface>>
        +save(account)
        +findByNumber(accountNumber) Optional~Account~
        +findAll() List~Account~
    }

    class InMemoryAccountRepository

    class AccountNumberGenerator {
        <<interface>>
        +next() String
    }

    class SequentialAccountNumberGenerator {
        -String prefix
        -long counter
    }

    Account <|-- CheckingAccount
    Account <|-- SavingsAccount
    InterestPolicy <|.. FixedRateInterestPolicy
    AccountFactory <|.. DefaultAccountFactory
    AccountRepository <|.. InMemoryAccountRepository
    AccountNumberGenerator <|.. SequentialAccountNumberGenerator

    Bank --> AccountRepository
    Bank --> AccountFactory
    Bank --> AccountNumberGenerator
    Bank o-- Customer
    Account --> Customer : owner
    Account --> InterestPolicy
    Account *-- Transaction
    Account --> AccountStatus
    Transaction --> TransactionType
    AccountFactory ..> AccountType
    DefaultAccountFactory ..> CheckingAccount : creates
    DefaultAccountFactory ..> SavingsAccount : creates
```

### Paketler

| Paket | Sorumluluk |
|-------|-----------|
| `model` | Alan varlıkları: `Customer`, `Account` ve alt türleri, `Transaction` |
| `interest` | Aylık faiz hesaplama stratejileri |
| `factory` | Hesap türüne göre yapılandırılmış hesap üretimi |
| `repository` | Hesapların saklanması |
| `service` | `Bank` giriş noktası ve hesap numarası üretimi |
| `exception` | `BankException` hiyerarşisi |

## 2. Tasarım kalıpları

| Kalıp | Nerede | Çözdüğü problem |
|-------|--------|-----------------|
| **Template Method** | `Account.debit` → `checkWithdrawalRules` | Çekim ve giden transferin adımları (durum → tutar → türe özgü kural → bakiye → kayıt) her hesap türünde aynıdır; yalnızca kural adımı değişir. Akış tek yerde sabitlenir, alt sınıflar sadece kuralı yazar. |
| **Strategy** | `InterestPolicy`, `FixedRateInterestPolicy` | Hesap türleri farklı aylık faiz oranı kullanır ve faiz modeli ileride değişebilir. Faiz hesabı hesaptan ayrılır; yeni bir model hesap sınıflarına dokunmadan eklenir. |
| **Factory** | `AccountFactory`, `DefaultAccountFactory` | Hangi türün hangi oran ve ek hesap limitiyle açılacağı bilgisi tek yerde toplanır. `Bank` somut hesap sınıflarını tanımaz. |
| **Repository** | `AccountRepository`, `InMemoryAccountRepository` | Saklama ayrıntısı `Bank`'tan gizlenir. Bugün bellek, yarın veritabanı; `Bank` değişmez. |
| **Facade** | `Bank` | Dış dünya hesap numarasıyla tek bir sınıf üzerinden çalışır; müşteri, hesap, faiz ve transfer işlemlerinin koordinasyonu burada toplanır. |

## 3. Exception hiyerarşisi

```
RuntimeException
└── BankException
    ├── ValidationException
    │   └── InvalidAmountException
    ├── InsufficientFundsException
    ├── WithdrawalLimitExceededException
    ├── AccountFrozenException
    ├── InterestAlreadyAppliedException
    ├── InvalidTransferException
    ├── AccountNotFoundException
    ├── CustomerNotFoundException
    ├── DuplicateAccountException
    └── DuplicateCustomerException
```

**Unchecked seçildi.** Bu hatalar çağıranın verdiği geçersiz veriden ya da bir iş kuralı
ihlalinden doğar; çağıran çoğu zaman bunlardan "kurtulamaz", yalnızca işlemi reddeder.
Checked olsalardı her `Bank` metodunun imzası uzun `throws` listeleriyle dolardı.
Ortak taban sınıf sayesinde çağıran isterse tek bir `catch (BankException e)` ile
tüm alan hatalarını yakalayabilir. Hiçbir metot `null` döndürmez; "bulunamadı"
durumları exception ya da `Optional` ile ifade edilir.

## 4. SOLID

| İlke | Sınıflar | Nasıl |
|------|----------|-------|
| **S** — Tek sorumluluk | `Bank`, `AccountFactory`, `AccountRepository`, `AccountNumberGenerator`, `InterestPolicy` | Koordinasyon, üretim, saklama, numaralandırma ve faiz hesabı ayrı sınıflardadır; her birinin değişmek için tek bir nedeni vardır. |
| **O** — Açık/kapalı | `Account`, `InterestPolicy` | Yeni hesap türü `Account`'u genişleterek, yeni faiz modeli `InterestPolicy`'yi uygulayarak eklenir; mevcut kod değişmez. |
| **L** — Liskov | `CheckingAccount`, `SavingsAccount` | Her ikisi de `Account` yerine kullanılabilir. `Bank` ve testler hesapları yalnızca `Account` tipiyle işler; alt sınıflar sözleşmeyi bozmaz, sadece çekim kuralını daraltır. |
| **I** — Arayüz ayrımı | `InterestPolicy`, `AccountNumberGenerator`, `AccountFactory`, `AccountRepository` | Arayüzler küçük ve amaca özeldir; hiçbir uygulayıcı kullanmadığı bir metodu yazmak zorunda kalmaz. |
| **D** — Bağımlılığın tersine çevrilmesi | `Bank`, `Account` | `Bank` repository, factory ve numara üreticiyi; `Account` faiz politikasını soyutlama olarak yapıcı metottan alır. Somut sınıflar dışarıdan verilir. |

## 5. Test edilebilirlik kararları

- **Tarih parametresi:** Tarihe bağlı her metot (`deposit`, `withdraw`, `transferTo`,
  `applyMonthlyInterest`, `isInterestDue`) `LocalDate` alır; sistem saati okunmaz.
  Aylık sınır ve faiz testleri istenen ayı doğrudan verir.
- **Öngörülebilir hesap numaraları:** `AccountNumberGenerator` arayüzü sayesinde
  testlerde numaralar (`TR-000001`, ...) önceden bilinir; rastgele/UUID kullanılmaz.
- **Bağımlılık enjeksiyonu:** `Bank` ve `Account` bağımlılıklarını yapıcıdan aldığı için
  testlerde istenen faiz oranı ya da bellek içi depo verilebilir.
- **Ya hepsi ya hiçbiri:** Transfer ve toplu faiz önce doğrular, sonra değiştirir;
  testler başarısız işlemden sonra bakiyelerin değişmediğini doğrular.
- **Kapsam dışı:** Eşzamanlı erişim (thread safety) ve kalıcı saklama (veritabanı)
  bu projenin kapsamında değildir, bu yüzden test edilmemiştir.
