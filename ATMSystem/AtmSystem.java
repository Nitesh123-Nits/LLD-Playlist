public enum CurrencyNote {
    TWO_THOUSAND(2000),
    FIVE_HUNDRED(500),
    TWO_HUNDRED(200),
    ONE_HUNDRED(100);

    private final int value;
    CurrencyNote(int v) { value = v; }
    public int getValue() { return value; }
}

public enum ATMState {
    IDLE, CARD_INSERTED,
    PIN_ENTERED, SELECTING_TRANSACTION,
    DISPENSING, PRINTING_RECEIPT,
    OUT_OF_SERVICE
}

public class Account {
    private String      accountNo;
    private double     balance;
    private String      hashedPin;  // BCrypt
    private AccountType type;
    private boolean    isLocked;

    public synchronized boolean
        debit(double amount) {
        if (balance < amount || isLocked)
            return false;
        balance -= amount;
        return true;
    }
    public synchronized void
        credit(double amount) { balance += amount; }
}

public class CashInventory {
    private final Map<CurrencyNote, Integer>
        noteCounts = new EnumMap<>(
            CurrencyNote.class);

    public int getCount(CurrencyNote note) {
        return noteCounts
            .getOrDefault(note, 0);
    }
    public void deduct(
            CurrencyNote note, int count) {
        noteCounts.merge(note, -count, Integer::sum);
    }
}

public class ATMException
    extends RuntimeException {
    public ATMException(String msg) {
        super(msg);
    }
}

public class InvalidPINException
    extends ATMException {
    private final int remainingAttempts;
    public InvalidPINException(int remaining) {
        super("Wrong PIN. Attempts left: "
              + remaining);
        this.remainingAttempts = remaining;
    }
}

public class InsufficientCashInATMException
    extends ATMException {
    public InsufficientCashInATMException(
            double req, double avail) {
        super("ATM has " + avail
              + ", requested " + req);
    }
}

public interface IAccountRepository {
    Optional<Account>
        findByAccountNo(String no);
    Optional<Account>
        findByCardNumber(String cardNo);
    void save(Account account);
}

public class InMemoryAccountRepository
    implements IAccountRepository {

    private final ConcurrentHashMap<
        String, Account> store
        = new ConcurrentHashMap<>();

    public Optional<Account>
        findByAccountNo(String no) {
        return Optional.ofNullable(store.get(no));
    }
}

public abstract class
    CurrencyDispenser {

    protected CurrencyDispenser next;
    protected final CurrencyNote  note;

    public void setNext(
            CurrencyDispenser n) {
        this.next = n;
    }

    public abstract void dispense(
        DispenseRequest req);
}

public class TwoThousandDispenser
    extends CurrencyDispenser {

    public void dispense(DispenseRequest req) {
        int amount = req.getRemainingAmount();
        int count  = amount / 2000;
        int avail  = inventory
            .getCount(CurrencyNote.TWO_THOUSAND);
        count = Math.min(count, avail);

        if (count > 0) {
            req.addDispensed(
                CurrencyNote.TWO_THOUSAND, count);
            req.deduct(count * 2000);
        }

        if (req.getRemainingAmount() > 0
                && next != null) {
            next.dispense(req); // pass down chain
        }
    }
}

// Build dispenser chain: 2000→500→200→100
CurrencyDispenser dispenser =
    new TwoThousandDispenser();
CurrencyDispenser d500 =
    new FiveHundredDispenser();
CurrencyDispenser d200 =
    new TwoHundredDispenser();
CurrencyDispenser d100 =
    new OneHundredDispenser();

dispenser.setNext(d500);
d500.setNext(d200);
d200.setNext(d100);

// PIN Validation Service
public interface IPINValidationService {
    boolean validate(String cardNo, String pin);
}

public class BCryptPINValidationService
    implements IPINValidationService {
    public boolean validate(
            String cardNo, String pin) {
        Account acc = accountRepo
            .findByCardNumber(cardNo)
            .orElseThrow(() -> new AccountNotFoundException(cardNo));
        return BCrypt.checkpw(
            pin, acc.getHashedPin());
    }
}

// Mutable DTO that travels down the chain
public class DispenseRequest {
    private int remainingAmount;
    private final Map<
        CurrencyNote, Integer> dispensed
        = new EnumMap<>(
            CurrencyNote.class);

    public void addDispensed(
            CurrencyNote note, int count) {
        dispensed.merge(note, count,
            Integer::sum);
    }

    public boolean isFulfilled() {
        return remainingAmount == 0;
    }
}

// Example: Withdraw 2600
// 2000: 1 note  (remaining: 600)
// 500:  1 note  (remaining: 100)
// 100:  1 note  (remaining: 0) ✓

public DispenseResult
    withdraw(String accountNo, double amount) {

    assertState(ATMState.SELECTING_TRANSACTION);

    Account account = accountRepo
        .findByAccountNo(accountNo)
        .orElseThrow(AccountNotFoundException::new);

    if (account.getBalance() throw new InsufficientBalanceException();

    if (!cashInventory.hasEnough(amount))
        throw new InsufficientCashInATMException();

    Transaction tx = new Transaction(
        accountNo, amount, TransactionType.WITHDRAWAL);
    txRepo.save(tx);

    account.debit(amount); // Step 1: Debit

    try {
        DispenseRequest req =
            new DispenseRequest((int) amount);
        dispenserChain.dispense(req); // Step 2: Dispense

        if (!req.isFulfilled())
            throw new InsufficientCashInATMException();

        tx.setStatus(TransactionStatus.SUCCESS);
        atm.setState(ATMState.PRINTING_RECEIPT);
        return new DispenseResult(req.getDispensed());

    } catch (Exception e) {
        account.credit(amount); // ROLLBACK
        tx.setStatus(TransactionStatus.ROLLED_BACK);
        throw e;
    }
}

public class ATMFacade {
    private final ATMManager mgr;

    public void insertCard(String cardNo) {
        mgr.insertCard(cardNo);
    }

    public void enterPIN(String pin) {
        mgr.validatePIN(pin);
    }

    public DispenseResult
        withdraw(double amount) {
        return mgr.withdraw(amount);
    }

    public double checkBalance() {
        return mgr.getBalance();
    }

    public void ejectCard() {
        mgr.endSession();
    }
}

// Usage — entire ATM flow:
ATMFacade atm = new ATMFacade();
atm.insertCard("4111-1111-1111-1111");
atm.enterPIN("1234");
DispenseResult r = atm.withdraw(2600);
// r: {2000:1, 500:1, 100:1}
atm.ejectCard();
