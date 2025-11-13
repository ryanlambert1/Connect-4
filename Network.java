//Connect-4 Game Network Logic by Ryan Lambert

import java.io.IOException;
import java.net.*;
import java.util.Random;

 public class Network {
   private static DatagramSocket udpSocket;


    public static void initializeUdpSocket() throws SocketException 
    {
      udpSocket = new DatagramSocket();
      udpSocket.setBroadcast(true);
    }

    public static int getRandomPort(int minPort, int maxPort) 
    {
      Random random = new Random();
      return minPort + random.nextInt(maxPort - minPort + 1);
    }


    public static void sendNewGameMessage(String broadcastAddress, int broadcastPort, String message, int tcpPort) throws IOException 
    {
      String fullMessage = message + ":" + tcpPort; //Combines message with a colon and port number
      //Converts message to bytes, then creates a message with it which is sent using the UDP socket
      byte[] data = fullMessage.getBytes();
      DatagramPacket packet = new DatagramPacket(data, data.length, InetAddress.getByName(broadcastAddress), broadcastPort);
      udpSocket.send(packet);
    }


    //This function searches for an existing game (as player 2)
    public static Socket findGame(String broadcastAddress, int broadcastPort, String message) throws IOException 
    {
      DatagramSocket tempUdpSocket = new DatagramSocket(null); //Listens for the new game message with a temporary UDP socket
      tempUdpSocket.setReuseAddress(true);
      tempUdpSocket.bind(new InetSocketAddress(broadcastPort));

      byte[] buf = new byte[1024];
      DatagramPacket packet = new DatagramPacket(buf, buf.length); //Packet to hold data incoming

         tempUdpSocket.receive(packet); //Waits to recieve a packet

         //Converts packet back to the message and checks if it's a NEW GAME message, then gets the port and returns a socket
         String receivedMessage = new String(packet.getData(), 0, packet.getLength());
          if (receivedMessage.startsWith(message))
          {
            int tcpPort = Integer.parseInt(receivedMessage.split(":")[1]);
            return new Socket(packet.getAddress(), tcpPort);
          }
        return null;
    }


    //This function searches for another player (as player 1)
    public static boolean findMatch(String broadcastAddress, int broadcastPort, String message) throws IOException 
    {
      DatagramSocket tempUdpSocket = new DatagramSocket(null);
      tempUdpSocket.setReuseAddress(true);
      tempUdpSocket.bind(new InetSocketAddress(broadcastPort));
      tempUdpSocket.setSoTimeout(30000); //30 second time limit for monitoring the network
      boolean isPlayer1 = true;

      byte[] buf = new byte[1024];
      DatagramPacket packet = new DatagramPacket(buf, buf.length);

      System.out.println("Searching for another Player...");
        try 
        {
          tempUdpSocket.receive(packet);
          String receivedMessage = new String(packet.getData(), 0, packet.getLength());
           if (receivedMessage.startsWith(message))
           {
             isPlayer1 = false; //Makes them Player 2 if they recieve the message
           }
        } 
          catch (SocketTimeoutException e) 
          {
            //Turns into Player1 and sends the message after 30 seconds
            System.out.println("No game found. Broadcasting NEW GAME...");
            sendNewGameMessage(broadcastAddress, broadcastPort, message, getRandomPort(9000, 9100));
          } 
            finally
            {
              tempUdpSocket.close();
            }
       return isPlayer1;
    }


    public static Thread createBroadcaster(String broadcastAddress, int broadcastPort, int tcpPort, String message)
    {
      return new Thread(() -> 
      {
       try
       {
        while (!Thread.currentThread().isInterrupted()) 
        {
          sendNewGameMessage(broadcastAddress, broadcastPort, message, tcpPort); //Sends the NEW GAME message until is interrupted
          Thread.sleep(4000); //Resends every 4 seconds so the network isn't slowed by too many requests
        }
       }
         catch (InterruptedException | IOException e) 
         {
           Thread.currentThread().interrupt();
         }
      });
    }

  }
