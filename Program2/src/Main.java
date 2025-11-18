import java.util.*;

class Stock {
    private String symbol;
    private String companyName;
    private double currentPrice;

    public Stock(String symbol, String companyName, double currentPrice) {
        this.symbol = symbol;
        this.companyName = companyName;
        this.currentPrice = currentPrice;

    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(double currentPrice) {
        this.currentPrice = currentPrice;
    }

    @Override
    public String toString() {
        return symbol + " " + companyName + " " + currentPrice + "$";
    }
}
class User{
        private String userName;
        private double cashBalance;
        private Map<String , Integer> portfolio = new HashMap<>();
        public User(String userName, double cashBalance){
            this.userName = userName;
            this.cashBalance = cashBalance;
        }

        public String getUserName() {
            return userName;
        }

        public double getCashBalence(){
            return cashBalance;
        }
    public void deposit(double amount) {
        if (amount > 0) {
            this.cashBalance += amount;
        }
    }
    public boolean withdraw(double amount) {

        if (amount <= 0) {
            System.out.println("Cannot withdraw negative amount");
            return false;
        }


        if (this.cashBalance >= amount) {
            this.cashBalance -= amount;
            System.out.println("Withdrawd " + amount + "$");
            return true;
        } else {
            System.out.println("Not enough balance");
            return false;
        }
    }
       public void addPortfolio(String symbol, int quantity){
            int QurentQuantity = portfolio.getOrDefault(symbol, 0);
            int NewQuantity = quantity + QurentQuantity;
            portfolio.put(symbol, NewQuantity);
            System.out.println ("Portfolio added to the stock");

       }

    public boolean removePortfolio(String symbol , int quantity){
        int currentQuantity = portfolio.getOrDefault(symbol, 0);

        if (currentQuantity == 0) {
            System.out.println("Action " + symbol + " Not in portfolio.");
            return false;
        }
        if (currentQuantity < quantity) {
            System.out.println("You want to sale " + quantity + ", but you have ony " + currentQuantity + " actions " + symbol);
            return false;
        }
        int newQuantity = currentQuantity - quantity;
        if (newQuantity > 0) {
            portfolio.put(symbol, newQuantity);
        } else {
            portfolio.remove(symbol);
        }
        System.out.println("Removed from portfolio " + quantity + " actions " + symbol);
        return true;
    }
       public Map<String , Integer> getPortfolio(){
            return portfolio;
       }
}

    class TradePlant{
        private Map<String , Stock> data = new HashMap<>();
        private Map<String , User> reguser = new HashMap<>();

        public void registerUser (User user){
            reguser.put(user.getUserName(), user);
        }
        public void addStock(Stock stock) {
            data.put(stock.getSymbol(), stock);
        }
        public String buyStock(String username , String symbol, int quantity) {

            User user = reguser.get(username);
            Stock stock = data.get(symbol);



            if (user == null) {
               return username + " not found"  ;
            }
            if (quantity <= 0) {
                return "cant bee negative";
            }
            if (stock == null) {
                return "cant be null";
            }


            double cost = stock.getCurrentPrice() * quantity;

            if (user.getCashBalence() < cost) {
                System.out.println("Not enough balance");
            }

           if ( user.withdraw(cost)){
                user.addPortfolio(symbol, quantity);
                return "Success: User " + username + " bought " + quantity +
                        " stocks " + symbol + " for $" + String.format("%.2f", cost);
            }
            else {
                return "not success";
           }
        }
        public String sellStock(String username , String symbol, int quantity) {
            User user = reguser.get(username);
            Stock stock = data.get(symbol);
            if (user == null) {
                return username + " not found"  ;
            }
            if (quantity <= 0) {
                return "cant be negative";
            }
            if (stock == null) {
                return "cant be null";
            }
            if (user.removePortfolio(symbol, quantity)) {
                double revenue = stock.getCurrentPrice() * quantity;
                user.deposit(revenue);
                return  "Success: User " + username + " sold " + quantity +
                        " stocks " + symbol + " for $" + String.format("%.2f", revenue);

            }
            else {
                return "not success";
            }
        }
        public double calculatePortfolio(String username ) {
            User user = reguser.get(username);

            if (user == null) {
                System.out.println("User " + username + " not found");
                return 0.0;
            }
            double totalValue = user.getCashBalence();
            Map<String , Integer> portfolio = user.getPortfolio();
            for(Map.Entry<String , Integer> entry : portfolio.entrySet()){
                String symbol = entry.getKey();
                int quantity = entry.getValue();
                Stock stock = data.get(symbol);
                if (stock == null) {
                    System.out.println("Stock " + symbol + " not found");
                    return 0.0;
                }
                if (stock != null) {
                    double stockPrice = stock.getCurrentPrice() * quantity;
                    totalValue +=  stockPrice;
                }
            }
            return totalValue;
        }
}


public class Main {
    public static void main(String[] args) {
        TradePlant platform = new TradePlant();

        Stock appl = new Stock("APPL", "Apple Inc.", 150.00);
        Stock googl = new Stock("GOOGL", "Alphabet Inc.", 2500.00);
        platform.addStock(appl);
        platform.addStock(googl);
        System.out.println("Stock : " + appl + " | " + googl);


        User alice = new User("Alice", 10000.00);
        platform.registerUser(alice);
        System.out.println("User Alice registered. ballance: $" + alice.getCashBalence());

        System.out.println("\n--- Purchase ---");
        // Покупка 10 акций APPL (10 * $150 = $1500)
        System.out.println(platform.buyStock("Alice", "APPL", 10));


        System.out.println("\n--- Price Check ---");
        double value = platform.calculatePortfolio("Alice");
        System.out.printf("Total cost portfolio  Alice: $%.2f%n", value);



        System.out.println("\n--- Selling ---");

        System.out.println(platform.sellStock("Alice", "APPL", 5));


        System.out.println("\n--- Second Price Check ---");
        double newValue = platform.calculatePortfolio("Alice");

        System.out.printf("Total cost Alice: $%.2f%n", newValue);



    }
}
