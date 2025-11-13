//Connect-4 Game Grid Logic by Ryan Lambert

import java.util.Arrays;

 public class Grid {
   private static final int ROWS = 6;
   private static final int COLUMNS = 7;
   private static final char VACANT_SLOT = '.';
   private static char[][] grid = new char[ROWS][COLUMNS];


    public static void initializeGrid() 
    {
      for (char[] row : grid)
      {
        Arrays.fill(row, VACANT_SLOT);
      }
    }

    public static void printGrid() 
    {
      for (char[] row : grid)
      {
        System.out.println(Arrays.toString(row).replace(",", "").replace("[", "").replace("]", ""));
      }
        //Prints the columns numbers so players don't have to count them every time
        System.out.println("1 2 3 4 5 6 7");
    }


    public static boolean insertToken(int column, char token) 
    {
      //Removes a row so next input to column will be ontop
      for (int row = ROWS - 1; row >= 0; row--)
      {
        if (grid[row][column] == VACANT_SLOT)
        {
          grid[row][column] = token;
          return true;
        }
      }
       return false;
    }


    public static boolean checkWin(char token) 
    {
        return checkHorizontalWin(token) || checkVerticalWin(token) || checkDiagonalWin(token);
    }


    private static boolean checkHorizontalWin(char token) 
    {
      for (int r = 0; r < ROWS; r++) 
      {
        for (int c = 0; c < COLUMNS - 3; c++) //-3 keeps it in bounds
        {
          //Checks if a column and the 3 columns infront of it (c+1 etc) in the same row have matching token
          if (grid[r][c] == token && grid[r][c + 1] == token && grid[r][c + 2] == token && grid[r][c + 3] == token)
          {
            return true;
          }
        }
      }
      return false;
    }


    private static boolean checkVerticalWin(char token) 
    {
      for (int c = 0; c < COLUMNS; c++)
      {
        for (int r = 0; r < ROWS - 3; r++)
        {
          //Same check as horizontal but goes by rows instead of columns
          if (grid[r][c] == token && grid[r + 1][c] == token && grid[r + 2][c] == token && grid[r + 3][c] == token)
          {
            return true;
          }
        }
      }
      return false;
    }


    private static boolean checkDiagonalWin(char token)
    {
      for (int r = 0; r < ROWS - 3; r++)
      {
        for (int c = 0; c < COLUMNS - 3; c++)
        {
          //Checks by moving up and across by one space 3 times to find an upwards diagonal
          if (grid[r][c] == token && grid[r + 1][c + 1] == token && grid[r + 2][c + 2] == token && grid[r + 3][c + 3] == token) 
          {
            return true;
          }
        }
      }
        for (int r = 3; r < ROWS; r++)
        {
          for (int c = 0; c < COLUMNS - 3; c++)
          {
            //Moves down instead of up to check for a downwards diagonal
            if (grid[r][c] == token && grid[r - 1][c + 1] == token && grid[r - 2][c + 2] == token && grid[r - 3][c + 3] == token) 
            {
              return true;
            }
          }
        }
      return false;
    }


    //When there's no slots left, it's a draw
    public static boolean isBoardFull()
    {
      for (int c = 0; c < COLUMNS; c++) 
      {
        if (grid[0][c] == VACANT_SLOT) return false;
      }
      return true;
    }

    public static boolean isValidMove(int column) 
    {
      return column >= 0 && column < COLUMNS && grid[0][column] == VACANT_SLOT;
    }

 }
