# XENO TURBO NET — Engine status

| Engine | Initial implementation | Limits |
|---|---|---|
| SPEED CORE | Reads TCP congestion algorithms; requests BBR only if kernel advertises it | No guaranteed speed gain |
| DNS BOOST | Hostname lookup timing | Does not change device-wide DNS |
| ROUTE ENGINE | Detects active network transport | Does not force routing |
| GAME TURBO | Connection diagnostics | Does not kill apps or change carrier QoS |
| SIGNAL ENGINE | Detects Wi-Fi/mobile transport | Detailed radio metrics need permissions/device support |
| PACKET ENGINE | Android TrafficStats counters | Not raw packet capture |

Root commands are fixed and limited to checking and setting TCP congestion control. No firewall flushes or arbitrary shell commands.
