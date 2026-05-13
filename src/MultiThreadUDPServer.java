import java.net.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class MultiThreadUDPServer {

    private static final int PORT = 5000;

    // online клієнти
    private static final Set<Client> clients =
            ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {

        try (DatagramSocket serverSocket =
                     new DatagramSocket(PORT)) {

            System.out.println("Server started on port " + PORT);

            while (true) {

                byte[] buffer = new byte[1024];

                DatagramPacket packet =
                        new DatagramPacket(buffer, buffer.length);

                // отримання повідомлення
                serverSocket.receive(packet);

                // окремий потік
                new Thread(() -> {
                    handleClient(serverSocket, packet);
                }).start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(
            DatagramSocket socket,
            DatagramPacket packet) {

        try {

            String message = new String(
                    packet.getData(),
                    0,
                    packet.getLength()
            );

            InetAddress address = packet.getAddress();
            int port = packet.getPort();

            Client client = new Client(address, port);

            // додаємо online клієнта
            clients.add(client);

            System.out.println(
                    address + ":" + port +
                            " -> " + message
            );

            // розсилка online клієнтам
            for (Client c : clients) {

                String response =
                        "[" + address.getHostAddress() + "] "
                                + message;

                byte[] data = response.getBytes();

                DatagramPacket sendPacket =
                        new DatagramPacket(
                                data,
                                data.length,
                                c.address,
                                c.port
                        );

                socket.send(sendPacket);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // клас клієнта
    static class Client {

        InetAddress address;
        int port;

        public Client(InetAddress address, int port) {
            this.address = address;
            this.port = port;
        }

        @Override
        public boolean equals(Object obj) {

            if (this == obj) return true;

            if (!(obj instanceof Client))
                return false;

            Client c = (Client) obj;

            return port == c.port &&
                    address.equals(c.address);
        }

        @Override
        public int hashCode() {
            return address.hashCode() + port;
        }
    }
}