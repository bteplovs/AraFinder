public class MainWrapper {
    // This wrapper is to prevent an error from the main class extending Application
    public static void main(String[] args) {
        App.main(args);
    }
}
