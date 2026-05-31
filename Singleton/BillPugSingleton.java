package Singleton;

public class BillPugSingleton {
    private BillPugSingleton() {}

    private static class BillPugSingletonHelper {
        private static final BillPugSingleton INSTANCE = new BillPugSingleton();
    }
    
    public static BillPugSingleton getInstance() {
        return BillPugSingletonHelper.INSTANCE;
    }
}