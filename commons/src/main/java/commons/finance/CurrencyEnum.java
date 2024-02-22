package commons.finance;

public enum CurrencyEnum {
    DOLLAR("$") //Dollar with sign
    ,
    EUR("€") //Euro with sign
    ,
    GBP("£") //British Pound with sign
    ;

    //String for the sign
    private final String currencySign;

    /**
     * Constructor for the sign of the currency
     *
     * @param currencySign the sign of the currency
     */
    CurrencyEnum(String currencySign) {
        this.currencySign = currencySign;
    }

    /**
     * toString method to return the sign of the currency
     *
     * @return the sign of the currency
     */
    @Override
    public String toString() {
        return currencySign;
    }
}