import java.io.FileOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class Assignment2svr {

    public static void main(String[] args) throws IOException {
        //The server class takes in one argument. If there are more or less arguments, return nothing. 
        if (args.length != 1) {
            System.out.println("Assignment2svr only accepts a single port as an input");
            return;
        }
        int port = Integer.parseInt(args[0]);
        DatagramSocket socket = new DatagramSocket(port);//create a socket based with the given port number. 
        byte[] buffer = new byte[65535];

        //makes sure that the server is always on and receiving.
        while (true) {
            //Receive header from the client which is the filename and file size
            DatagramPacket headerPacket = new DatagramPacket(buffer, buffer.length);//Creates the packet for the header
            socket.receive(headerPacket);//recieves that packet for the header

            String header = new String(headerPacket.getData(), 0, headerPacket.getLength());
            String[] parts = header.split(":", 2);//Separates the info in the header and stores them in a String array
            String filename = parts[0];//File name is the first index
            int fileSize = Integer.parseInt(parts[1]);//Size is the second index

            System.out.println("Receiving file: " + filename + " (" + fileSize + " bytes)");//Prints to the console what file it is receiving and how large the file is.

            FileOutputStream fos = new FileOutputStream(filename);
            int totalReceived = 0;

            //We exit the while loop when we've received more (or equal) bytes than what the client said was the file size.
            while (totalReceived < fileSize) {
                DatagramPacket dataPacket = new DatagramPacket(buffer, buffer.length);//Creates a new packet 
                socket.receive(dataPacket);//Recieves that packet
                fos.write(dataPacket.getData(), 0, dataPacket.getLength());//we write the information in the packet to our file output stream
                totalReceived += dataPacket.getLength();//update the amount of bytes received so far
            }
            //close the output stream when we exit the while loop
            fos.close();
            System.out.println("File received: " + filename + " (" + totalReceived + " bytes)");//prints to the console how many bytes were recieved and the file name

            //Send confirmation back to client (ack send)
            String response = "Received " + totalReceived + " bytes";
            byte[] responseBytes = response.getBytes();
            InetAddress clientAddr = headerPacket.getAddress();
            int clientPort = headerPacket.getPort();
            DatagramPacket ack = new DatagramPacket(responseBytes, responseBytes.length, clientAddr, clientPort);
            socket.send(ack);
        }
    }
}
