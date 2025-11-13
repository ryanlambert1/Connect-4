//Connect-4 Game Match Logic by Ryan Lambert

import java.io.*;
import java.net.Socket;
import java.util.Scanner;
import java.util.*;

 public class GameLogic {


    public static boolean playGame(Scanner scanner, BufferedReader in, PrintWriter out, char token, boolean isPlayer) 
    {
     try
     {
       if (isPlayer)
       {
         return playerTurn(scanner, out, token);
       } 
         else
         {
           return opponentTurn(in, out, token);
         }
     }
       catch (IOException e)
       {
         //ERROR output to ensure both games are closed when playing on separate devices
         out.println("ERROR");
         System.out.println("An error occurred while connecting with the opponent. The game will be closed.");
         System.exit(0);
       }
         catch (Exception e)
         {
           out.println("ERROR");
           System.out.println("The game has been unexpectly interrupted: " + e.getMessage() + ".");
           System.exit(0);
         }
      return true; //Game continues until a win, draw or error
    }


    private static boolean playerTurn(Scanner scanner, PrintWriter out, char token) 
    {
      int column;
      System.out.print("\nYour turn, Player " + (token == 'X' ? "1 (X)" : "2 (O)") + ". Choose a column (1-7): ");

      while (true)
      {
       if (scanner.hasNextInt())
       {
         column = scanner.nextInt() - 1;
          if (Grid.isValidMove(column))
          {
            Grid.insertToken(column, token); //Inserts players disc/token into their selected column

             //The winning player will recieve these messages and send the YOU WIN or DRAW messages to the opponent
             if (Grid.checkWin(token))
             {
               Grid.printGrid();
               System.out.println("\nPlayer " + (token == 'X' ? "1" : "2") + " Wins!");
               out.println("YOU WIN:" + column);
               return false; 
             }
              else if (Grid.isBoardFull()) 
              {
                Grid.printGrid();
                System.out.println("\nThe board is full. It's a Draw!");
                out.println("ERROR"); 
                return false;
              }
               else
               {
                 out.println("INSERT:" + column); //Formatted INSERT message
                 return true; 
               }
          }
           else 
           {
             //In case user inputs into a full column or non-existing column
             System.out.print("Invalid move. Please choose an available column (1-7): ");
           }
       }
        else
        {
          //In case user inputs a letter or symbol
          System.out.print("Please enter a Number that's between 1 and 7: ");
          scanner.next();
        }
      }
    }


    private static boolean opponentTurn(BufferedReader in, PrintWriter out, char token) throws IOException
    {
      Grid.printGrid();
      System.out.println("\nWaiting for Player " + (token == 'X' ? "1 (X)" : "2 (O)") + "...");

      String command = in.readLine();
       if (command != null) 
       {
        //Losing player recieves this to ensure the game works on seperate devices
        if (command.startsWith("YOU WIN")) 
        {
          int winningColumn = Integer.parseInt(command.split(":")[1]);
          Grid.insertToken(winningColumn, token); //Ensures the winning move is added for the losing player to see
          System.out.println();
          Grid.printGrid(); 
          System.out.println("\nPlayer " + (token == 'X' ? "1" : "2") + " wins!");
          return false; //Ends the game
        }
          else if (command.equals("ERROR"))
          {         
            Grid.printGrid();
            System.out.println("\nThe board is full. It's a draw!");
            return false;
          }
            else if (command.startsWith("INSERT")) 
            {
              int column = Integer.parseInt(command.split(":")[1]);
               if (Grid.insertToken(column, token)) 
               {
                 return true;
               } 
                 else 
                 {
                   System.out.println("Opponent made an invalid move.");
                 }
        }
          else if (command.equals("ERROR")) 
          {
            System.out.println("Disconnected from the opponent. Exiting game.");
            System.exit(0);
          }
           else 
           {
             System.out.println("Opponent did not send a valid command.");
           }
        }
      return true; 
    }


    public static void closeResources(BufferedReader in, PrintWriter out, Socket socket, Scanner scanner) 
    {
      try
      {
        if (in != null) in.close();
        if (out != null) out.close();
        if (socket != null) socket.close();
        if (scanner != null) scanner.close();
      }
        catch (IOException e)
        {
          System.out.println("Error closing resources: " + e.getMessage());
        }
    }


    //Having these two as one function lead to many issues with turn handling
    public static void playGameAsPlayer1(Socket socket) throws IOException 
    {
      BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
      PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
      Scanner scanner = new Scanner(System.in);
      boolean gameActive = true;

      //Identifies which token type player uses for clarity purposes
      System.out.println("You are Player 1 (X). Your turn will be first.");

      while (gameActive) 
      {
        System.out.println();
        Grid.printGrid();
        gameActive = playGame(scanner, in, out, 'X', true);
         if (!gameActive) break;
         gameActive = playGame(scanner, in, out, 'O', false);
      }
     closeResources(in, out, socket, scanner);
    }

    public static void playGameAsPlayer2(Socket socket) throws IOException
    {
      BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
      PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
      Scanner scanner = new Scanner(System.in);
      boolean gameActive = true;

      System.out.println("You are Player 2 (O). Your turn is after Player 1.\n");

      while (gameActive)
      {
        gameActive = playGame(scanner, in, out, 'X', false);
         if (!gameActive) break;

         System.out.println();
         Grid.printGrid();
         gameActive = playGame(scanner, in, out, 'O', true);
      }
      closeResources(in, out, socket, scanner);
    }

 }
