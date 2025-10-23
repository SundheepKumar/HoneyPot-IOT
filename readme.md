# Honeypot Monitor Android App

**Android companion for hardware-based IoT honeypots.**  
This app monitors physical honeypot devices in real-time, receives live alerts via Firebase, 
and provides insights on potential attacks targeting IoT systems.

## Features

- **Hardware Honeypot Monitoring:** Track attacks on honeypot devices like SSH, Telnet, FTP, etc.
- **Firebase Integration:** Real-time push notifications and logging.
- **Modern UI:** Smooth AppCompat interface with splash screen.
- **Notifications:** Alerts for suspicious activity on your honeypot hardware.

## Hardware Honeypot Overview

The honeypot hardware is designed as a **small IoT device** (e.g., ESP32 along with Raspberry Pi)
running fake services such as SSH, Telnet, and FTP to **simulate vulnerable devices**. 
It logs all access attempts and forwards events to Firebase for monitoring.

[IoT Honeypot Device] ---> [Firebase Backend] ---> [Android App]

Steps to setup project: 
1. Clone the repository:
   git clone https://github.com/SundheepKumar/HoneyPot-IOT.git
2. Open in Android Studio. 
3. Add your Firebase project configuration (google-services.json) inside app/src of the project directory. 
4. Build and run on a device or emulator.

Usage

Launch the app to see the splash screen.
After 1.4 seconds, the main monitoring dashboard appears.
Monitor hardware honeypot activity in real-time.
Receive push notifications for new events.

Future Improvements

Multiple Device Monitoring: Support tracking multiple honeypot devices from a single app.
Customizable Alerts: Let users configure thresholds and notification preferences.
Secure Communication: Implement end-to-end encryption between hardware and Firebase.

NOTE: HARDWARE IMPLEMENTATION DETAILS: 
ESP32 BASED HONEYPOT WITH PI WHICH ACTS AS FIREWALL.

FIRMWARE CODE IS YET TO BE UPDATED IN THE REPO.