/**
 * Author: Jonathan Vu, Harman Sandhu, MINGCHUN KAO
 */
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class Main {

    private static final String CODES_FILE = "codes.txt";
    private static final String COMPRESSED_FILE = "compressed.bin";
    private static final String DECOMPRESSED_FILE = "decompressed.txt";

    public static void main(String[] args) throws IOException {
        if (args == null || args.length < 1) {
            System.out.println("Usage: java Main <inputFile>");
            return;
        }

        Path input = Paths.get(args[0]);

        // Read original bytes and text
        byte[] originalBytesArr = Files.readAllBytes(input);
        String message = new String(originalBytesArr, StandardCharsets.UTF_8);

        long originalBytes = originalBytesArr.length;
        int stopSize = message.length(); // stopsize in characters

        // -------- Compress (algorithm + writing outputs) --------
        long t0 = System.nanoTime();

        CodingTree tree = new CodingTree(message);

        writeCodes(Paths.get(CODES_FILE), tree.codes);
        writeCompressed(Paths.get(COMPRESSED_FILE), tree.bits);

        long t1 = System.nanoTime();

        long compressedBytes = Files.size(Paths.get(COMPRESSED_FILE));

        // -------- Decompress (read files back + decode + write decompressed file) --------
        long t2 = System.nanoTime();

        Map<Character, String> codesFromFile = readCodes(Paths.get(CODES_FILE));
        List<Byte> bitsFromFile = readCompressed(Paths.get(COMPRESSED_FILE));

        CodingTree decoder = new CodingTree("");
        String decoded = decoder.decode(bitsFromFile, codesFromFile, stopSize);

        Files.writeString(Paths.get(DECOMPRESSED_FILE), decoded, StandardCharsets.UTF_8);

        long t3 = System.nanoTime();

        long decompressedBytes = Files.size(Paths.get(DECOMPRESSED_FILE));

        // -------- Print summary (teacher-style) --------
        double ratio = (originalBytes == 0) ? 0.0 : ((double) compressedBytes / (double) originalBytes);
        long ratioPctInt = Math.round(ratio * 100.0);

        double compressMs = (t1 - t0) / 1_000_000.0;
        double decompressMs = (t3 - t2) / 1_000_000.0;

        System.out.printf("Original file size: %d bytes (%.3f KiB)%n",
                originalBytes, bytesToKiB(originalBytes));

        System.out.printf("Compressed file size: %d bytes (%.3f KiB)%n",
                compressedBytes, bytesToKiB(compressedBytes));

        System.out.printf("Compression ratio: %d%%%n", ratioPctInt);

        System.out.printf("Running time: %.1f milliseconds%n", compressMs);

        System.out.printf("Decompressed size: %d bytes -- running time: %.1f milliseconds%n",
                decompressedBytes, decompressMs);

        System.out.printf("Decompressed == original ? %b%n", message.equals(decoded));
    }

    // Optional test
    public static void testCodingTree() {
        String msg = "HELLO HUFFMAN!\nTHIS IS A TEST.\n";
        CodingTree t = new CodingTree(msg);
        String decoded = new CodingTree("").decode(t.bits, t.codes, msg.length());
        System.out.println("Decompressed == original ? " + msg.equals(decoded));
    }


    private static void writeCodes(Path out, Map<Character, String> codes) throws IOException {
        List<Character> keys = new ArrayList<>(codes.keySet());
        Collections.sort(keys);

        try (BufferedWriter bw = Files.newBufferedWriter(out, StandardCharsets.UTF_8)) {
            for (char ch : keys) {
                bw.write(((int) ch) + "\t" + codes.get(ch));
                bw.newLine();
            }
        }
    }

    private static Map<Character, String> readCodes(Path in) throws IOException {
        Map<Character, String> codes = new HashMap<>();
        List<String> lines = Files.readAllLines(in, StandardCharsets.UTF_8);

        for (String line : lines) {
            if (line == null) continue;
            line = line.trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\t");
            if (parts.length != 2) {
                throw new IllegalStateException("Bad codes.txt line: " + line);
            }

            int codePoint = Integer.parseInt(parts[0]);
            char ch = (char) codePoint;

            codes.put(ch, parts[1]);
        }

        return codes;
    }

    private static void writeCompressed(Path out, List<Byte> bytes) throws IOException {
        byte[] arr = new byte[bytes.size()];
        for (int i = 0; i < bytes.size(); i++) arr[i] = bytes.get(i);

        try (OutputStream os = Files.newOutputStream(out)) {
            os.write(arr);
        }
    }

    private static List<Byte> readCompressed(Path in) throws IOException {
        byte[] arr = Files.readAllBytes(in);
        List<Byte> list = new ArrayList<>(arr.length);
        for (byte b : arr) list.add(b);
        return list;
    }

    private static double bytesToKiB(long bytes) {
        return bytes / 1024.0;
    }
}