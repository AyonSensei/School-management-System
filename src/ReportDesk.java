import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

import java.util.concurrent.FutureTask;

// W11/W12: One producer, one consumer. The monitor protects the pending request.
// Both threads must agree on request state or the server could miss a request.
final class ReportDesk {
    private String pending;

    void submit(String report) {
        synchronized (this) {
            pending = report;
            notify(); // Exactly one waiting consumer.
        }
    }
    synchronized String take() throws InterruptedException {
        while (pending == null) wait(); // WAITING; releases the monitor.
        String result = pending;
        pending = null;
        return result;
    }

    static void preview(String report) throws Exception {
        ReportDesk desk = new ReportDesk();
        InetAddress local = InetAddress.getLoopbackAddress();
        try (ServerSocket listener = new ServerSocket(0, 1, local)) {
            listener.setSoTimeout(5000);
            FutureTask<Void> job = new FutureTask<>(() -> {
                String snapshot = desk.take();
                try (Socket peer = listener.accept();
                     DataOutputStream out = new DataOutputStream(peer.getOutputStream())) {
                    byte[] bytes = snapshot.getBytes(StandardCharsets.UTF_8);
                    out.writeInt(bytes.length);
                    out.write(bytes);
                }
                return null;
            });
            // W10: FutureTask implements Runnable; Thread runs it independently.
            Thread worker = new Thread(job, "report-server");
            System.out.println("Server before start: " + worker.getState());
            worker.start();
            try {
                desk.submit(report);
                try (Socket client = new Socket()) {
                    client.connect(new InetSocketAddress(local, listener.getLocalPort()), 5000);
                    client.setSoTimeout(5000);
                    DataInputStream in = new DataInputStream(client.getInputStream());
                    byte[] bytes = new byte[in.readInt()];
                    in.readFully(bytes);
                    System.out.println("TCP client received:\n" + new String(bytes, StandardCharsets.UTF_8));
                }
                job.get();
            } finally {
                worker.interrupt();
                worker.join();
                System.out.println("Server after join: " + worker.getState());
            }
        }
    }
}
