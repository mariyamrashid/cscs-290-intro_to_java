import java.util.Scanner;
public class  BMS {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int accounts = 0;
        int [] accountNumbers = new int[10];
        String[] accountNames = new String[10];
        double[] balances = new double[10];
        double[][] transactions = new  double[10][5];
        int[] trcount = new int[10];
        int opt;
        int n;
        int ac;
        String name;
        double balance;
        do{
            opt = menu();
            switch (opt){
                case 1:
                    System.out.println("Enter account number");
                    n = sc.nextInt();
                    sc.nextLine();
                    if (accountExists(n, accountNumbers) != -1) {
                        System.out.println("Account already exists");
                    }else if (n <= 0) {
                        System.out.println("Account number must be greater than 0");
                    } else if (accounts == 10) {
                        System.out.println("no space for more accounts");
                    } else {
                        System.out.println("Enter account holder's name");
                        name = sc.nextLine();
                        System.out.println("Enter initial balance");
                        balance = sc.nextDouble();
                        if (balance < 0) {
                            System.out.println("Balance is negative");
                        }else {
                            accountNumbers[accounts] = n;
                            accountNames[accounts] = name;
                            balances[accounts] = balance;
                            accounts += 1;
                        }
                    }
                    break;
                case 2:
                    System.out.println("Enter account number to deposit in");
                    n = sc.nextInt();
                    sc.nextLine();
                    System.out.println("Enter amount to deposit");
                    balance = sc.nextDouble();
                    deposit(n , balance, trcount, accountNumbers, accountNames, balances, transactions);
                    break;
                case 3:
                    System.out.println("Enter account number to withdraw from");
                    n = sc.nextInt();
                    sc.nextLine();
                    System.out.println("Enter amount to withdraw");
                    balance = sc.nextDouble();

                    withdraw(n, balance, trcount, accountNumbers, accountNames, balances, transactions);
                    break;
                case 4:
                    view(accountNumbers, accountNames, balances);
                    break;
                case 5:
                    view(accounts,  accountNumbers, accountNames, balances);
                    break;
                case 6:
                    System.out.println("Enter account number to transfer from");
                    n = sc.nextInt();
                    System.out.println("Enter account to transfer to");
                    int m = sc.nextInt();
                    sc.nextLine();
                    System.out.println("Enter amount to transfer");
                    balance = sc.nextDouble();
                    transfer(n, m, balance,  trcount, accountNumbers, accountNames, balances, transactions);
                    break;
                case 7:
                    System.out.println("Enter account number");
                    n = sc.nextInt();
                    sc.nextLine();
                    transactionhistory(n, accountNumbers, trcount, transactions);
                    break;
            }
        }while (opt != 8);
    }
    public static int menu(){
        Scanner sc = new Scanner(System.in);
        System.out.println("===== BANKING MANAGEMENT SYSTEM =====\n");
        System.out.println("1. Create account");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. Check Balance");
        System.out.println("5. View All Accounts");
        System.out.println("6. Transfer Money");
        System.out.println("7. View Transaction History");
        System.out.println("8. Exit");
        int choice = sc.nextInt();
        while (choice < 1 || choice > 8) {
            System.out.println("Invalid choice, try again");
            choice = sc.nextInt();
        }
        return choice;
    }
    public static int accountExists(int num, int[] accounts){
        for (int i = 0; i < accounts.length; i++){
            if  (accounts[i] == num && num != 0){
                return i;
            }
        }
        return -1;
    }
    public static boolean deposit(int n, double balance, int[] trcount, int[] accountNumbers, String[] accountNames, double[] balances, double[][] transactions){
        int ac = accountExists(n, accountNumbers);
        if (ac != -1) {
            if (balance <= 0) {
                System.out.println("Amount is invalid");
            }else {
                if (trcount[ac] == 5){
                    System.out.println("Transaction limit for this account has been reached");
                }else {
                    balances[ac] = balance + balances[ac];
                    transactions[ac][trcount[ac]] = balance;
                    trcount[ac]++;
                    return true;
                }
            }
        }else{
            System.out.println("Account does not exist");
        }
        return false;
    }
    public static boolean withdraw(int n, double balance, int[] trcount, int[] accountNumbers, String[] accountNames, double[] balances, double[][] transactions){
        Scanner sc = new Scanner(System.in);
        int ac = accountExists(n, accountNumbers);
        if (ac != -1) {
            if (balance <= 0) {
                System.out.println("Amount is invalid");
            }else if (balance > balances[ac]) {
                System.out.println("withdraw amount is greater than balance");
            }else if (trcount[ac] == 5) {
                System.out.println("Transaction limit for this account has been reached");
            }else {
                balances[ac] = balances[ac] - balance;
                transactions[ac][trcount[ac]] = -1 * balance;
                trcount[ac]++;
                return true;
            }
        }else{
            System.out.println("Account does not exist");
        }
        return false;
    }
    public static void view(int[] accountNumbers, String[] accountNames, double[] balances){
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter account number to view balance for");
        int n = sc.nextInt();
        sc.nextLine();
        int ac = accountExists(n, accountNumbers);
        if (ac != -1) {
            System.out.println("account number: " + accountNumbers[ac] + "\naccount name: " +  accountNames[ac] + "\ncurrent balance: " + balances[ac]);
        }else{
            System.out.println("Account does not exist");
        }
    }
    public static void view(int accounts , int[] accountNumbers, String[] accountNames, double[] balances){
        System.out.println("There are currently " + accounts + " accounts");
        for  (int i = 0; i < accounts; i++){
            System.out.println("account number: " + accountNumbers[i] + "\naccount name: " +  accountNames[i] + "\ncurrent balance: " + balances[i]);
        }
    }
    public static void transfer(int n, int m, double balance, int[] trcount, int[] accountNumbers, String[] accountNames, double[] balances, double[][] transactions) {
        Scanner sc = new Scanner(System.in);
        int ac1 = accountExists(n, accountNumbers);
        int ac2 = accountExists(m, accountNumbers);
        if (ac1 == ac2 && ac1 != -1){
            System.out.println("cannot transfer to same account");
        } else if (ac1 == -1 && ac2 != -1) {
            System.out.println("Account " + n + " does not exist");
        } else if (ac2 == -1 && ac1 != -1) {
            System.out.println("Account " + m + " does not exist");
        } else if (ac2 == -1 && ac1 == -1) {
            System.out.println("Both accounts do not exist");
        } else {
            if (trcount[ac2] == 5){
                System.out.println("Transaction limit for receiver has been reached");
            }else {
                boolean w = withdraw(n, balance, trcount, accountNumbers, accountNames, balances, transactions);
                if (w) {
                    deposit(m, balance, trcount, accountNumbers, accountNames, balances, transactions);
                } else {
                    System.out.println("Transfer failed");
                }
            }
        }
    }
    public static void transactionhistory(int n, int[] accountNumbers, int[] trcount, double[][] transactions){
        int ac = accountExists(n, accountNumbers);
        if (ac == -1) {
            System.out.println("Account does not exist");
        }else {
            System.out.println("Account: " + n + "\n");
            System.out.println("Transaction History:");
            for (int i=0; i<trcount[ac]; i++){
                if (transactions[ac][i] > 0){
                    System.out.println("+" + transactions[ac][i]);
                }else {
                    System.out.println(transactions[ac][i]);
                }
            }
        }
    }
}
