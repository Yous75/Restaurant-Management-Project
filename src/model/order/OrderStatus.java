package model.order;

public class OrderStatus {

    public static final String NEW = "New";
    public static final String PREPARING = "Preparing";
    public static final String READY = "Ready";
    public static final String SERVED = "Served";
    public static final String PAID = "Paid";
    public static final String CANCELLED = "Cancelled";
    public static final String DELIVERED = "Delivered";
    public static final String ON_THE_WAY = "On the way";

    public static String[] values() {
        return new String[] {NEW, PREPARING, READY, SERVED, PAID, CANCELLED,DELIVERED,ON_THE_WAY};
    }


    public static boolean ShiftState(String old_state, String new_state) { /**method to precise the allowed state switchs */
        if (old_state == null || new_state == null) {
            return false;
        }
        if (old_state.equals(NEW) && (new_state.equals(PREPARING) || new_state.equals(CANCELLED))) {
            return true;
        }
        if (old_state.equals(PREPARING) && (new_state.equals(READY) || new_state.equals(CANCELLED))) {
            return true;
        }
        if (old_state.equals(READY) && new_state.equals(SERVED)) {
            return true;
        }
        if (old_state.equals(SERVED) && new_state.equals(PAID)) {
            return true;
        }
        if (old_state.equals(READY) && new_state.equals(ON_THE_WAY)) {
            return true;
        }
        if (old_state.equals(ON_THE_WAY) && new_state.equals(DELIVERED)) {
            return true;
        }
        if (old_state.equals(DELIVERED) && new_state.equals(PAID)) {
            return true;
        }
        return false;
    }
}

