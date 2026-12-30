package ru.saveliy.client.visuals;

import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;

import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

public class DiscordRpc {

    // Вставь сюда свой Application ID из Discord Developer Portal
    private static final String CLIENT_ID = "1587759184617935002";
    private static final long START_TIMESTAMP = System.currentTimeMillis() / 1000L;
    private static boolean running = false;

    public static void start() {
        if (running) return;
        running = true;

        Thread rpcThread = new Thread(() -> {
            while (running) {
                try (RandomAccessFile pipe = openDiscordPipe()) {
                    if (pipe == null) {
                        Thread.sleep(10000L);
                        continue;
                    }

                    // 1. Handshake с локальным клиентом Discord
                    JsonObject handshake = new JsonObject();
                    handshake.addProperty("v", 1);
                    handshake.addProperty("client_id", CLIENT_ID);
                    sendPacket(pipe, 0, handshake.toString());
                    readPacket(pipe);

                    // 2. Цикл обновления статуса каждые 5 секунд
                    while (running) {
                        updatePresence(pipe);
                        Thread.sleep(5000L);
                    }
                } catch (Exception e) {
                    try {
                        Thread.sleep(10000L);
                    } catch (InterruptedException ignored) {
                        break;
                    }
                }
            }
        }, "Saveliy-DiscordRPC");
        rpcThread.setDaemon(true);
        rpcThread.start();
    }

    private static RandomAccessFile openDiscordPipe() {
        for (int i = 0; i < 10; i++) {
            try {
                return new RandomAccessFile("\\\\.\\pipe\\discord-ipc-" + i, "rw");
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private static void updatePresence(RandomAccessFile pipe) throws Exception {
        MinecraftClient client = MinecraftClient.getInstance();
        String state = "В главном меню";
        String details = "Версия 1.21.11";

        if (client != null && client.world != null) {
            if (client.getCurrentServerEntry() != null) {
                state = "Играет на сервере";
            } else {
                state = "Одиночная игра";
            }
            if (client.getSession() != null) {
                details = "Ник: " + client.getSession().getUsername() + " • 1.21.11";
            }
        }

        JsonObject activity = new JsonObject();
        activity.addProperty("state", state);
        activity.addProperty("details", details);

        JsonObject timestamps = new JsonObject();
        timestamps.addProperty("start", START_TIMESTAMP);
        activity.add("timestamps", timestamps);

        JsonObject assets = new JsonObject();
        assets.addProperty("large_image", "logo");
        assets.addProperty("large_text", "Saveliy Client 1.21.11");
        activity.add("assets", assets);

        JsonObject args = new JsonObject();
        args.addProperty("pid", ProcessHandle.current().pid());
        args.add("activity", activity);

        JsonObject payload = new JsonObject();
        payload.addProperty("cmd", "SET_ACTIVITY");
        payload.add("args", args);
        payload.addProperty("nonce", String.valueOf(System.nanoTime()));

        sendPacket(pipe, 1, payload.toString());
        readPacket(pipe);
    }

    private static void sendPacket(RandomAccessFile pipe, int opcode, String json) throws Exception {
        byte[] data = json.getBytes(StandardCharsets.UTF_8);
        ByteBuffer header = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN);
        header.putInt(opcode);
        header.putInt(data.length);
        pipe.write(header.array());
        pipe.write(data);
    }

    private static void readPacket(RandomAccessFile pipe) throws Exception {
        byte[] headerBytes = new byte[8];
        pipe.readFully(headerBytes);
        ByteBuffer header = ByteBuffer.wrap(headerBytes).order(ByteOrder.LITTLE_ENDIAN);
        header.getInt();
        int length = header.getInt();
        if (length > 0 && length < 65536) {
            byte[] body = new byte[length];
            pipe.readFully(body);
        }
    }
}
