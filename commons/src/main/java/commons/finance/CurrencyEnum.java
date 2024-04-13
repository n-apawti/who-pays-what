package commons.finance;

public enum CurrencyEnum {
    USD("$") //Dollar with sign
    ,
    EUR("€") //Euro with sign
    ,
    CHF("₣") //Franc with sign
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
        String res = "";
        switch (this) {
            case USD:
                res = "USD";
                break;
            case EUR:
                res = "EUR";
                break;
            case CHF:
                res = "CHF";
                break;
        }
        return res;
    }
}