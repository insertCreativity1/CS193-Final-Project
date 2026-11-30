public class Card {
    // Instance variables
    private String type;
    private String value;

    // Constructor
    // Type: Number, Action, or Modify
    // Value: what's written on the card
    public Card (String type, String value) {
        this.type = type;
        this.value = value;
    }

    // Getters
    public String getType() {
        return type;    
    }

    public String getValue() {
        return value;
    }
}