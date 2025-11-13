//Connect-4 Game Main File by Ryan Lambert

import java.io.*;
import java.net.*;
import java.util.Random;

 public class Connect4 {
   private static final int MIN_TCP_PORT = 9000;
   private static final int MAX_TCP_PORT = 9100;
   private static final String NEW_GAME_MESSAGE = "NEW GAME";
   private static DatagramSocket udpSocket;


    public static void main(String[] args) throws IOException
    {
      //Ensures users command line input has at least variables
      if (args.length < 2)
      {
        System.out.println("Usage: java Connect4 <BROADCAST_ADDRESS> <BROADCAST_PORT>");
        return;
      }


        String broadcastAddress = args[0];
        int broadcastPort = Integer.parseInt(args[1]);

        Grid.initializeGrid();
        Network.initializeUdpSocket();
        boolean isPlayer1 = Network.findMatch(broadcastAddress, broadcastPort, NEW_GAME_MESSAGE);

        if (isPlayer1) 
        {
          Player1StartGame(broadcastAddress, broadcastPort);
        } 
          else
          {
            Player2StartGame(broadcastAddress, broadcastPort);
          }

        if (udpSocket != null && !udpSocket.isClosed())
        {
          udpSocket.close();
        }
    }


    private static void Player1StartGame(String broadcastAddress, int broadcastPort) throws IOException 
    {
      //Uses the same Port range, avoids 'port already in use' issues
      int tcpPort = Network.getRandomPort(MIN_TCP_PORT, MAX_TCP_PORT);
      System.out.println("You are now Player 1. Waiting for Player 2 to join.");
      ServerSocket serverSocket = new ServerSocket(tcpPort);

      Thread broadcaster = Network.createBroadcaster(broadcastAddress, broadcastPort, tcpPort, NEW_GAME_MESSAGE);
      broadcaster.start();

        try (Socket socket = serverSocket.accept())
        {
          broadcaster.interrupt(); //Stops broadcasting when Player 2 joins (avoids issues with a 3rd connecting)
          System.out.println("Player 2 has joined. Starting the game now.");
          GameLogic.playGameAsPlayer1(socket);
        } 
          finally 
          {
            serverSocket.close();
          }
    }


    private static void Player2StartGame(String broadcastAddress, int broadcastPort) throws IOException 
    {
      try (Socket socket = Network.findGame(broadcastAddress, broadcastPort, NEW_GAME_MESSAGE)) {
       if (socket != null)
       {
         System.out.println("Successfully connected to Player 1. The game is now starting.");
         GameLogic.playGameAsPlayer2(socket);
       }
         else
         {
           System.out.println("Failed to connect to Player 1.");
         }
        }
    }
}
