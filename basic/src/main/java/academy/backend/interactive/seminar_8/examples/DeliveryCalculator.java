package academy.backend.interactive.seminar_8.examples;

public class DeliveryCalculator {

    public int deliveryFee(int amount) {
        return deliveryFee(amount, false);
    }

    public int deliveryFee(int amount, boolean express) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        int fee = amount >= 1_000 ? 0 : 50;
        return express ? fee + 100 : fee;
    }
}
