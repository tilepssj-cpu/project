package kg.ecla.vetclinic.controller;

/** Shows amounts as "12,500 som". */
final class Money {

    private Money() {
    }

    static String format(long som) {
        return String.format("%,d som", som);
    }
}
