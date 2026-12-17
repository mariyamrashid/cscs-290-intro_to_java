import java.util.Scanner;

public class Main{
    public static void main(String[] args) {
        BankManagementSystem bms = new BankManagementSystem();
        Scanner sc = new Scanner(System.in);
        menu(sc, bms);
    }
    public static void menu(Scanner sc, BankManagementSystem bms) {
        int choice;
        do {
            System.out.println("1. Create a new Customer \n2. Open Account \n3. Deposit Money \n4. Withdraw Money \n5. Transfer Funds \n6. Search Customer \n7. Search Account \n8. View All Customers \n9. View All Accounts \n10. View Transaction History \n11. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();
            switch(choice) {

                case 1:
                    System.out.print("Enter Customer ID: ");
                    String customerId = sc.nextLine();
                    System.out.print("Enter Customer Name: ");
                    String customerName = sc.nextLine();
                    Customer customer = new Customer(customerId, customerName);
                    bms.addCustomer(customer);
                    System.out.println("Customer Added Successfully");
                    break;

                case 2:
                    System.out.print("Enter Account Number: ");

                    String accountNumber = sc.nextLine();

                    System.out.print("Enter Customer ID: ");

                    String ownerId = sc.nextLine();

                    System.out.print("Enter Initial Balance: ");

                    double balance = sc.nextDouble();

                    System.out.println("1. Savings");
                    System.out.println("2. Checking");

                    int type = sc.nextInt();
                    sc.nextLine();

                    Account account;

                    if(type == 1) {
                        account = new SavingsAccount(accountNumber, ownerId, balance);
                    } else {
                        account = new CheckingAccount(accountNumber, ownerId, balance);
                    }

                    bms.addAccount(account);
                    System.out.println("Account Created");
                    break;

                case 3:
                    System.out.print("Account Number: ");

                    String depositAcc = sc.nextLine();

                    System.out.print("Amount: ");

                    double depositAmount = sc.nextDouble();
                    sc.nextLine();

                    bms.deposit(depositAcc, depositAmount);
                    break;

                case 4:
                    System.out.print("Account Number: ");
                    String withdrawAcc = sc.nextLine();
                    System.out.print("Amount: ");

                    double withdrawAmount = sc.nextDouble();

                    sc.nextLine();
                    bms.withdraw(withdrawAcc, withdrawAmount);
                    break;

                case 5:
                    System.out.print("Source Account Number: ");
                    String fromAccount = sc.nextLine();
                    System.out.print("Destination Account Number: ");
                    String toAccount = sc.nextLine();
                    System.out.print("Amount: ");

                    double transferAmount = sc.nextDouble();
                    sc.nextLine();

                    bms.transfer(fromAccount, toAccount, transferAmount);
                    break;

                case 6:
                    System.out.print("Customer ID: ");

                    String searchCustomerId = sc.nextLine();

                    Customer foundCustomer = bms.searchCustomer(searchCustomerId);

                    if(foundCustomer != null) {
                        foundCustomer.displayCustomer();
                    } else {
                        System.out.println("Customer Not Found");
                    }
                    break;

                case 7:
                    System.out.print("Account Number: ");

                    String searchAccountNo = sc.nextLine();

                    Account foundAccount = bms.searchAccount(searchAccountNo);

                    if(foundAccount != null) {
                        foundAccount.displayAccount();
                    } else {
                        System.out.println("Account Not Found");
                    }
                    break;

                case 8:
                    bms.displayAllCustomers();
                    break;

                case 9:
                    bms.displayAllAccounts();
                    break;

                case 10:
                    bms.displayTransactions();
                    break;

                case 11:
                    System.out.println("Thank you for using BMS");
                    break;

                default:
                    System.out.println("Invalid Choice");
            }

        }while(choice != 11);
    }
}
