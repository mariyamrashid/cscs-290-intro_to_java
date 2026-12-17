import java.util.Scanner;
public class TreasureHunt {
    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);
        String[][] board = new String[5][5];
        initialise(board);
        int treasures = 0;
        int attempts = 0;
        int pos;
        System.out.println("==== Game Start ====");
        do{
            display(board);
            System.out.println("Treasures Found: " + treasures);
            System.out.println("Attempts Used: " + attempts + "/5" + "\n");
            System.out.print("Enter row(integer between 1 and 5): ");
            int row = sc.nextInt() - 1;
            while (row < 0 || row > 4){
                System.out.println("Invalid row, try again");
                row = sc.nextInt() - 1;
            }
            System.out.print("Enter column(integer between 1 and 5): ");
            int col = sc.nextInt() - 1;
            while (col < 0 || col > 4){
                System.out.println("Invalid column, try again");
                col = sc.nextInt() - 1;
            }
            System.out.println();
            pos = checkpos(board, row, col);
            switch (pos){
                case 0:
                    System.out.println("Oops! No treasure here, try another spot");
                    attempts++;
                    break;
                case 1:
                    System.out.println("Congratulations! You found a treasure!");
                    attempts++;
                    treasures++;
                    break;
                case -1:
                    System.out.println("You've already checked this spot, try a different spot!");
            }
            int t = treasuresRemaining(board);
            if (t == 0){
                break;
            }
            System.out.println();
        }while (attempts < 5);
        System.out.println();
        int t = treasuresRemaining(board);
        System.out.println("==== Game Over ====\n");
        if (t == 0){
            System.out.println("You found all the treasures!\n");
        }else{
            System.out.println("You Lost!\n");
        }
        System.out.println("Treasures Found: " + treasures);
        System.out.println("Attempts Used: " + attempts + "/5" + "\n");
    }
    public static void initialise(String[][] board){
        for (int i = 0; i < board.length; i++) {
            for  (int j = 0; j < board[i].length; j++) {
                board[i][j] = "-";
            }
        }
        board[1][2] = "T";
        board[2][3] = "T";
        board[4][4] = "T";
    }
    public static void display(String[][] board){
        System.out.println("    1 2 3 4 5");   // 13 characters total, 4 spaces
        System.out.println("  -----------");
        for (int i = 0; i < board.length; i++) {
            System.out.print((i + 1) + " | ");
            for (int j = 0; j < board[i].length; j++) {
                if (!board[i][j].equalsIgnoreCase("T")) {
                    System.out.print(board[i][j] + " ");
                }else{
                    System.out.print("- ");
                }
            }
            System.out.println();
        }
    }
    public static int treasuresRemaining(String[][] board){
        int t = 0;
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                if (board[i][j].equalsIgnoreCase("T")) {
                    t ++;
                }
            }
        }
        return t;
    }
    public static int checkpos(String[][] board, int row, int col){
        if (board[row][col].equalsIgnoreCase("T")){
            board[row][col] = "+";
            return 1;
        }else if (board[row][col].equalsIgnoreCase("+")){
            return -1;
        }else {
            board[row][col] = "+";
            return 0;
        }
    }


}
