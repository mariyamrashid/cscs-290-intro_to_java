import java.util.ArrayList;

public class Customer {

    private String customerId;
    private String customerName;
    private String phone;
    private String email;
    private String address;

    private ArrayList<Account> accounts;

    public Customer(String customerId, String customerName,
                    String phone, String email, String address) {

        if (customerId == null || customerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer ID is required");
        }
        String trimmedId = customerId.trim();
        if (trimmedId.length() < 2 || trimmedId.length() > 30) {
            throw new IllegalArgumentException("Customer ID must be between 2 and 30 characters");
        }

        validateDetails(customerName, phone, email, address);

        this.customerId = trimmedId;
        this.customerName = customerName.trim();
        this.phone = phone.trim();
        this.email = email.trim();
        this.address = address.trim();
        this.accounts = new ArrayList<>();
    }

    public static void validateDetails(String customerName, String phone,
                                       String email, String address) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name is required");
        }
        String name = customerName.trim();
        if (name.length() < 2 || name.length() > 100) {
            throw new IllegalArgumentException("Customer name must be between 2 and 100 characters");
        }

        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number is required");
        }
        if (!phone.trim().matches("^[+0-9\\-\\s()]{7,20}$")) {
            throw new IllegalArgumentException("Invalid phone number format");
        }

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (!email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Invalid email format");
        }

        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Address is required");
        }
        if (address.trim().length() < 3 || address.trim().length() > 200) {
            throw new IllegalArgumentException("Address must be between 3 and 200 characters");
        }
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public ArrayList<Account> getAccounts() {
        return new ArrayList<>(accounts);
    }

    public void addAccount(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null");
        }

        if (!account.getCustomerId().equals(customerId)) {
            throw new IllegalArgumentException("Account belongs to another customer");
        }

        accounts.add(account);
    }

    public void displayCustomer() {
        System.out.println("Customer ID: " + customerId);
        System.out.println("Name: " + customerName);
        System.out.println("Phone: " + phone);
        System.out.println("Email: " + email);
        System.out.println("Address: " + address);

        System.out.println("Accounts:");

        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
        } else {
            for (Account account : accounts) {
                System.out.println(
                        account.getAccountNumber() + " - " + account.getType()
                );
            }
        }
    }
}