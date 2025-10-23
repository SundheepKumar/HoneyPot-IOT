package com.sandy.honeypotmonitorapp;
public class HoneypotLog {
    public String timestamp;
    public String attacker_ip;
    public String event_type;
    public String username;
    public String password;
    public String profile;
    public String details;
    public boolean blocked;

    public HoneypotLog() { } // required for Firebase

    // convenience constructor
    public HoneypotLog(String ts, String ip, String event, String details, String profile) {
        this.timestamp = ts;
        this.attacker_ip = ip;
        this.event_type = event;
        this.details = details;
        this.profile = profile;
    }
}
