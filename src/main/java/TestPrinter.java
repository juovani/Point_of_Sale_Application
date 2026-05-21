import java.io.*;
import java.time.*;
import java.time.format.*;

public class TestPrinter {
    private static byte[] lastReceipt = null;
    public static void printReceipt(Iterable<Item> items, double subTotal, double tax, double total, double amount_paid, double change) {
        try {
            Process p = Runtime.getRuntime().exec(
                    new String[]{"lp", "-d", "_USB_Receipt_Printer", "-o", "raw"}
            );

            OutputStream os = p.getOutputStream();

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();

            // INIT
            buffer.write(new byte[]{0x1B, 0x40});

            // DARKER PRINT
            buffer.write(new byte[]{0x1D, 0x7C, 0x08});

            buffer.write(new byte[]{0x1B, 0x61, 0x01}); // center align
            buffer.write(center("My Store").getBytes());

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm");
            buffer.write(center(LocalDateTime.now().format(formatter)).getBytes());

            buffer.write(new byte[]{0x1B, 0x61, 0x00}); // Return Left

            buffer.write("--------------------------------\n".getBytes());

            // ITEMS
            for (Item item : items) {
                double itemTotal = item.getPrice() * item.getQuantity();

                String name = item.getName() + " x" + item.getQuantity();
                if (name.length() > 20) name = name.substring(0, 20);

                String price = String.format("$%.2f", itemTotal);

                buffer.write(formatLine(name, price).getBytes());
            }

            buffer.write("--------------------------------\n".getBytes());

            // TOTALS
            buffer.write(formatLine("Subtotal", String.format("$%.2f", subTotal)).getBytes());
            buffer.write(formatLine("Tax", String.format("$%.2f", tax)).getBytes());
            buffer.write(formatLine("Total", String.format("$%.2f", total)).getBytes());
            buffer.write(formatLine("Amount paid", String.format("$%.2f", amount_paid)).getBytes());

            if (change > 0) {
                buffer.write(formatLine("Change", String.format("$%.2f", change)).getBytes());
            }

            buffer.write("\nThank you!\n\n".getBytes());

            // feed + cut
            buffer.write(new byte[]{0x1B, 0x64, 0x05});
            buffer.write(new byte[]{0x1D, 0x56, 0x00});

            byte[] receiptInfo = buffer.toByteArray();
            lastReceipt = receiptInfo;

            os.write(receiptInfo);

            // SEND EVERYTHING IN ONE GO
            os.write(buffer.toByteArray());
            os.flush();
            os.close();
            p.waitFor();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void reprintLast() {
        if (lastReceipt == null) {
            return;
        }

        try {
            Process p = Runtime.getRuntime().exec(
                    new String[]{"lp", "-d", "_USB_Receipt_Printer", "-o", "raw"}
            );
            OutputStream os = p.getOutputStream();
            os.write(lastReceipt);
            os.flush();
            os.close();
            p.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String formatLine(String left, String right) {
        int width = 32;
        int spaces = width - left.length() - right.length();
        if (spaces < 1) spaces = 1;
        return left + " ".repeat(spaces) + right + "\n";
    }

    private static String center(String text) {
        int width = 32;
        int spaces = (width - text.length()) / 2;
        if (spaces < 0) spaces = 0;
        return " ".repeat(spaces) + text + "\n";
    }
}