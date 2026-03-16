import java.io.File;
import java.io.FileInputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class Assignment2cli {

    public static void main(String[] args) throws Exception {
        //The client file must take 3 arguments. If 3 arguments are not passed in, return nothing and print the reason.
        if (args.length != 3) {
            System.out.println("Assignment2cli accepts 3 arguments; IP, port and file name.");
            return;
        }

        String serverIP = args[0];//The Ip is the first argument passed in when running this class
        int port = Integer.parseInt(args[1]);//The port is the second argument
        String filename = args[2];//The file you wish to send is the third argument

        File file = new File(filename);//Create a file from the silename
        long fileSize = file.length();//Get the total length or size of the file
        System.out.println(fileSize);//prints to the console how large the file is, this is just a sanity check to make sure the client and the server are similar in numbers
        FileInputStream fis = new FileInputStream(file);
        DatagramSocket socket = new DatagramSocket();//Creates a UDP socket

        InetAddress serverAddr = InetAddress.getByName(serverIP);//Creates an InetAddress variable corresponding to the given IP address

        //Send header which will be filename:fileSize. This tells the server how many bytes it needs to recieve before it stops recieving from this client.
        byte[] headerBytes = (filename + ":" + fileSize).getBytes();//Bytes for the header
        DatagramPacket headerPacket = new DatagramPacket(headerBytes, headerBytes.length, serverAddr, port);//Makes the packet for the header with the appropriate port and address
        socket.send(headerPacket);//Sends the packet to the server

        //Send the rest of the file contents
        byte[] buffer = new byte[4096];
        int bytesRead;

        //Check to see if we are at the end of the file. If not, then create the packet for the portion of the file that was read, then send that packet to the server.
        while ((bytesRead = fis.read(buffer)) != -1) {
            DatagramPacket dataPacket = new DatagramPacket(buffer, bytesRead, serverAddr, port);
            socket.send(dataPacket);
        }
        //close the file input stream.
        fis.close();

        //Wait for server acknowledgment
        byte[] recvBuffer = new byte[1024];
        DatagramPacket ack = new DatagramPacket(recvBuffer, recvBuffer.length);
        socket.receive(ack);

        String response = new String(ack.getData(), 0, ack.getLength());
        System.out.println("Server: " + response);

        //close the socket
        socket.close();
    }
}
