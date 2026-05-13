import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.*;

public class MultiThreadUDPClient {

    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {

        try {

            DatagramSocket socket = new DatagramSocket();

            InetAddress serverAddress =
                    InetAddress.getByName(SERVER_HOST);

            // потік прийому повідомлень
            Thread receiveThread = new Thread(() -> {

                try {

                    while (true) {

                        byte[] buffer = new byte[1024];

                        DatagramPacket packet =
                                new DatagramPacket(
                                        buffer,
                                        buffer.length
                                );

                        socket.receive(packet);

                        String message = new String(
                                packet.getData(),
                                0,
                                packet.getLength()
                        );

                        System.out.println("\nReceived: "
                                + message);

                        System.out.print("Enter message: ");
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

            receiveThread.start();

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(System.in)
                    );

            while (true) {

                System.out.print("Enter message: ");

                String text = reader.readLine();

                byte[] data = text.getBytes();

                DatagramPacket packet =
                        new DatagramPacket(
                                data,
                                data.length,
                                serverAddress,
                                SERVER_PORT
                        );

                socket.send(packet);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}