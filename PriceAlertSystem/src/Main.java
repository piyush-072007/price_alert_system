import java.awt.Image;
import java.awt.SystemTray;
import java.awt.Toolkit;
import java.awt.TrayIcon;
import java.util.Scanner;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("========================================");
        System.out.println("     PRODUCT PRICE ALERT SYSTEM");
        System.out.println("========================================");

        System.out.print("Enter Product Link : ");
        String link = sc.nextLine();

        System.out.print("Enter Target Price : ");
        double targetPrice = sc.nextDouble();

        PriceChecker pc = new PriceChecker();

        AtomicBoolean notificationSent = new AtomicBoolean(false);

        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

        scheduler.scheduleAtFixedRate(() -> {

            System.out.println("\nChecking Product Price...");

            double currentPrice = pc.checkPrice(link);

            if (currentPrice == -1) {

                System.out.println("Unable to Fetch Price!");
                return;

            }

            System.out.println("Current Price : ₹" + currentPrice);
            System.out.println("Target Price  : ₹" + targetPrice);

            if (currentPrice <= targetPrice) {

                if (!notificationSent.get()) {

                    System.out.println("\n******** PRICE DROPPED ********");
                    System.out.println("Current Price : ₹" + currentPrice);
                    System.out.println("BUY NOW!");
                    System.out.println("*******************************");

                    try {

                        if (SystemTray.isSupported()) {

                            SystemTray tray = SystemTray.getSystemTray();

                            Image image = Toolkit.getDefaultToolkit().createImage(new byte[0]);

                            TrayIcon trayIcon = new TrayIcon(image, "Price Alert");

                            trayIcon.setImageAutoSize(true);

                            try {
                                tray.add(trayIcon);
                            } catch (Exception ignored) {
                            }

                            trayIcon.displayMessage(
                                    "PRICE ALERT",
                                    "Price Dropped to ₹" + currentPrice,
                                    TrayIcon.MessageType.INFO);

                        }

                    } catch (Exception e) {

                        System.out.println("Desktop Notification Failed!");

                    }

                    notificationSent.set(true);

                } else {

                    System.out.println("Notification Already Sent.");

                }

            } else {

                notificationSent.set(false);

                System.out.println("Price is Higher than Target.");

            }

        }, 0, 1, TimeUnit.HOURS);

        // TESTING
        // }, 0, 30, TimeUnit.SECONDS);

        System.out.println("\nScheduler Started...");
        System.out.println("Checking Every 1 Hour...");
        System.out.println("Press Ctrl + C to Stop.");

        while (true) {

            try {

                Thread.sleep(1000);

            } catch (InterruptedException e) {

                break;

            }

        }

    }

}