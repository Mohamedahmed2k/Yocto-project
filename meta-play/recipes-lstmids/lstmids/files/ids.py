import json
import time
import threading
from collections import defaultdict, deque
from datetime import datetime
import numpy as np
import math
import joblib
from scapy.all import sniff, IP, TCP
from tensorflow.keras.models import load_model
from sklearn.preprocessing import StandardScaler

# Load configuration
with open("config.json", "r") as f:
    CONFIG_JSON = json.load(f)

INTERFACE = CONFIG_JSON["interface"]
IGNORE_IPS = set(CONFIG_JSON["ignore_ips"])
REPORT_FILE = CONFIG_JSON["report_file"]

# IDS Model Settings
CONFIG = {
    "sequence_length": 10,
    "threshold": 0.9
}

# Load model and scaler
scaler = joblib.load("scaler_lstm9.pkl")
model = load_model("time_series_lstm_ids_tuned_9.keras")

# Internal state
packet_buffer = deque(maxlen=CONFIG["sequence_length"])
attackers = defaultdict(int)
last_arrival_time = None
lock = threading.Lock()

# Entropy calculation without scipy
def calculate_entropy(data_bytes):
    if len(data_bytes) == 0:
        return 0.0
    counts = np.bincount(np.frombuffer(data_bytes, dtype=np.uint8), minlength=256)
    probabilities = counts / len(data_bytes)
    entropy = 0.0
    for p in probabilities:
        if p > 0:
            entropy -= p * math.log2(p)
    return entropy

# Feature extraction
def extract_features(pkt):
    global last_arrival_time
    ts = time.time()
    frame_len = len(pkt)
    src_port = pkt[TCP].sport
    dst_port = pkt[TCP].dport
    payload = bytes(pkt[TCP].payload)
    payload_size = len(payload)
    iat = 0 if last_arrival_time is None else ts - last_arrival_time
    last_arrival_time = ts

    try:
        ent = calculate_entropy(payload)
    except Exception:
        ent = 0.0

    features = [
        ts, frame_len, src_port, dst_port, payload_size,
        iat, 0.0,  # Flow Duration placeholder
        ent, frame_len, 1  # Total Bytes and Packets per flow
    ]
    return features

# Prediction
def predict_packet(pkt):
    features = extract_features(pkt)
    packet_buffer.append(features)

    if len(packet_buffer) == CONFIG["sequence_length"]:
        seq = np.array(packet_buffer)
        seq_scaled = scaler.transform(seq)
        seq_scaled = seq_scaled.reshape(1, CONFIG["sequence_length"], -1)
        prob = model.predict(seq_scaled, verbose=0)[0][0]
        return prob
    return None

# Packet filtering
def is_someip_packet(pkt):
    return TCP in pkt and pkt[TCP].dport == 30490

def packet_filter(pkt):
    if IP in pkt:
        src_ip = pkt[IP].src
        if src_ip in IGNORE_IPS:
            return False
        return is_someip_packet(pkt)
    return False

# Main packet handler
def process(pkt):
    if not packet_filter(pkt):
        return

    prob = predict_packet(pkt)
    if prob is not None and prob > CONFIG["threshold"]:
        src_ip = pkt[IP].src
        with lock:
            attackers[src_ip] += 1
        print(f"[!] ATTACK DETECTED: {src_ip} -> {pkt[IP].dst}, Probability: {prob:.2f}")

# Reporting every 5 minutes
def reporting_loop():
    while True:
        time.sleep(300)  # Adjust for testing if needed (seconds)
        report_time = datetime.utcnow().isoformat() + "Z"
        with lock:
            summary = {
                "timestamp": report_time,
                "attack_summary": [
                    {"attacker_ip": ip, "attack_count": count}
                    for ip, count in attackers.items()
                ]
            }
            try:
                with open(REPORT_FILE, "a") as f:
                    f.write(json.dumps(summary) + "\n")
                print(f"[✓] Report saved at {report_time}")
                attackers.clear()
            except Exception as e:
                print(f"[x] Failed to write report: {e}")

# Start sniffing
if __name__ == "__main__":
    print("[*] Starting Real-Time SOME/IP IDS...")
    report_thread = threading.Thread(target=reporting_loop, daemon=True)
    report_thread.start()
    sniff(iface=INTERFACE, prn=process, store=False)
