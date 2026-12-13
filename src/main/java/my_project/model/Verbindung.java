package my_project.model;

import java.io.*;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

/** Eine Nachricht pro Zeile. Begrenzt auch unvollständige Eingaben. */
final class Verbindung implements Closeable {
    private final Socket socket;
    private final BufferedReader eingang;
    private final BufferedWriter ausgang;

    Verbindung(Socket socket) throws IOException {
        this.socket = socket;
        socket.setTcpNoDelay(true);
        socket.setSoTimeout(15000);
        eingang = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        ausgang = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
    }

    String lesen() throws IOException {
        // Auch beim Nachdenken darf die Partie nicht verfallen. Nur bei
        // ausbleibender Antwort auf PING wird der Platz freigegeben.
        boolean wartet = false;
        while (true) {
            String zeile;
            try {
                zeile = zeileLesen();
            } catch (SocketTimeoutException e) {
                if (wartet) throw e;
                senden("PING");
                wartet = true;
                continue;
            }
            wartet = false;
            if ("PING".equals(zeile)) senden("PONG");
            else if (!"PONG".equals(zeile)) return zeile;
        }
    }

    private String zeileLesen() throws IOException {
        String zeile = "";
        while (true) {
            int c;
            try {
                c = eingang.read();
            } catch (SocketTimeoutException e) {
                if (!zeile.isEmpty()) throw new IOException("Unvollständige Nachricht", e);
                throw e;
            }
            if (c == -1) return null;
            if (c == '\n') return zeile;
            if (zeile.length() >= 128) throw new IOException("Nachricht zu lang");
            if (c != '\r') zeile += (char)c;
        }
    }

    synchronized void senden(String zeile) throws IOException {
        ausgang.write(zeile);
        ausgang.write('\n');
        ausgang.flush();
    }

    public void close() {
        try { socket.close(); } catch (IOException ignored) { }
    }
}
