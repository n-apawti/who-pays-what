package commons.finance;

public enum CurrencyEnum {
    EUR("€"),
    DOLLAR("$"),
    GBP("£");

    private final String currencySign;

    CurrencyEnum(String currencySign) {
        this.currencySign = currencySign;
    }

    @Override
    public String toString() {
        return currencySign;
    }
}