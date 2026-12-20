# NexaPOS — Phase 2

NexaPOS is a Java/XML Android Studio project for a small shop counter. The dashboard uses the Store Pulse direction: a warm cream surface, forest-green sales summary, restrained terracotta actions, and live inventory and activity information.

## Open and run

1. Extract the project ZIP.
2. In Android Studio, choose **Open** and select the `NexaPOS` folder.
3. Let Android Studio sync Gradle and install Android SDK 37 and its build tools when prompted.
4. If Gradle requests a Java runtime, use JDK 25 for the Gradle daemon; the app source targets Java 11.
5. Run the `app` configuration on an emulator or Android device.

## Included

- Product and customer forms with in-memory lists
- Sales and purchases that adjust inventory and update totals
- Customer selection during checkout and a long-press phone dialer shortcut
- Sales, purchase, and stock reports
- Portrait dashboard and a separate landscape dashboard layout

This assignment phase intentionally uses in-memory data rather than a database or API. Products, customers, and transaction history are cleared when Android ends the app process.
