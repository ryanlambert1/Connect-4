Connect 4 Game by Ryan Lambert  

- These can both be compiled in a PowerShell window using the command "javac Connect4.java".

- To run the program, a second window should be opened, and on both the command "java Connect4 'Broadcast Address' 'Broadcast Port'
  should be input, where the port MUST be the same, and the address must be able to connect to the local network.
  For example: "java Connect4 255.255.255.255 300"


- The window will monitor for a NEW GAME message for 30 seconds, after this time period it will send the message itself and become
  Player 1, the second window will find this and the game will start with Player 1 moving first. The game will only end under 3 conditions:
  1. A player gets 4 in a row (they win)
  2. The board becomes full with no 4 in a row (draw)
  3. A player disconnects by shutting the window or force ending the program
 
