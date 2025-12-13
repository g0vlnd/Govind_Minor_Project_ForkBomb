\# Govind\_Minor\_Project\_ForkBombDemo



\## 1. What the project does



This Android application demonstrates a controlled fork-bomb–style resource exhaustion scenario on Android using safe and bounded logic.



It:



\- creates high-intensity CPU load using background computation,

\- simulates CPU starvation similar to a fork bomb,

\- plays periodic audio beeps during execution,

\- runs for a fixed duration to ensure safety,

\- allows the user to start and stop the load manually.



The project is designed strictly for learning, demonstration, and academic purposes.



---



\## 2. Why the project is useful



\- Helps understand resource exhaustion and denial-of-service concepts.

\- Demonstrates how CPU and audio resources can be abused using standard Android APIs.

\- Useful for cybersecurity experiments and Android OS behavior analysis.

\- Allows observation of CPU spikes using Android Profiler.

\- Shows how background threads impact system performance.



---



\## 3. How users can get started



\### Step 1 — Clone the project



```bash

git clone https://github.com/AmritaCSN/Govind\_Minor\_Project\_ForkBombDemo.git

cd Govind\_Minor\_Project\_ForkBombDemo

Step 2 — Open in Android Studio

Open Android Studio



Click File → Open



Select the cloned project folder



Wait for Gradle Sync to finish



Step 3 — Run the app

Open Device Manager in Android Studio



Start a Pixel emulator (example: Pixel 5)



Press the Run button



The app will launch in the emulator



4\. Requirements

Android Studio (latest stable version)



Android SDK (installed automatically by Android Studio)



Pixel Emulator (API level 30 or higher recommended)



Java (included with Android Studio)



Gradle (already included with the project)



5\. Quick-start (default)

Open the project in Android Studio



Start the Pixel emulator



Press Run



The app UI will appear



Press "Start High CPU Load" to begin the demo



The demo stops automatically after 5 seconds.



6\. Advanced Usage — customizable behavior

A) Adjusting CPU load duration

Inside MainActivity.java, the load duration is defined as:



java

Copy code

final long durationMs = 5000L;

You can increase or decrease this value to control how long the CPU load runs.



B) Adjusting CPU intensity

The CPU stress level is controlled by the loop count:



java

Copy code

for (int i = 1; i <= 500\_000; i++) {

&nbsp;   dummy += (long) i \* i;

}

Increasing the loop count increases CPU pressure.



C) Adjusting number of audio beeps

The number of beeps is defined as:



java

Copy code

private static final int TOTAL\_BEEPS = 5;

You can change this value to increase or decrease audio activity.



D) Adjusting beep interval

The time gap between beeps is controlled using:



java

Copy code

private static final long BEEP\_INTERVAL\_MS = 1000L;

This value is in milliseconds.



E) Adjusting beep volume

The beep volume is set using ToneGenerator:



java

Copy code

toneGenerator = new ToneGenerator(AudioManager.STREAM\_MUSIC, 80);

The volume range is from 0 to 100.



7\. Safety Note

This project intentionally limits execution time and resource usage.



CPU load is bounded



Audio usage is short and controlled



A stop button is provided



Resources are released properly in onDestroy()

